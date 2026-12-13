package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识点资料来源实体，对应 ai_knowledge_source 表，关联知识点与原始文档分块。
 */
@Data
@TableName("ai_knowledge_source")
public class AiKnowledgeSourceEntity {

    /**
     * 知识点来源记录主键，由 MyBatis-Plus 分配 ID。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联的知识点 ID，对应 ai_knowledge_point.id。
     */
    private Long knowledgePointId;

    /**
     * 关联的文档解析记录 ID，对应 ai_document.id。
     */
    private Long documentId;

    /**
     * 关联的文档分块 ID，对应 ai_document_chunk.id。
     */
    private Long chunkId;

    /**
     * 知识点引用的原文摘录，用于追溯提取依据。
     */
    private String sourceExcerpt;

    /**
     * 原文引用的起始页码。
     */
    private Integer startPage;

    /**
     * 原文引用的结束页码。
     */
    private Integer endPage;

    /**
     * 逻辑删除标记：0 正常，1 已删除。
     */
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createTime;
}
