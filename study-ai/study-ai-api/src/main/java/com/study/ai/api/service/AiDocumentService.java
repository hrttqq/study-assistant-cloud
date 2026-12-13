package com.study.ai.api.service;

import com.study.ai.api.dto.DocumentAnalyzeRequest;
import com.study.ai.api.response.AiTaskResponse;

/**
 * 文档分析业务接口，负责提交学习资料的异步分析任务。
 */
public interface AiDocumentService {

    /**
     * 提交文档分析任务，校验备考目标和资料归属后按幂等规则创建任务。
     *
     * @param studyUserId 当前登录用户的业务 ID
     * @param request 文档分析参数
     * @return 已创建的任务或幂等命中的已有任务
     */
    AiTaskResponse analyzeDocument(String studyUserId, DocumentAnalyzeRequest request);
}
