package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 文档解析记录，对应 ai_document 表，保存文档版本、解析正文及分析状态。
 */
@Data
@TableName("ai_document")
public class AiDocumentEntity {

    /**
     * 文档解析记录主键，由 MyBatis-Plus 分配 ID。
     */
    @TableId(type = IdType.ASSIGN_ID)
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
     * 文档名称。
     */
    private String documentName;

    /**
     * 文档格式，取值对应 DocumentTypeEnum：PDF 或 DOCX。
     */
    private String documentType;

    /**
     * 同一用户、备考目标和文件下的文档解析记录版本号。
     */
    private Integer documentVersion;

    /**
     * 原始文件的 SHA-256 摘要。
     */
    private String fileHash;

    /**
     * 文档解析器类型。
     */
    private String parserType;

    /**
     * 文档解析器版本。
     */
    private String parserVersion;

    /**
     * 文档页数。
     */
    private Integer pageCount;

    /**
     * 文本字符数量。
     */
    private Integer characterCount;

    /**
     * 文档拆分后的文本块数量。
     */
    private Integer chunkCount;

    /**
     * 文档解析后的完整正文；默认查询不加载该大字段，需显式选择。
     */
    @TableField(select = false)
    private String contentText;

    /**
     * 文档内容摘要。
     */
    private String summary;

    /**
     * 解析状态：PENDING 待解析、PARSING 解析中、SUCCESS 成功、FAILED 失败。
     */
    private String parseStatus;

    /**
     * 分析状态：PENDING 待分析、RUNNING 分析中、SUCCESS 成功、FAILED 失败。
     */
    private String analysisStatus;

    /**
     * 是否为最新文档版本：1 是，0 否。
     */
    private Integer isLatest;

    /**
     * 处理失败时的错误描述。
     */
    private String errorMessage;

    /**
     * 文档解析完成时间。
     */
    private LocalDateTime parsedAt;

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
