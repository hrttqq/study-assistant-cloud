package com.study.ai.service.worker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.ai.api.entity.AiTaskEntity;
import com.study.ai.service.config.AiProperties;
import com.study.ai.service.mapper.AiTaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Component
public class AiTaskDispatcher {

    private final AiTaskMapper taskMapper;

    private final AiProperties properties;

    private final ObjectMapper objectMapper;

    private final ThreadPoolTaskExecutor executor;

    private final ThreadPoolTaskScheduler heartbeatScheduler;

    private final Map<String, AiTaskHandler> handlerMap =
            new HashMap<>();

    private final Set<Long> submittedTasks =
            ConcurrentHashMap.newKeySet();

    private final String workerId =
            "study-ai-" + UUID.randomUUID();

    public AiTaskDispatcher(
            AiTaskMapper taskMapper,
            AiProperties properties,
            ObjectMapper objectMapper,

            @Qualifier("aiTaskExecutor")
            ThreadPoolTaskExecutor executor,

            @Qualifier("aiHeartbeatScheduler")
            ThreadPoolTaskScheduler heartbeatScheduler,

            List<AiTaskHandler> handlers) {

        this.taskMapper = taskMapper;
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.executor = executor;
        this.heartbeatScheduler = heartbeatScheduler;

        for (AiTaskHandler handler : handlers) {

            String type = handler.supportType().name();

            AiTaskHandler existing =
                    handlerMap.putIfAbsent(type, handler);

            if (existing != null) {

                throw new IllegalStateException(
                        "存在重复的AI任务处理器：" + type);
            }
        }

        log.info(
                "AI任务分发器初始化完成，workerId={}, handlers={}",
                workerId,
                handlerMap.keySet());
    }

    public boolean hasHandlers() {

        return !handlerMap.isEmpty();
    }

    public void dispatch(Long taskId) {

        if (!submittedTasks.add(taskId)) {
            return;
        }

        try {

            executor.execute(() -> {

                try {

                    executeTask(taskId);

                } finally {

                    submittedTasks.remove(taskId);
                }
            });

        } catch (RejectedExecutionException e) {

            submittedTasks.remove(taskId);

            log.debug(
                    "AI线程池已满，任务等待下次调度，taskId={}",
                    taskId);
        }
    }

    private void executeTask(Long taskId) {

        AiTaskEntity candidate =
                taskMapper.selectById(taskId);

        if (candidate == null) {
            return;
        }

        AiTaskHandler handler =
                handlerMap.get(candidate.getTaskType());

        if (handler == null) {

            log.warn(
                    "未找到任务处理器，taskId={}, taskType={}",
                    taskId,
                    candidate.getTaskType());

            return;
        }

        // 在线程真正开始执行时领取任务
        int claimed = taskMapper.claimTask(
                taskId,
                workerId);

        if (claimed == 0) {
            return;
        }

        AiTaskEntity task =
                taskMapper.selectById(taskId);

        if (task == null
                || !workerId.equals(task.getWorkerId())
                || !"RUNNING".equals(task.getStatus())) {

            return;
        }

        AiTaskContext context =
                new AiTaskContext(task, taskMapper);

        ScheduledFuture<?> heartbeatFuture = null;

        try {

            heartbeatFuture = startHeartbeat(context);

            log.info(
                    "开始执行AI任务，taskId={}, type={}, version={}",
                    taskId,
                    task.getTaskType(),
                    task.getExecutionVersion());

            Object result = handler.execute(context);

            context.checkOwnership();

            String resultData =
                    objectMapper.writeValueAsString(result);

            int updated = taskMapper.completeTask(
                    taskId,
                    workerId,
                    task.getExecutionVersion(),
                    resultData);

            if (updated == 0) {

                log.warn(
                        "任务完成时执行权已失效，taskId={}",
                        taskId);

                return;
            }

            log.info(
                    "AI任务执行成功，taskId={}",
                    taskId);

        } catch (AiTaskExecutionException e) {

            handleFailure(
                    context,
                    e.getErrorCode(),
                    e.getMessage(),
                    e.isRetryable());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            handleFailure(
                    context,
                    "TASK_INTERRUPTED",
                    "任务执行被中断",
                    true);

        } catch (Exception e) {

            log.error(
                    "AI任务执行异常，taskId={}",
                    taskId,
                    e);

            handleFailure(
                    context,
                    "TASK_EXECUTION_ERROR",
                    "任务执行发生内部异常",
                    false);

        } finally {

            if (heartbeatFuture != null) {

                heartbeatFuture.cancel(false);
            }
        }
    }

    private ScheduledFuture<?> startHeartbeat(
            AiTaskContext context) {

        return heartbeatScheduler.scheduleAtFixedRate(
                () -> {

                    try {

                        context.heartbeat();

                    } catch (Exception e) {

                        log.warn(
                                "任务心跳更新异常，taskId={}",
                                context.getTaskId(),
                                e);
                    }
                },
                Duration.ofMillis(
                        properties.getTask()
                                .getHeartbeatIntervalMs()));
    }

    private void handleFailure(
            AiTaskContext context,
            String errorCode,
            String errorMessage,
            boolean retryable) {

        String message = truncate(errorMessage, 1000);

        int updated = taskMapper.failTask(
                context.getTaskId(),
                context.getWorkerId(),
                context.getExecutionVersion(),
                errorCode,
                message,
                retryable,
                properties.getTask()
                        .getRetryDelaySeconds());

        if (updated == 0) {

            log.warn(
                    "任务失败状态未更新，执行权可能已失效，taskId={}",
                    context.getTaskId());
        }
    }

    private String truncate(
            String value,
            int maxLength) {

        if (value == null) {
            return null;
        }

        int count =
                value.codePointCount(0, value.length());

        if (count <= maxLength) {
            return value;
        }

        return value.substring(
                0,
                value.offsetByCodePoints(0, maxLength));
    }
}