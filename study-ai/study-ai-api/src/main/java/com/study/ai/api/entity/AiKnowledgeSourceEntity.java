package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge_source")
public class AiKnowledgeSourceEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long knowledgePointId;

    private Long documentId;

    private Long chunkId;

    private String sourceExcerpt;

    private Integer startPage;

    private Integer endPage;

    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    private LocalDateTime createTime;
}