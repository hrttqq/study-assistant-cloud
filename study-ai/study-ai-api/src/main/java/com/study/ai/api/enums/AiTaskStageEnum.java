package com.study.ai.api.enums;

/**
 * AI 任务执行阶段，用于描述任务当前正在进行的处理步骤。
 */
public enum AiTaskStageEnum {

    /**
     * 任务已创建。
     */
    CREATED,

    /**
     * 下载待处理的资料文件。
     */
    FILE_DOWNLOADING,

    /**
     * 解析文档正文。
     */
    DOCUMENT_PARSING,

    /**
     * 将文档正文拆分为文本块。
     */
    DOCUMENT_CHUNKING,

    /**
     * 从文本块提取知识点。
     */
    KNOWLEDGE_EXTRACTION,

    /**
     * 合并和去重提取出的知识点。
     */
    KNOWLEDGE_MERGING,

    /**
     * 生成学习计划。
     */
    PLAN_GENERATING,

    /**
     * 校验处理结果。
     */
    RESULT_VALIDATING,

    /**
     * 持久化处理结果。
     */
    RESULT_PERSISTING,

    /**
     * 任务处理完成。
     */
    COMPLETED
}
