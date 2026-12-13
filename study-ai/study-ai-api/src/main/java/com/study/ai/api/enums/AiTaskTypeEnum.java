package com.study.ai.api.enums;

/**
 * AI 任务类型，区分文档分析、计划生成等不同处理流程。
 */
public enum AiTaskTypeEnum {

    /**
     * 文档分析任务。
     */
    DOCUMENT_ANALYSIS,

    /**
     * 学习计划生成任务。
     */
    PLAN_GENERATION,

    /**
     * 练习题生成任务类型。
     */
    QUESTION_GENERATION,

    /**
     * 复习内容生成任务类型。
     */
    REVIEW_GENERATION,

    /**
     * 知识点重建任务类型。
     */
    KNOWLEDGE_REBUILD
}
