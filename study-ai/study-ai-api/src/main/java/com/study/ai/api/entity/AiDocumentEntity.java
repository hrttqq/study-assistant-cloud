package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_document")
public class AiDocumentEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String studyUserId;

    private Long userExamId;

    private Long fileId;

    private String documentName;

    private String documentType;

    private Integer documentVersion;

    private String fileHash;

    private String parserType;

    private String parserVersion;

    private Integer pageCount;

    private Integer characterCount;

    private Integer chunkCount;

    @TableField(select = false)
    private String contentText;

    private String summary;

    private String parseStatus;

    private String analysisStatus;

    private Integer isLatest;

    private String errorMessage;

    private LocalDateTime parsedAt;

    @TableLogic(value = "0", delval = "1")
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
