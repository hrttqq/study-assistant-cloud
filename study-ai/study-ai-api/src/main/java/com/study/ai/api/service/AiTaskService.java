package com.study.ai.api.service;

import com.study.ai.api.entity.AiTaskEntity;
import com.study.ai.api.response.AiTaskResponse;

/**
 * AI 异步任务业务接口，提供幂等创建、查询、失败重试与取消操作。
 */
public interface AiTaskService {

    /**
     * 按用户 ID 与幂等键创建任务；已存在且业务参数一致时返回原任务。
     *
     * @param entity 待创建的任务及其业务参数
     * @return 新建或已存在的任务详情
     */
    AiTaskResponse createTask(AiTaskEntity entity);

    /**
     * 查询当前用户的任务，不允许访问其他用户的任务。
     *
     * @param studyUserId 当前登录用户的业务 ID
     * @param taskId AI 任务 ID
     * @return 任务详情
     */
    AiTaskResponse getTask(
            String studyUserId,
            Long taskId);

    /**
     * 将失败任务重新提交执行；实际操作受任务归属和当前状态约束。
     *
     * @param studyUserId 当前登录用户的业务 ID
     * @param taskId 待重试的任务 ID
     * @return 更新后的任务详情
     */
    AiTaskResponse retryTask(
            String studyUserId,
            Long taskId);

    /**
     * 取消当前用户尚在等待执行的任务，不支持取消已运行的任务。
     *
     * @param studyUserId 当前登录用户的业务 ID
     * @param taskId 待取消的任务 ID
     * @return 更新后的任务详情
     */
    AiTaskResponse cancelTask(
            String studyUserId,
            Long taskId);
}
