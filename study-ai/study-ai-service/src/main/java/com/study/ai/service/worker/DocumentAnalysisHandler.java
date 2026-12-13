package com.study.ai.service.worker;

import com.study.ai.api.enums.AiTaskStageEnum;
import com.study.ai.api.enums.AiTaskTypeEnum;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 文档分析模拟处理器，仅在 study.ai.task.mock-enabled=true 时注册；通过等待模拟处理阶段，不解析真实文件。
 */
@Component
@ConditionalOnProperty(prefix = "study.ai.task", name = "mock-enabled", havingValue = "true")
public class DocumentAnalysisHandler implements AiTaskHandler {

    /**
     * 声明当前模拟处理器处理文档分析任务。
     *
     * @return 处理器支持的任务类型
     */
    @Override
    public AiTaskTypeEnum supportType() {
        return AiTaskTypeEnum.DOCUMENT_ANALYSIS;
    }

    /**
     * 通过等待模拟下载、解析、分块和知识提取流程，返回模拟结果，不调用真实解析器或模型。
     *
     * @param context 携带执行权信息的任务上下文
     * @return 可序列化的任务结果
     * @throws Exception 任务执行过程中发生异常时抛出，由分发器统一处理
     */
    @Override
    public Object execute(AiTaskContext context) throws Exception {

        context.updateProgress(AiTaskStageEnum.FILE_DOWNLOADING, 10);

        Thread.sleep(2000);

        context.updateProgress(AiTaskStageEnum.DOCUMENT_PARSING, 25);

        Thread.sleep(2000);

        context.updateProgress(AiTaskStageEnum.DOCUMENT_CHUNKING, 40);

        Thread.sleep(2000);

        for (int i = 1; i <= 10; i++) {

            context.checkOwnership();

            Thread.sleep(1000);

            int progress = 40 + i * 45 / 10;

            context.updateProgress(AiTaskStageEnum.KNOWLEDGE_EXTRACTION, progress);
        }

        context.updateProgress(AiTaskStageEnum.KNOWLEDGE_MERGING, 95);

        Thread.sleep(2000);

        context.updateProgress(AiTaskStageEnum.RESULT_PERSISTING, 99);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mock", true);
        result.put("fileId", String.valueOf(context.getFileId()));
        result.put("message", "模拟任务执行成功");

        return result;
    }
}
