package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_task")
public class AiTaskEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private String studyUserId;

    private Long userExamId;

    private Long fileId;

    private String taskType;

    private String taskName;

    private String status;

    private String currentStage;

    private Integer progress;

    private Integer priority;

    private String requestParams;

    private String resultData;

    private String idempotencyKey;

    private Integer retryCount;

    private Integer maxRetries;

    private LocalDateTime nextRetryTime;

    private String workerId;

    private Long executionVersion;

    private LocalDateTime heartbeatTime;

    private String errorCode;

    private String errorMessage;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
