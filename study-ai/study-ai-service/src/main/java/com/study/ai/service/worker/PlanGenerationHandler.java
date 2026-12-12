package com.study.ai.service.worker;

import com.study.ai.api.enums.AiTaskTypeEnum;

public class PlanGenerationHandler
        implements AiTaskHandler {

    @Override
    public AiTaskTypeEnum supportType() {

        return AiTaskTypeEnum.PLAN_GENERATION;
    }

    @Override
    public Object execute(AiTaskContext context) {

        throw new AiTaskExecutionException(
                "NOT_IMPLEMENTED",
                "学习计划生成暂未实现",
                false);
    }
}