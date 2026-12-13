package com.study.ai.service.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * AI 异步任务基础配置，启用定时调度并分别配置执行、扫描和心跳线程池。
 */
@Configuration
@EnableScheduling
@EnableConfigurationProperties(AiProperties.class)
public class AiTaskConfig {

    /**
     * 创建任务执行线程池；队列饱和时拒绝提交，由分发器留待下次扫描，关闭时最多等待 60 秒。
     *
     * @param properties AI 模块配置
     * @return 任务执行线程池
     */
    @Bean("aiTaskExecutor")
    public ThreadPoolTaskExecutor aiTaskExecutor(
            AiProperties properties) {

        AiProperties.Task task = properties.getTask();

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(task.getCorePoolSize());

        executor.setMaxPoolSize(task.getMaxPoolSize());

        executor.setQueueCapacity(task.getQueueCapacity());

        executor.setKeepAliveSeconds(60);

        executor.setThreadNamePrefix("study-ai-worker-");

        executor.setWaitForTasksToCompleteOnShutdown(true);

        executor.setAwaitTerminationSeconds(60);

        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());

        return executor;
    }

    /**
     * 创建扫描与恢复任务共用的定时调度器，使用两个线程，关闭时最多等待 10 秒。
     *
     * @return 扫描与恢复任务调度器
     */
    @Bean("taskScheduler")
    public ThreadPoolTaskScheduler taskScheduler() {

        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

        scheduler.setPoolSize(2);

        scheduler.setThreadNamePrefix("study-ai-scheduler-");

        scheduler.setWaitForTasksToCompleteOnShutdown(true);

        scheduler.setAwaitTerminationSeconds(10);

        return scheduler;
    }

    /**
     * 创建独立心跳调度器，取消心跳任务后及时移除，避免与任务扫描相互阻塞。
     *
     * @return 心跳专用调度器
     */
    @Bean("aiHeartbeatScheduler")
    public ThreadPoolTaskScheduler aiHeartbeatScheduler() {

        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

        scheduler.setPoolSize(2);

        scheduler.setThreadNamePrefix("study-ai-heartbeat-");

        scheduler.setRemoveOnCancelPolicy(true);

        return scheduler;
    }
}
