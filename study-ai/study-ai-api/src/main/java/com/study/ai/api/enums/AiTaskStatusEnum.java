package com.study.ai.api.enums;

/**
 * AI 异步任务状态，与 ai_task.status 字段对应。
 */
public enum AiTaskStatusEnum {

    /**
     * 等待调度执行。
     */
    PENDING,

    /**
     * 正在执行。
     */
    RUNNING,

    /**
     * 执行成功。
     */
    SUCCESS,

    /**
     * 执行失败。
     */
    FAILED,

    /**
     * 任务已取消。
     */
    CANCELLED
}
