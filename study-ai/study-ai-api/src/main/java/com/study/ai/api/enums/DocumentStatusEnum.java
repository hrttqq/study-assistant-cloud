package com.study.ai.api.enums;

/**
 * 文档处理状态；解析阶段使用 PARSING，分析阶段使用 RUNNING，其余状态可共用。
 */
public enum DocumentStatusEnum {

    /**
     * 等待处理。
     */
    PENDING,

    /**
     * 正在解析文档。
     */
    PARSING,

    /**
     * 正在执行文档分析。
     */
    RUNNING,

    /**
     * 处理成功。
     */
    SUCCESS,

    /**
     * 处理失败。
     */
    FAILED
}
