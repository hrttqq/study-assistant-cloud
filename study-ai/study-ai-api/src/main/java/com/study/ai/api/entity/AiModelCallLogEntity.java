package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI 模型调用日志，对应 ai_model_call_log 表，记录调用标识、Token 用量、耗时及预估费用。
 */
@Data
@TableName("ai_model_call_log")
public class AiModelCallLogEntity {

    /**
     * 模型调用日志主键，由 MyBatis-Plus 分配 ID。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联的 AI 异步任务 ID。
     */
    private Long taskId;

    /**
     * 系统用户业务 ID，标识数据所属用户。
     */
    private String studyUserId;

    /**
     * 用户备考目标记录 ID，关联 study_user_exam.id，非标准考试项目 ID。
     */
    private Long userExamId;

    /**
     * 本地请求唯一标识，用于关联调用日志和排查问题。
     */
    private String requestId;

    /**
     * 模型供应商返回的请求标识，用于跨系统追踪。
     */
    private String providerRequestId;

    /**
     * 模型供应商标识。
     */
    private String providerCode;

    /**
     * 生成内容或执行调用所使用的模型标识。
     */
    private String modelCode;

    /**
     * 模型调用的业务类型。
     */
    private String callType;

    /**
     * 生成内容时使用的提示词版本。
     */
    private String promptVersion;

    /**
     * 模型输入 Token 数量。
     */
    private Long inputTokens;

    /**
     * 模型输出 Token 数量。
     */
    private Long outputTokens;

    /**
     * 本次模型调用的总 Token 数量。
     */
    private Long totalTokens;

    /**
     * 本次模型调用的预估费用，币种由 currency 指定，非最终结算金额。
     */
    private BigDecimal estimatedCost;

    /**
     * 预估费用使用的币种代码。
     */
    private String currency;

    /**
     * 模型调用耗时，单位：毫秒。
     */
    private Long durationMs;

    /**
     * 本次模型调用的执行状态。
     */
    private String status;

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
     * 记录最近更新时间。
     */
    private LocalDateTime updateTime;
}
