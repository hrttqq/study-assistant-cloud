package com.study.ai.api.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 任务详情响应，提供任务状态、执行阶段、进度及错误信息。
 */
@Data
public class AiTaskResponse {

    /**
     * AI 任务 ID，以字符串返回，避免前端处理长整型 ID 时丢失精度。
     */
    private String taskId;

    /**
     * 用户备考目标记录 ID，以字符串返回，非标准考试项目 ID。
     */
    private String userExamId;

    /**
     * 关联的文件 ID，以字符串返回；未关联文件时可为空。
     */
    private String fileId;

    /**
     * 任务类型，取值对应 AiTaskTypeEnum 的枚举名称。
     */
    private String taskType;

    /**
     * 任务名称，用于展示当前任务的用途。
     */
    private String taskName;

    /**
     * 任务状态，取值对应 AiTaskStatusEnum 的枚举名称。
     */
    private String status;

    /**
     * 当前执行阶段，取值对应 AiTaskStageEnum 的枚举名称。
     */
    private String currentStage;

    /**
     * 任务完成进度，范围 0～100，100 表示处理完成。
     */
    private Integer progress;

    /**
     * 已重试次数。
     */
    private Integer retryCount;

    /**
     * 允许的最大重试次数。
     */
    private Integer maxRetries;

    /**
     * 处理失败时的错误编码。
     */
    private String errorCode;

    /**
     * 处理失败时的错误描述。
     */
    private String errorMessage;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 任务开始执行时间。
     */
    private LocalDateTime startedAt;

    /**
     * 任务执行结束时间。
     */
    private LocalDateTime finishedAt;
}
