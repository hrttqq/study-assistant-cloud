package com.study.ai.service.worker;

import com.study.ai.api.enums.AiTaskTypeEnum;

public interface AiTaskHandler {

    AiTaskTypeEnum supportType();

    Object execute(AiTaskContext context)
            throws Exception;
}