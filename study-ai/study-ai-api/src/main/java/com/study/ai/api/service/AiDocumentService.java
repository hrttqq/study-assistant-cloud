package com.study.ai.api.service;

import com.study.ai.api.dto.DocumentAnalyzeRequest;
import com.study.ai.api.response.AiTaskResponse;

public interface AiDocumentService {

    AiTaskResponse analyzeDocument(
            String studyUserId,
            DocumentAnalyzeRequest request);
}