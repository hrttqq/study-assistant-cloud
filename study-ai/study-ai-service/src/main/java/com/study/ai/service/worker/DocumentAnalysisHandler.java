package com.study.ai.service.worker;

import com.study.ai.api.enums.AiTaskStageEnum;
import com.study.ai.api.enums.AiTaskTypeEnum;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@ConditionalOnProperty(
        prefix = "study.ai.task",
        name = "mock-enabled",
        havingValue = "true"
)
public class DocumentAnalysisHandler
        implements AiTaskHandler {

    @Override
    public AiTaskTypeEnum supportType() {

        return AiTaskTypeEnum.DOCUMENT_ANALYSIS;
    }

    @Override
    public Object execute(AiTaskContext context)
            throws Exception {

        context.updateProgress(
                AiTaskStageEnum.FILE_DOWNLOADING, 10);

        Thread.sleep(2000);

        context.updateProgress(
                AiTaskStageEnum.DOCUMENT_PARSING, 25);

        Thread.sleep(2000);

        context.updateProgress(
                AiTaskStageEnum.DOCUMENT_CHUNKING, 40);

        Thread.sleep(2000);

        for (int i = 1; i <= 10; i++) {

            context.checkOwnership();

            Thread.sleep(1000);

            int progress = 40 + i * 45 / 10;

            context.updateProgress(
                    AiTaskStageEnum.KNOWLEDGE_EXTRACTION,
                    progress);
        }

        context.updateProgress(
                AiTaskStageEnum.KNOWLEDGE_MERGING, 95);

        Thread.sleep(2000);

        context.updateProgress(
                AiTaskStageEnum.RESULT_PERSISTING, 99);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("mock", true);

        result.put(
                "fileId",
                String.valueOf(context.getFileId()));

        result.put("message", "模拟任务执行成功");

        return result;
    }
}