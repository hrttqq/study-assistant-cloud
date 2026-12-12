package com.study.ai.service.scheduler;

import com.study.ai.service.config.AiProperties;
import com.study.ai.service.mapper.AiTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiTaskRecoveryScheduler {

    private final AiTaskMapper taskMapper;

    private final AiProperties properties;

    @Scheduled(
            fixedDelayString =
                    "${study.ai.task.recovery-interval-ms:30000}"
    )
    public void recoverExpiredTasks() {

        try {

            int count = taskMapper.recoverExpiredTasks(
                    properties.getTask()
                            .getHeartbeatTimeoutSeconds(),

                    properties.getTask()
                            .getRetryDelaySeconds());

            if (count > 0) {

                log.warn(
                        "已处理{}个心跳超时的AI任务",
                        count);
            }

        } catch (Exception e) {

            log.error("恢复AI超时任务失败", e);
        }
    }
}