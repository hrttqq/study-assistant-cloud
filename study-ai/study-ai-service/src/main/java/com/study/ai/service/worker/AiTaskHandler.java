package com.study.ai.service.worker;

import com.study.ai.api.enums.AiTaskTypeEnum;

/**
 * AI 任务处理器契约，每个实现声明支持的任务类型并执行对应业务。
 */
public interface AiTaskHandler {

    /**
     * 声明处理器支持的任务类型，供分发器建立唯一映射。
     *
     * @return 处理器支持的任务类型
     */
    AiTaskTypeEnum supportType();

    /**
     * 执行任务并返回可 JSON 序列化的结果；处理过程通过上下文上报进度及检查执行权。
     *
     * @param context 携带执行权信息的任务上下文
     * @return 可序列化的任务结果
     * @throws Exception 任务执行过程中发生异常时抛出，由分发器统一处理
     */
    Object execute(AiTaskContext context) throws Exception;
}
