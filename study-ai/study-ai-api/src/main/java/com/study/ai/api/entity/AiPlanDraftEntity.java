package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("ai_plan_draft")
public class AiPlanDraftEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long taskId;

    private String studyUserId;

    private Long userExamId;

    private String draftName;

    private String inputSnapshot;

    private String draftContent;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer dailyMinutes;

    private Integer totalDays;

    private Integer totalMinutes;

    private String modelCode;

    private String promptVersion;

    private String schemaVersion;

    private String status;

    private Long confirmedPlanId;

    private LocalDateTime confirmedAt;

    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}