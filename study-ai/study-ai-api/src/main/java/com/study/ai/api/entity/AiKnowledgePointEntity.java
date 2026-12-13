package com.study.ai.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 考试知识点实体，对应 ai_knowledge_point 表，保存提取后的知识内容及层级关系。
 */
@Data
@TableName("ai_knowledge_point")
public class AiKnowledgePointEntity {

    /**
     * 知识点主键，由 MyBatis-Plus 分配 ID。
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
     * 父级知识点 ID，用于组织知识点层级。
     */
    private Long parentId;

    /**
     * 知识点标题。
     */
    private String title;

    /**
     * 知识点详细解释。
     */
    private String content;

    /**
     * 知识点内容摘要。
     */
    private String summary;

    /**
     * 文本所属章节的层级路径。
     */
    private String chapterPath;

    /**
     * 知识点类型。
     */
    private String knowledgeType;

    /**
     * 知识点内容标准化后的摘要，用于同一用户备考目标下的知识点去重。
     */
    private String knowledgeHash;

    /**
     * 知识点重要程度，取值范围 1～5。
     */
    private Integer importance;

    /**
     * 知识点学习难度，取值范围 1～5。
     */
    private Integer difficulty;

    /**
     * 建议学习该知识点的时长，单位：分钟。
     */
    private Integer estimatedMinutes;

    /**
     * 知识点关键词，以 JSON 字符串保存。
     */
    private String keywords;

    /**
     * 知识点标签，以 JSON 字符串保存。
     */
    private String tags;

    /**
     * 生成内容或执行调用所使用的模型标识。
     */
    private String modelCode;

    /**
     * 生成内容时使用的提示词版本。
     */
    private String promptVersion;

    /**
     * 知识点状态：ACTIVE 启用、INACTIVE 停用、PENDING_REVIEW 待审核。
     */
    private String status;

    /**
     * 知识点排序值。
     */
    private Integer sortOrder;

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
