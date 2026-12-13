package com.study.ai.api.constant;

/**
 * AI 模块公共常量，统一定义业务类型、任务进度、重试次数及逻辑删除标记。
 */
public class AiConstants {

    /**
     * 常量容器无需实例化。
     */
    private AiConstants() {
    }

    /**
     * 用户备考目标业务类型，用于查询与该目标关联的学习资料。
     */
    public static final String BUSINESS_TYPE_USER_EXAM = "USER_EXAM";

    /**
     * 默认最大重试次数。
     */
    public static final int DEFAULT_MAX_RETRIES = 3;

    /**
     * 任务初始进度：0。
     */
    public static final int INITIAL_PROGRESS = 0;

    /**
     * 任务完成进度：100。
     */
    public static final int COMPLETED_PROGRESS = 100;

    /**
     * 逻辑删除标记：正常记录。
     */
    public static final int NOT_DELETED = 0;

    /**
     * 逻辑删除标记：已删除记录。
     */
    public static final int DELETED = 1;

    /**
     * 计划草稿默认 JSON 数据结构版本。
     */
    public static final String DEFAULT_SCHEMA_VERSION = "1.0";
}
