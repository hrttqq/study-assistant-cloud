package com.study.ai.service.worker;

import com.study.ai.api.enums.AiTaskTypeEnum;

/**
 * 学习计划生成处理器占位实现，当前未注册为组件，执行时抛出不可重试的未实现异常。
 */
public class PlanGenerationHandler implements AiTaskHandler {

    /**
     * 声明处理器支持学习计划生成任务。
     *
     * @return 处理器支持的任务类型
     */
    @Override
    public AiTaskTypeEnum supportType() {
        return AiTaskTypeEnum.PLAN_GENERATION;
    }

    /**
     * 当前尚未实现计划生成，抛出不可自动重试的业务异常。
     *
     * @param context 携带执行权信息的任务上下文
     * @return 可序列化的任务结果
     * @throws AiTaskExecutionException 当前实现始终抛出未实现异常
     */
    @Override
    public Object execute(AiTaskContext context) {

        throw new AiTaskExecutionException("NOT_IMPLEMENTED", "学习计划生成暂未实现", false);
    }
}
