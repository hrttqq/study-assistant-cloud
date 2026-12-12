package com.study.ai.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DocumentAnalyzeRequest {

    @NotNull(message = "考试项目ID不能为空")
    @Positive(message = "考试项目ID不合法")
    private Long userExamId;

    @NotNull(message = "文件ID不能为空")
    @Positive(message = "文件ID不合法")
    private Long fileId;

    private Boolean forceReanalyze = false;

    @Size(max = 64, message = "请求ID长度不能超过64")
    private String requestId;
}