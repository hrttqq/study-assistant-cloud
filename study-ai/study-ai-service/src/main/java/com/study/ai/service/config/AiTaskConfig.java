package com.study.ai.service.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(AiProperties.class)
public class AiTaskConfig {

    @Bean("aiTaskExecutor")
    public ThreadPoolTaskExecutor aiTaskExecutor(
            AiProperties properties) {

        AiProperties.Task task = properties.getTask();

        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(
                task.getCorePoolSize());

        executor.setMaxPoolSize(
                task.getMaxPoolSize());

        executor.setQueueCapacity(
                task.getQueueCapacity());

        executor.setKeepAliveSeconds(60);

        executor.setThreadNamePrefix("study-ai-worker-");

        executor.setWaitForTasksToCompleteOnShutdown(true);

        executor.setAwaitTerminationSeconds(60);

        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.AbortPolicy());

        return executor;
    }

    @Bean("taskScheduler")
    public ThreadPoolTaskScheduler taskScheduler() {

        ThreadPoolTaskScheduler scheduler =
                new ThreadPoolTaskScheduler();

        scheduler.setPoolSize(2);

        scheduler.setThreadNamePrefix(
                "study-ai-scheduler-");

        scheduler.setWaitForTasksToCompleteOnShutdown(true);

        scheduler.setAwaitTerminationSeconds(10);

        return scheduler;
    }

    @Bean("aiHeartbeatScheduler")
    public ThreadPoolTaskScheduler aiHeartbeatScheduler() {

        ThreadPoolTaskScheduler scheduler =
                new ThreadPoolTaskScheduler();

        scheduler.setPoolSize(2);

        scheduler.setThreadNamePrefix(
                "study-ai-heartbeat-");

        scheduler.setRemoveOnCancelPolicy(true);

        return scheduler;
    }
}