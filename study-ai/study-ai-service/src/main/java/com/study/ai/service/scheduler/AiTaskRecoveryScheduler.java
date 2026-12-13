package com.study.ai.service.scheduler;

import com.study.ai.service.config.AiProperties;
import com.study.ai.service.mapper.AiTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 任务恢复定时器，按心跳超时阈值回收失联任务，并按重试次数决定重新排队或最终失败。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiTaskRecoveryScheduler {

    /**
     * AI 任务持久化接口。
     */
    private final AiTaskMapper taskMapper;

    /**
     * AI 模块运行配置。
     */
    private final AiProperties properties;

    /**
     * 定时回收心跳超时的运行中任务；捕获扫描异常，避免中断后续调度。
     */
    @Scheduled(fixedDelayString = "${study.ai.task.recovery-interval-ms:30000}")
    public void recoverExpiredTasks() {

        try {

            int count = taskMapper.recoverExpiredTasks(properties.getTask().getHeartbeatTimeoutSeconds(),
                    properties.getTask().getRetryDelaySeconds());

            if (count > 0) {
                log.warn("已处理{}个心跳超时的AI任务", count);
            }

        } catch (Exception e) {
            log.error("恢复AI超时任务失败", e);
        }
    }
}
