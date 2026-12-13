package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 异步任务实体，对应 ai_task 表，记录任务调度、执行进度、重试及错误信息。
 */
@Data
@TableName("ai_task")
public class AiTaskEntity {

    /**
     * AI 任务主键，由 MyBatis-Plus 分配 ID。
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 系统用户业务 ID，标识数据所属用户。
     */
    private String studyUserId;

    /**
     * 用户备考目标记录 ID，关联 study_user_exam.id，非标准考试项目 ID。
     */
    private Long userExamId;

    /**
     * 文件服务中的文件 ID；文档分析任务关联的原始资料文件。
     */
    private Long fileId;

    /**
     * 任务类型，取值对应 AiTaskTypeEnum 的枚举名称。
     */
    private String taskType;

    /**
     * 任务名称，用于展示当前任务的用途。
     */
    private String taskName;

    /**
     * 任务状态，取值对应 AiTaskStatusEnum：PENDING、RUNNING、SUCCESS、FAILED、CANCELLED。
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
     * 任务调度优先级。
     */
    private Integer priority;

    /**
     * 任务请求参数快照，以 JSON 字符串保存。
     */
    private String requestParams;

    /**
     * 任务处理结果摘要，以 JSON 字符串保存。
     */
    private String resultData;

    /**
     * 任务幂等键，与用户 ID 组合唯一，防止同一用户重复创建相同任务。
     */
    private String idempotencyKey;

    /**
     * 已重试次数。
     */
    private Integer retryCount;

    /**
     * 允许的最大重试次数。
     */
    private Integer maxRetries;

    /**
     * 下次允许重试的时间。
     */
    private LocalDateTime nextRetryTime;

    /**
     * 当前执行任务的工作节点标识。
     */
    private String workerId;

    /**
     * 任务执行版本，配合条件更新识别当前执行轮次，避免过期执行结果回写。
     */
    private Long executionVersion;

    /**
     * 任务执行节点最近一次上报心跳的时间。
     */
    private LocalDateTime heartbeatTime;

    /**
     * 处理失败时的错误编码。
     */
    private String errorCode;

    /**
     * 处理失败时的错误描述。
     */
    private String errorMessage;

    /**
     * 任务开始执行时间。
     */
    private LocalDateTime startedAt;

    /**
     * 任务执行结束时间。
     */
    private LocalDateTime finishedAt;

    /**
     * 逻辑删除标记：0 正常，1 已删除。
     */
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 记录最近更新时间。
     */
    private LocalDateTime updateTime;
}
