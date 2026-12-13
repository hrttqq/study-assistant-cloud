package com.study.ai.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交文档分析任务的请求参数，关联当前用户的备考目标与学习资料文件。
 */
@Data
public class DocumentAnalyzeRequest {

    /**
     * 用户备考目标记录 ID，关联 study_user_exam.id，非标准考试项目 ID。
     */
    @NotNull(message = "考试项目ID不能为空")
    @Positive(message = "考试项目ID不合法")
    private Long userExamId;

    /**
     * 待分析的文件 ID，文件须属于当前用户且已关联指定的备考目标。
     */
    @NotNull(message = "文件ID不能为空")
    @Positive(message = "文件ID不合法")
    private Long fileId;

    /**
     * 是否强制重新分析，默认 false；为 true 时通过 requestId 区分新的分析任务。
     */
    private Boolean forceReanalyze = false;

    /**
     * 强制重新分析时必填的请求标识，限 1～64 位字母、数字、下划线或连字符；相同标识用于请求幂等。
     */
    @Size(max = 64, message = "请求ID长度不能超过64")
    private String requestId;
}
