package com.study.ai.service.worker;

import com.study.ai.api.entity.AiTaskEntity;
import com.study.ai.api.enums.AiTaskStageEnum;
import com.study.ai.service.mapper.AiTaskMapper;
import lombok.Getter;

import java.util.concurrent.atomic.AtomicBoolean;

@Getter
public class AiTaskContext {

    private final AiTaskEntity task;

    private final AiTaskMapper taskMapper;

    private final AtomicBoolean ownershipLost =
            new AtomicBoolean(false);

    public AiTaskContext(
            AiTaskEntity task,
            AiTaskMapper taskMapper) {

        this.task = task;
        this.taskMapper = taskMapper;
    }

    public Long getTaskId() {
        return task.getId();
    }

    public String getStudyUserId() {
        return task.getStudyUserId();
    }

    public Long getUserExamId() {
        return task.getUserExamId();
    }

    public Long getFileId() {
        return task.getFileId();
    }

    public String getWorkerId() {
        return task.getWorkerId();
    }

    public Long getExecutionVersion() {
        return task.getExecutionVersion();
    }

    public void markOwnershipLost() {
        ownershipLost.set(true);
    }

    public void checkOwnership() {

        if (ownershipLost.get()) {

            throw new IllegalStateException(
                    "任务执行权已失效");
        }
    }

    public void updateProgress(
            AiTaskStageEnum stage,
            int progress) {

        checkOwnership();

        if (progress < 0 || progress >= 100) {

            throw new IllegalArgumentException(
                    "运行中的任务进度必须在0到99之间");
        }

        int updated = taskMapper.updateProgress(
                getTaskId(),
                getWorkerId(),
                getExecutionVersion(),
                stage.name(),
                progress);

        if (updated == 0) {

            markOwnershipLost();

            throw new IllegalStateException(
                    "任务进度更新失败或执行权已失效");
        }
    }

    public void heartbeat() {

        if (ownershipLost.get()) {
            return;
        }

        int updated = taskMapper.updateHeartbeat(
                getTaskId(),
                getWorkerId(),
                getExecutionVersion());

        if (updated == 0) {
            markOwnershipLost();
        }
    }
}