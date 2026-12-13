package com.study.ai.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.study.ai.api.entity.AiDocumentChunkEntity;
import com.study.ai.api.entity.AiDocumentEntity;
import com.study.ai.api.enums.DocumentStatusEnum;
import com.study.ai.api.enums.DocumentTypeEnum;
import com.study.ai.api.feign.StudyFileApiService;
import com.study.ai.service.chunk.DocumentChunk;
import com.study.ai.service.chunk.DocumentChunker;
import com.study.ai.service.config.AiProperties;
import com.study.ai.service.download.DocumentDownloadService;
import com.study.ai.service.download.DocumentFileValidator;
import com.study.ai.service.mapper.AiDocumentChunkMapper;
import com.study.ai.service.mapper.AiDocumentMapper;
import com.study.ai.service.parser.DocumentParser;
import com.study.ai.service.parser.DocumentParserFactory;
import com.study.ai.service.parser.ParsedDocument;
import com.study.ai.service.worker.AiTaskContext;
import com.study.ai.service.worker.AiTaskExecutionException;
import com.study.file.api.response.StudyFileResponse;
import com.study.file.api.vo.StudyFileDownloadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentParseService {

    private final StudyFileApiService studyFileApiService;

    private final DocumentDownloadService downloadService;

    private final DocumentFileValidator fileValidator;

    private final DocumentParserFactory parserFactory;

    private final DocumentChunker documentChunker;

    private final DocumentPersistenceService persistenceService;

    private final AiProperties properties;

    /**
     * 下载、解析、分块、持久化。
     */
    public AiDocumentEntity parse(
            AiTaskContext context) {

        Path filePath = null;

        try {

            Long fileId = context.getFileId();

            // 1. 查询文件元数据
            StudyFileResponse file =
                    studyFileApiService.getFile(
                            context.getStudyUserId(),
                            fileId);

            if (file == null
                    || !context.getStudyUserId()
                    .equals(file.getStudyUserId())
                    || !Integer.valueOf(1)
                    .equals(file.getStatus())) {

                throw new AiTaskExecutionException(
                        "FILE_NOT_FOUND",
                        "文件不存在或不可用",
                        false);
            }

            if (file.getFileSize() != null
                    && file.getFileSize()
                    > properties.getDocument()
                    .getMaxFileSize()) {

                throw new AiTaskExecutionException(
                        "FILE_TOO_LARGE",
                        "文件超过最大允许大小",
                        false);
            }

            // 2. 判断文件类型
            DocumentTypeEnum type;

            try {

                type = DocumentTypeEnum.fromExtension(
                        file.getExtension());

            } catch (IllegalArgumentException e) {

                throw new AiTaskExecutionException(
                        "UNSUPPORTED_DOCUMENT_TYPE",
                        e.getMessage(),
                        false);
            }

            // 3. 获取临时下载地址
            StudyFileDownloadVO downloadVO =
                    studyFileApiService.getDownloadUrl(
                            context.getStudyUserId(),
                            fileId);

            // 4. 下载文件
            context.updateProgress(
                    com.study.ai.api.enums.AiTaskStageEnum
                            .FILE_DOWNLOADING,
                    10);

            filePath = downloadService.download(
                    downloadVO,
                    type.name());

            context.checkOwnership();

            // 5. 检查文件真实性
            fileValidator.validate(filePath, type);

            // 6. 计算文件SHA256
            String fileHash = calculateHash(filePath);

            // 7. 获取解析器
            DocumentParser parser =
                    parserFactory.getParser(type);

            context.updateProgress(
                    com.study.ai.api.enums.AiTaskStageEnum
                            .DOCUMENT_PARSING,
                    25);

            // 8. 解析文档
            ParsedDocument parsedDocument;

            try {

                parsedDocument = parser.parse(filePath);

            } catch (AiTaskExecutionException e) {

                throw e;

            } catch (Exception e) {

                throw new AiTaskExecutionException(
                        "DOCUMENT_PARSE_FAILED",
                        "文档解析失败，请检查文件是否损坏或受密码保护",
                        false,
                        e);
            }

            context.checkOwnership();

            // 9. 文本分块
            context.updateProgress(
                    com.study.ai.api.enums.AiTaskStageEnum
                            .DOCUMENT_CHUNKING,
                    40);

            List<DocumentChunk> chunks =
                    documentChunker.chunk(parsedDocument);

            if (chunks.isEmpty()) {

                throw new AiTaskExecutionException(
                        "DOCUMENT_CHUNK_EMPTY",
                        "文档没有生成有效文本分块",
                        false);
            }

            context.checkOwnership();

            // 10. 持久化
            context.updateProgress(
                    com.study.ai.api.enums.AiTaskStageEnum
                            .RESULT_PERSISTING,
                    95);

            return persistenceService.saveDocument(
                    context,
                    file,
                    type,
                    parsedDocument,
                    chunks,
                    fileHash);

        } catch (AiTaskExecutionException e) {

            throw e;

        } catch (Exception e) {

            throw new AiTaskExecutionException(
                    "DOCUMENT_ANALYSIS_FAILED",
                    "文档分析处理失败",
                    false,
                    e);

        } finally {

            if (filePath != null) {

                try {
                    Files.deleteIfExists(filePath);
                } catch (Exception ignored) {
                }
            }
        }
    }

    private String calculateHash(Path path)
            throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        try (InputStream input =
                     Files.newInputStream(path)) {

            byte[] buffer = new byte[8192];

            int length;

            while ((length = input.read(buffer)) != -1) {
                digest.update(buffer, 0, length);
            }
        }

        return HexFormat.of().formatHex(
                digest.digest());
    }
}