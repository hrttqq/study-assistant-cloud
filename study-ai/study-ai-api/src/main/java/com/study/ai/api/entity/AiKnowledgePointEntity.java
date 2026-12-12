package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge_point")
public class AiKnowledgePointEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String studyUserId;

    private Long userExamId;

    private Long parentId;

    private String title;

    private String content;

    private String summary;

    private String chapterPath;

    private String knowledgeType;

    private String knowledgeHash;

    private Integer importance;

    private Integer difficulty;

    private Integer estimatedMinutes;

    private String keywords;

    private String tags;

    private String modelCode;

    private String promptVersion;

    private String status;

    private Integer sortOrder;

    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}