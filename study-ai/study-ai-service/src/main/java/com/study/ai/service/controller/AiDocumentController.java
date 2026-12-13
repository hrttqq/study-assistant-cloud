package com.study.ai.service.controller;

import com.study.ai.api.dto.DocumentAnalyzeRequest;
import com.study.ai.api.response.AiTaskResponse;
import com.study.ai.api.service.AiDocumentService;
import com.study.common.core.context.UserContext;
import com.study.common.core.model.ResultMode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * 文档分析接口，读取当前登录用户身份并提交异步分析任务。
 */
@RestController
@RequestMapping("/ai/documents")
@RequiredArgsConstructor
public class AiDocumentController {

    /**
     * 文档分析业务服务。
     */
    private final AiDocumentService aiDocumentService;

    /**
     * 校验登录身份和请求参数，提交文档分析任务并返回任务信息。
     *
     * @param request 文档分析请求参数
     * @return 包含任务信息的统一响应
     */
    @PostMapping("/analyze")
    public ResultMode<AiTaskResponse> analyze(@Valid @RequestBody DocumentAnalyzeRequest request) {

        String studyUserId = UserContext.getUserId();

        if (studyUserId == null || studyUserId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
        }

        AiTaskResponse response = aiDocumentService.analyzeDocument(studyUserId, request);

        ResultMode<AiTaskResponse> result = new ResultMode<>();

        result.setData(response);

        return result;
    }
}
