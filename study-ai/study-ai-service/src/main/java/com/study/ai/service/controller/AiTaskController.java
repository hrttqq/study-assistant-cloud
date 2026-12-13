package com.study.ai.service.controller;

import com.study.ai.api.response.AiTaskResponse;
import com.study.ai.api.service.AiTaskService;
import com.study.common.core.context.UserContext;
import com.study.common.core.model.ResultMode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * AI 任务接口，提供当前用户的任务查询、失败重试及待执行任务取消操作。
 */
@RestController
@RequestMapping("/ai/tasks")
@RequiredArgsConstructor
public class AiTaskController {

    /**
     * 异步任务业务服务。
     */
    private final AiTaskService aiTaskService;

    /**
     * 查询当前登录用户的任务详情。
     *
     * @param taskId AI 任务 ID
     * @return 包含任务详情的统一响应
     */
    @GetMapping("/{taskId}")
    public ResultMode<AiTaskResponse> getTask(@PathVariable("taskId") Long taskId) {

        return wrap(aiTaskService.getTask(currentUserId(), taskId));
    }

    /**
     * 重新提交当前用户已失败的任务。
     *
     * @param taskId AI 任务 ID
     * @return 包含任务详情的统一响应
     */
    @PostMapping("/{taskId}/retry")
    public ResultMode<AiTaskResponse> retryTask(@PathVariable("taskId") Long taskId) {

        return wrap(aiTaskService.retryTask(currentUserId(), taskId));
    }

    /**
     * 取消当前用户仍在等待执行的任务。
     *
     * @param taskId AI 任务 ID
     * @return 包含任务详情的统一响应
     */
    @PostMapping("/{taskId}/cancel")
    public ResultMode<AiTaskResponse> cancelTask(
            @PathVariable("taskId") Long taskId) {

        return wrap(aiTaskService.cancelTask(currentUserId(), taskId));
    }

    /**
     * 读取当前登录用户业务 ID，缺少身份时返回未认证错误。
     *
     * @return 当前登录用户的业务 ID
     */
    private String currentUserId() {

        String userId = UserContext.getUserId();

        if (userId == null || userId.isBlank()) {

            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
        }

        return userId;
    }

    /**
     * 将业务数据封装为统一响应。
     *
     * @param data 待封装的业务数据
     * @return 统一响应对象
     */
    private <T> ResultMode<T> wrap(T data) {

        ResultMode<T> result = new ResultMode<>();

        result.setData(data);

        return result;
    }
}
