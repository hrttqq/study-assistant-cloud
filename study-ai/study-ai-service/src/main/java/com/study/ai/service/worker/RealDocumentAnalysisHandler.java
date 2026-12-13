package com.study.ai.service.worker;

import com.study.ai.api.enums.AiTaskStageEnum;
import com.study.ai.api.enums.AiTaskTypeEnum;
import com.study.ai.service.service.DocumentParseService;
import com.study.ai.api.entity.AiDocumentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "study.ai.task",
        name = "mock-enabled",
        havingValue = "false",
        matchIfMissing = true
)
public class RealDocumentAnalysisHandler
        implements AiTaskHandler {

    private final DocumentParseService documentParseService;

    @Override
    public AiTaskTypeEnum supportType() {
        return AiTaskTypeEnum.DOCUMENT_ANALYSIS;
    }

    @Override
    public Object execute(
            AiTaskContext context) {

        context.updateProgress(
                AiTaskStageEnum.FILE_DOWNLOADING,
                10);

        AiDocumentEntity document =
                documentParseService.parse(context);

        context.checkOwnership();

        context.updateProgress(
                AiTaskStageEnum.RESULT_PERSISTING,
                99);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put(
                "mock",
                false);

        result.put(
                "documentId",
                String.valueOf(document.getId()));

        result.put(
                "fileId",
                String.valueOf(document.getFileId()));

        result.put(
                "documentType",
                document.getDocumentType());

        result.put(
                "documentVersion",
                document.getDocumentVersion());

        result.put(
                "pageCount",
                document.getPageCount());

        result.put(
                "characterCount",
                document.getCharacterCount());

        result.put(
                "chunkCount",
                document.getChunkCount());

        result.put(
                "message",
                "文档解析及文本分块完成");

        return result;
    }
}