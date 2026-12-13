package com.study.ai.service.worker;

import com.study.ai.api.entity.AiTaskEntity;
import com.study.ai.api.enums.AiTaskStageEnum;
import com.study.ai.service.mapper.AiTaskMapper;
import lombok.Getter;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 单次任务执行上下文，以节点标识与执行版本校验执行权，并提供进度和心跳更新。
 */
@Getter
public class AiTaskContext {

    /**
     * 本轮已领取任务的快照，包含节点标识和执行版本。
     */
    private final AiTaskEntity task;

    /**
     * AI 任务持久化接口。
     */
    private final AiTaskMapper taskMapper;

    /**
     * 本轮执行权是否已失效的线程安全标记，由心跳和进度更新共同使用。
     */
    private final AtomicBoolean ownershipLost =
            new AtomicBoolean(false);

    /**
     * 保存本轮任务快照与持久化接口，后续更新使用快照中的节点标识和执行版本。
     *
     * @param task 本轮领取后的任务快照
     * @param taskMapper 任务持久化接口
     */
    public AiTaskContext(AiTaskEntity task, AiTaskMapper taskMapper) {
        this.task = task;
        this.taskMapper = taskMapper;
    }

    /**
     * 获取本轮执行的任务 ID。
     *
     * @return 任务 ID
     */
    public Long getTaskId() {
        return task.getId();
    }

    /**
     * 获取任务所属用户的业务 ID。
     *
     * @return 用户业务 ID
     */
    public String getStudyUserId() {
        return task.getStudyUserId();
    }

    /**
     * 获取任务关联的用户备考目标记录 ID。
     *
     * @return 用户备考目标记录 ID
     */
    public Long getUserExamId() {
        return task.getUserExamId();
    }

    /**
     * 获取任务关联的文件 ID。
     *
     * @return 文件 ID，未关联文件时可为空
     */
    public Long getFileId() {
        return task.getFileId();
    }

    /**
     * 获取本轮执行任务的工作节点标识。
     *
     * @return 工作节点标识
     */
    public String getWorkerId() {
        return task.getWorkerId();
    }

    /**
     * 获取本轮任务快照中的执行版本。
     *
     * @return 本轮执行版本号
     */
    public Long getExecutionVersion() {
        return task.getExecutionVersion();
    }

    /**
     * 标记本轮执行权失效，使后续进度或结果提交停止。
     */
    public void markOwnershipLost() {
        ownershipLost.set(true);
    }

    /**
     * 检查本地执行权失效标记；不主动查询数据库。
     */
    public void checkOwnership() {

        if (ownershipLost.get()) {
            throw new IllegalStateException("任务执行权已失效");
        }
    }

    /**
     * 上报 0～99 的运行中进度；条件更新失败时标记执行权失效并中止当前流程。
     *
     * @param stage 当前处理阶段
     * @param progress 运行中进度，取值 0～99
     */
    public void updateProgress(AiTaskStageEnum stage, int progress) {
        checkOwnership();
        if (progress < 0 || progress >= 100) {

            throw new IllegalArgumentException("运行中的任务进度必须在0到99之间");
        }

        int updated = taskMapper.updateProgress(getTaskId(), getWorkerId(), getExecutionVersion(),
                stage.name(), progress);

        if (updated == 0) {
            markOwnershipLost();
            throw new IllegalStateException("任务进度更新失败或执行权已失效");
        }
    }

    /**
     * 执行权未标记失效时更新数据库心跳；条件更新失败则标记失效。
     */
    public void heartbeat() {

        if (ownershipLost.get()) {
            return;
        }

        int updated = taskMapper.updateHeartbeat(getTaskId(), getWorkerId(), getExecutionVersion());

        if (updated == 0) {
            markOwnershipLost();
        }
    }
}
