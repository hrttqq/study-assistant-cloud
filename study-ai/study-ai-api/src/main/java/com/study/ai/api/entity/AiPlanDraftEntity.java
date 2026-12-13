package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * AI 学习计划草稿实体，对应 ai_plan_draft 表，记录生成结果及正式计划确认信息。
 */
@Data
@TableName("ai_plan_draft")
public class AiPlanDraftEntity {

    /**
     * 学习计划草稿主键，由 MyBatis-Plus 分配 ID。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 生成该计划草稿的 AI 任务 ID。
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
     * 学习计划草稿名称。
     */
    private String draftName;

    /**
     * 生成计划时的输入参数快照，以 JSON 字符串保存。
     */
    private String inputSnapshot;

    /**
     * 生成的学习计划草稿内容，以 JSON 字符串保存。
     */
    private String draftContent;

    /**
     * 学习计划开始日期。
     */
    private LocalDate startDate;

    /**
     * 学习计划结束日期。
     */
    private LocalDate endDate;

    /**
     * 每日目标学习时长，单位：分钟。
     */
    private Integer dailyMinutes;

    /**
     * 计划总天数。
     */
    private Integer totalDays;

    /**
     * 计划总学习时长，单位：分钟。
     */
    private Integer totalMinutes;

    /**
     * 生成内容或执行调用所使用的模型标识。
     */
    private String modelCode;

    /**
     * 生成内容时使用的提示词版本。
     */
    private String promptVersion;

    /**
     * 计划草稿 JSON 数据结构版本。
     */
    private String schemaVersion;

    /**
     * 草稿状态：DRAFT 草稿、CONFIRMING 确认中、CONFIRMED 已确认、EXPIRED 已过期。
     */
    private String status;

    /**
     * 草稿确认后生成的正式学习计划 ID。
     */
    private Long confirmedPlanId;

    /**
     * 草稿确认时间。
     */
    private LocalDateTime confirmedAt;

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
