package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_model_call_log")
public class AiModelCallLogEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long taskId;

    private String studyUserId;

    private Long userExamId;

    private String requestId;

    private String providerRequestId;

    private String providerCode;

    private String modelCode;

    private String callType;

    private String promptVersion;

    private Long inputTokens;

    private Long outputTokens;

    private Long totalTokens;

    private BigDecimal estimatedCost;

    private String currency;

    private Long durationMs;

    private String status;

    private String errorCode;

    private String errorMessage;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}