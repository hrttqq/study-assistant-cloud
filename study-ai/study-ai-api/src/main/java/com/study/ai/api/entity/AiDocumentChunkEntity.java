package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_document_chunk")
public class AiDocumentChunkEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long documentId;

    private Integer chunkIndex;

    private String sectionTitle;

    private String chapterPath;

    private String content;

    private String contentHash;

    private Integer startPage;

    private Integer endPage;

    private Integer startOffset;

    private Integer endOffset;

    private Integer characterCount;

    private Integer tokenEstimate;

    private String analysisStatus;

    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}