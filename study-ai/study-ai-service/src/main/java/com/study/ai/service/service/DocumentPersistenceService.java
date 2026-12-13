package com.study.ai.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.study.ai.api.entity.AiDocumentChunkEntity;
import com.study.ai.api.entity.AiDocumentEntity;
import com.study.ai.api.enums.DocumentStatusEnum;
import com.study.ai.api.enums.DocumentTypeEnum;
import com.study.ai.service.chunk.DocumentChunk;
import com.study.ai.service.mapper.AiDocumentChunkMapper;
import com.study.ai.service.mapper.AiDocumentMapper;
import com.study.ai.service.parser.ParsedDocument;
import com.study.ai.service.worker.AiTaskContext;
import com.study.file.api.response.StudyFileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentPersistenceService {
    private final AiDocumentMapper documentMapper;

    private final AiDocumentChunkMapper chunkMapper;

    // 将上面 saveDocument() 方法放在这里
    /**
     * 文档及分块必须在同一事务中保存。
     */
    @Transactional(rollbackFor = Exception.class)
    public AiDocumentEntity saveDocument(
            AiTaskContext context,
            StudyFileResponse file,
            DocumentTypeEnum type,
            ParsedDocument parsed,
            List<DocumentChunk> chunks,
            String fileHash) {

        LocalDateTime now = LocalDateTime.now();

        // 查询当前文件的最新解析版本
        AiDocumentEntity latest =
                documentMapper.selectOne(
                        new LambdaQueryWrapper<AiDocumentEntity>()
                                .eq(AiDocumentEntity::getStudyUserId,
                                        context.getStudyUserId())
                                .eq(AiDocumentEntity::getUserExamId,
                                        context.getUserExamId())
                                .eq(AiDocumentEntity::getFileId,
                                        context.getFileId())
                                .eq(AiDocumentEntity::getIsLatest, 1)
                                .orderByDesc(
                                        AiDocumentEntity::getDocumentVersion)
                                .last("LIMIT 1"));

        // 同一文件内容已经解析成功，直接复用
        if (latest != null
                && fileHash.equals(latest.getFileHash())
                && DocumentStatusEnum.SUCCESS.name()
                .equals(latest.getParseStatus())) {

            return latest;
        }

        int version = latest == null
                ? 1
                : latest.getDocumentVersion() + 1;

        // 原版本不再是最新版本
        if (latest != null) {

            documentMapper.update(
                    null,
                    new LambdaUpdateWrapper<AiDocumentEntity>()
                            .eq(AiDocumentEntity::getId,
                                    latest.getId())
                            .eq(AiDocumentEntity::getIsLatest, 1)
                            .set(AiDocumentEntity::getIsLatest, 0));
        }

        // 创建文档记录
        AiDocumentEntity document =
                new AiDocumentEntity();

        document.setStudyUserId(
                context.getStudyUserId());

        document.setUserExamId(
                context.getUserExamId());

        document.setFileId(
                context.getFileId());

        document.setDocumentName(
                file.getOriginalName());

        document.setDocumentType(type.name());

        document.setDocumentVersion(version);

        document.setFileHash(fileHash);

        document.setParserType(
                parsed.getParserType());

        document.setParserVersion(
                parsed.getParserVersion());

        document.setPageCount(
                parsed.getPageCount());

        document.setCharacterCount(
                parsed.getCharacterCount());

        document.setChunkCount(chunks.size());

        document.setContentText(
                parsed.getFullText());

        document.setParseStatus(
                DocumentStatusEnum.SUCCESS.name());

        document.setAnalysisStatus(
                DocumentStatusEnum.PENDING.name());

        document.setIsLatest(1);

        document.setParsedAt(now);

        document.setDeleted(0);

        document.setCreateTime(now);

        document.setUpdateTime(now);

        documentMapper.insert(document);

        // 保存分块
        for (DocumentChunk source : chunks) {

            AiDocumentChunkEntity chunk =
                    new AiDocumentChunkEntity();

            chunk.setDocumentId(document.getId());

            chunk.setChunkIndex(
                    source.getChunkIndex());

            chunk.setSectionTitle(
                    source.getSectionTitle());

            chunk.setChapterPath(
                    source.getChapterPath());

            chunk.setContent(
                    source.getContent());

            chunk.setContentHash(
                    source.getContentHash());

            chunk.setStartPage(
                    source.getStartPage());

            chunk.setEndPage(
                    source.getEndPage());

            chunk.setStartOffset(
                    source.getStartOffset());

            chunk.setEndOffset(
                    source.getEndOffset());

            chunk.setCharacterCount(
                    source.getCharacterCount());

            chunk.setTokenEstimate(
                    source.getTokenEstimate());

            chunk.setAnalysisStatus(
                    DocumentStatusEnum.PENDING.name());

            chunk.setDeleted(0);

            chunk.setCreateTime(now);

            chunk.setUpdateTime(now);

            chunkMapper.insert(chunk);
        }

        return document;
    }
}
