package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档文本分块实体，对应 ai_document_chunk 表，保存分块正文及其原文位置。
 */
@Data
@TableName("ai_document_chunk")
public class AiDocumentChunkEntity {

    /**
     * 文档分块主键，由 MyBatis-Plus 分配 ID。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联的文档解析记录 ID，对应 ai_document.id。
     */
    private Long documentId;

    /**
     * 文档内的分块顺序号，与文档 ID 组合唯一。
     */
    private Integer chunkIndex;

    /**
     * 分块所属章节的标题。
     */
    private String sectionTitle;

    /**
     * 文本所属章节的层级路径。
     */
    private String chapterPath;

    /**
     * 分块正文内容。
     */
    private String content;

    /**
     * 分块内容的 SHA-256 摘要。
     */
    private String contentHash;

    /**
     * 原文引用的起始页码。
     */
    private Integer startPage;

    /**
     * 原文引用的结束页码。
     */
    private Integer endPage;

    /**
     * 分块在文档完整正文中的起始偏移量。
     */
    private Integer startOffset;

    /**
     * 分块在文档完整正文中的结束偏移量。
     */
    private Integer endOffset;

    /**
     * 文本字符数量。
     */
    private Integer characterCount;

    /**
     * 分块文本的预估 Token 数量，非模型实际计费用量。
     */
    private Integer tokenEstimate;

    /**
     * 分析状态：PENDING 待分析、RUNNING 分析中、SUCCESS 成功、FAILED 失败。
     */
    private String analysisStatus;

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
