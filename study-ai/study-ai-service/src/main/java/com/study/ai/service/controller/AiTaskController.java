package com.study.ai.service.controller;

import com.study.ai.api.response.AiTaskResponse;
import com.study.ai.api.service.AiTaskService;
import com.study.common.core.context.UserContext;
import com.study.common.core.model.ResultMode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/ai/tasks")
@RequiredArgsConstructor
public class AiTaskController {

    private final AiTaskService aiTaskService;

    @GetMapping("/{taskId}")
    public ResultMode<AiTaskResponse> getTask(
            @PathVariable("taskId") Long taskId) {

        return wrap(
                aiTaskService.getTask(
                        currentUserId(),
                        taskId));
    }

    @PostMapping("/{taskId}/retry")
    public ResultMode<AiTaskResponse> retryTask(
            @PathVariable("taskId") Long taskId) {

        return wrap(
                aiTaskService.retryTask(
                        currentUserId(),
                        taskId));
    }

    @PostMapping("/{taskId}/cancel")
    public ResultMode<AiTaskResponse> cancelTask(
            @PathVariable("taskId") Long taskId) {

        return wrap(
                aiTaskService.cancelTask(
                        currentUserId(),
                        taskId));
    }

    private String currentUserId() {

        String userId = UserContext.getUserId();

        if (userId == null || userId.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "用户未登录");
        }

        return userId;
    }

    private <T> ResultMode<T> wrap(T data) {

        ResultMode<T> result = new ResultMode<>();

        result.setData(data);

        return result;
    }
}