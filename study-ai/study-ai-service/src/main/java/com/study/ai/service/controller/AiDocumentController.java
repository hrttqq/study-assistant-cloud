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

@RestController
@RequestMapping("/ai/documents")
@RequiredArgsConstructor
public class AiDocumentController {

    private final AiDocumentService aiDocumentService;

    @PostMapping("/analyze")
    public ResultMode<AiTaskResponse> analyze(
            @Valid @RequestBody
            DocumentAnalyzeRequest request) {

        String studyUserId = UserContext.getUserId();

        if (studyUserId == null
                || studyUserId.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "用户未登录");
        }

        AiTaskResponse response =
                aiDocumentService.analyzeDocument(
                        studyUserId,
                        request);

        ResultMode<AiTaskResponse> result =
                new ResultMode<>();

        result.setData(response);

        return result;
    }
}