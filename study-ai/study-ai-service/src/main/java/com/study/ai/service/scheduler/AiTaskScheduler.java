package com.study.ai.service.scheduler;

import com.study.ai.service.config.AiProperties;
import com.study.ai.service.mapper.AiTaskMapper;
import com.study.ai.service.worker.AiTaskDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiTaskScheduler {

    private final AiTaskMapper taskMapper;

    private final AiTaskDispatcher dispatcher;

    private final AiProperties properties;

    @Scheduled(
            fixedDelayString =
                    "${study.ai.task.scan-interval-ms:5000}"
    )
    public void scanPendingTasks() {

        if (!dispatcher.hasHandlers()) {
            return;
        }

        try {

            List<Long> taskIds =
                    taskMapper.selectPendingTaskIds(
                            properties.getTask()
                                    .getScanBatchSize());

            for (Long taskId : taskIds) {

                dispatcher.dispatch(taskId);
            }

        } catch (Exception e) {

            log.error("扫描AI待执行任务失败", e);
        }
    }
}