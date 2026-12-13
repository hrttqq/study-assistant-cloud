package com.study.ai.service.scheduler;

import com.study.ai.service.config.AiProperties;
import com.study.ai.service.mapper.AiTaskMapper;
import com.study.ai.service.worker.AiTaskDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 待执行任务扫描定时器，将符合执行条件的任务交给分发器，不在扫描线程中执行任务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiTaskScheduler {

    /**
     * AI 任务持久化接口。
     */
    private final AiTaskMapper taskMapper;

    /**
     * 异步任务分发器。
     */
    private final AiTaskDispatcher dispatcher;

    /**
     * AI 模块运行配置。
     */
    private final AiProperties properties;

    /**
     * 存在可用处理器时批量扫描待执行任务，并逐个提交给分发器。
     */
    @Scheduled(fixedDelayString = "${study.ai.task.scan-interval-ms:5000}")
    public void scanPendingTasks() {
        if (!dispatcher.hasHandlers()) {
            return;
        }

        try {
            List<Long> taskIds = taskMapper.selectPendingTaskIds(properties.getTask().getScanBatchSize());

            for (Long taskId : taskIds) {
                dispatcher.dispatch(taskId);
            }

        } catch (Exception e) {
            log.error("扫描AI待执行任务失败", e);
        }
    }
}
