package com.study.ai.api.service;

import com.study.ai.api.entity.AiTaskEntity;
import com.study.ai.api.response.AiTaskResponse;

public interface AiTaskService {

    AiTaskResponse createTask(AiTaskEntity entity);

    AiTaskResponse getTask(
            String studyUserId,
            Long taskId);

    AiTaskResponse retryTask(
            String studyUserId,
            Long taskId);

    AiTaskResponse cancelTask(
            String studyUserId,
            Long taskId);
}