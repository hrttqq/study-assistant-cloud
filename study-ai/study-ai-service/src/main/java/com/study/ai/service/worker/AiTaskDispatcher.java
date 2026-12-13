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

/**
 * AI 任务分发器，按任务类型选择处理器，在线程池执行时领取任务并维护独立心跳。
 */
@Slf4j
@Component
public class AiTaskDispatcher {

    /**
     * AI 任务持久化接口。
     */
    private final AiTaskMapper taskMapper;

    /**
     * AI 模块运行配置。
     */
    private final AiProperties properties;

    /**
     * JSON 序列化组件，用于保存请求参数或任务结果。
     */
    private final ObjectMapper objectMapper;

    /**
     * 任务业务执行线程池，对应 aiTaskExecutor。
     */
    private final ThreadPoolTaskExecutor executor;

    /**
     * 任务心跳专用调度器，避免被业务执行或任务扫描占用。
     */
    private final ThreadPoolTaskScheduler heartbeatScheduler;

    /**
     * 按任务类型索引的处理器集合，同一类型不允许注册多个处理器。
     */
    private final Map<String, AiTaskHandler> handlerMap =
            new HashMap<>();

    /**
     * 当前节点已提交且尚未结束的任务 ID 集合，避免重复占用本地执行队列。
     */
    private final Set<Long> submittedTasks =
            ConcurrentHashMap.newKeySet();

    /**
     * 当前分发器实例的唯一工作节点标识。
     */
    private final String workerId =
            "study-ai-" + UUID.randomUUID();

    /**
     * 注册按任务类型索引的处理器，并校验同一类型只存在一个实现。
     *
     * @param taskMapper 任务持久化接口
     * @param properties AI 模块配置
     * @param objectMapper JSON 序列化组件
     * @param executor 任务执行线程池
     * @param heartbeatScheduler 心跳专用调度器
     * @param handlers 已注册的任务处理器
     */
    public AiTaskDispatcher(AiTaskMapper taskMapper, AiProperties properties, ObjectMapper objectMapper,
            @Qualifier("aiTaskExecutor") ThreadPoolTaskExecutor executor, @Qualifier("aiHeartbeatScheduler") ThreadPoolTaskScheduler heartbeatScheduler,
            List<AiTaskHandler> handlers) {

        this.taskMapper = taskMapper;
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.executor = executor;
        this.heartbeatScheduler = heartbeatScheduler;

        for (AiTaskHandler handler : handlers) {

            String type = handler.supportType().name();

            AiTaskHandler existing = handlerMap.putIfAbsent(type, handler);

            if (existing != null) {
                throw new IllegalStateException("存在重复的AI任务处理器：" + type);
            }
        }

        log.info("AI任务分发器初始化完成，workerId={}, handlers={}", workerId, handlerMap.keySet());
    }

    /**
     * 判断当前节点是否至少注册了一个可用任务处理器。
     *
     * @return 是否存在已注册处理器
     */
    public boolean hasHandlers() {
        return !handlerMap.isEmpty();
    }

    /**
     * 去重后提交本地线程池；队列饱和时清理本地标记，不领取数据库任务，留待下次调度。
     *
     * @param taskId AI 任务 ID
     */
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
            log.debug("AI线程池已满，任务等待下次调度，taskId={}", taskId);
        }
    }

    /**
     * 选择处理器后原子领取任务，启动心跳并执行；按执行版本回写结果，最终停止心跳。
     *
     * @param taskId AI 任务 ID
     */
    private void executeTask(Long taskId) {
        AiTaskEntity candidate = taskMapper.selectById(taskId);

        if (candidate == null) {
            return;
        }

        AiTaskHandler handler = handlerMap.get(candidate.getTaskType());

        if (handler == null) {
            log.warn("未找到任务处理器，taskId={}, taskType={}",
                    taskId, candidate.getTaskType());

            return;
        }
        // 在线程真正开始执行时领取任务
        int claimed = taskMapper.claimTask(taskId, workerId);
        if (claimed == 0) {
            return;
        }

        AiTaskEntity task = taskMapper.selectById(taskId);

        if (task == null || !workerId.equals(task.getWorkerId()) || !"RUNNING".equals(task.getStatus())) {
            return;
        }

        AiTaskContext context = new AiTaskContext(task, taskMapper);

        ScheduledFuture<?> heartbeatFuture = null;

        try {

            heartbeatFuture = startHeartbeat(context);

            log.info("开始执行AI任务，taskId={}, type={}, version={}",
                    taskId, task.getTaskType(), task.getExecutionVersion());

            Object result = handler.execute(context);

            context.checkOwnership();

            String resultData = objectMapper.writeValueAsString(result);

            int updated = taskMapper.completeTask(taskId, workerId,
                    task.getExecutionVersion(), resultData);

            if (updated == 0) {
                log.warn("任务完成时执行权已失效，taskId={}", taskId);

                return;
            }

            log.info("AI任务执行成功，taskId={}", taskId);

        } catch (AiTaskExecutionException e) {
            handleFailure(context, e.getErrorCode(), e.getMessage(), e.isRetryable());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            handleFailure(context, "TASK_INTERRUPTED", "任务执行被中断", true);

        } catch (Exception e) {
            log.error("AI任务执行异常，taskId={}", taskId, e);

            handleFailure(context, "TASK_EXECUTION_ERROR",
                    "任务执行发生内部异常", false);

        } finally {
            if (heartbeatFuture != null) {
                heartbeatFuture.cancel(false);
            }
        }
    }

    /**
     * 在独立调度器中周期更新任务心跳，记录异常但不中断后续心跳调度。
     *
     * @param context 携带执行权信息的任务上下文
     * @return 可用于停止本轮心跳的调度句柄
     */
    private ScheduledFuture<?> startHeartbeat(AiTaskContext context) {
        return heartbeatScheduler.scheduleAtFixedRate(
                () -> {
                    try {
                        context.heartbeat();
                    } catch (Exception e) {
                        log.warn("任务心跳更新异常，taskId={}", context.getTaskId(), e);
                    }
                },
                Duration.ofMillis(properties.getTask().getHeartbeatIntervalMs()));
    }

    /**
     * 截断错误信息并条件更新失败状态，是否重新排队由可重试标记和剩余次数共同决定。
     *
     * @param context 携带执行权信息的任务上下文
     * @param errorCode 业务错误编码
     * @param errorMessage 错误描述
     * @param retryable 是否允许自动重试
     */
    private void handleFailure(AiTaskContext context, String errorCode,
            String errorMessage, boolean retryable) {
        String message = truncate(errorMessage, 1000);
        int updated = taskMapper.failTask(context.getTaskId(), context.getWorkerId(), context.getExecutionVersion(),
                errorCode, message, retryable, properties.getTask().getRetryDelaySeconds());
        if (updated == 0) {

            log.warn("任务失败状态未更新，执行权可能已失效，taskId={}", context.getTaskId());
        }
    }

    /**
     * 按 Unicode 码点截断文本，避免切断代理对；空值保持不变。
     *
     * @param value 待截断的文本
     * @param maxLength 最多保留的 Unicode 码点数
     * @return 截断后的文本或原始空值
     */
    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        int count = value.codePointCount(0, value.length());

        if (count <= maxLength) {
            return value;
        }

        return value.substring(0, value.offsetByCodePoints(0, maxLength));
    }
}
