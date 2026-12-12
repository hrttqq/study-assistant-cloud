package com.study.ai.api.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiTaskResponse {

    private String taskId;

    private String userExamId;

    private String fileId;

    private String taskType;

    private String taskName;

    private String status;

    private String currentStage;

    private Integer progress;

    private Integer retryCount;

    private Integer maxRetries;

    private String errorCode;

    private String errorMessage;

    private LocalDateTime createTime;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;
}