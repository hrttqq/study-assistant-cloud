package com.study.ai.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.study.ai.api.constant.AiConstants;
import com.study.ai.api.entity.AiTaskEntity;
import com.study.ai.api.enums.AiTaskStageEnum;
import com.study.ai.api.enums.AiTaskStatusEnum;
import com.study.ai.api.response.AiTaskResponse;
import com.study.ai.api.service.AiTaskService;
import com.study.ai.service.config.AiProperties;
import com.study.ai.service.mapper.AiTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * AI 任务业务实现，处理幂等创建、用户归属校验及手动重试和取消。
 */
@Service
@RequiredArgsConstructor
public class AiTaskServiceImpl implements AiTaskService {

    /**
     * AI 任务持久化接口。
     */
    private final AiTaskMapper aiTaskMapper;

    /**
     * AI 模块运行配置。
     */
    private final AiProperties aiProperties;

    /**
     * 按用户和幂等键创建任务；命中已有任务或并发插入冲突时校验请求一致性并返回原任务。
     *
     * @param entity 任务实体
     * @return 新建或已存在的任务详情
     */
    @Override
    public AiTaskResponse createTask(AiTaskEntity entity) {

        AiTaskEntity existing = findByIdempotencyKey(entity.getStudyUserId(), entity.getIdempotencyKey());

        if (existing != null) {
            validateSameRequest(existing, entity);
            return toResponse(existing);
        }

        LocalDateTime now = LocalDateTime.now();

        entity.setStatus(AiTaskStatusEnum.PENDING.name());
        entity.setCurrentStage(AiTaskStageEnum.CREATED.name());
        entity.setProgress(AiConstants.INITIAL_PROGRESS);
        entity.setPriority(0);
        entity.setRetryCount(0);

        if (entity.getMaxRetries() == null) {
            entity.setMaxRetries(aiProperties.getTask().getMaxRetries());
        }

        entity.setExecutionVersion(0L);
        entity.setDeleted(AiConstants.NOT_DELETED);
        entity.setCreateTime(now);
        entity.setUpdateTime(now);

        try {
            aiTaskMapper.insert(entity);

            return toResponse(entity);

        } catch (DuplicateKeyException e) {
            // 处理并发提交导致的唯一索引冲突
            AiTaskEntity duplicate = findByIdempotencyKey(entity.getStudyUserId(), entity.getIdempotencyKey());

            if (duplicate == null) {
                throw e;
            }

            validateSameRequest(duplicate, entity);

            return toResponse(duplicate);
        }
    }

    /**
     * 按任务 ID 和用户归属查询任务，未找到时不暴露任务是否属于其他用户。
     *
     * @param studyUserId 当前用户的业务 ID
     * @param taskId AI 任务 ID
     * @return 任务详情
     */
    @Override
    public AiTaskResponse getTask(String studyUserId, Long taskId) {

        AiTaskEntity entity = aiTaskMapper.selectOne(
                new LambdaQueryWrapper<AiTaskEntity>()
                        .eq(AiTaskEntity::getId, taskId)
                        .eq(AiTaskEntity::getStudyUserId, studyUserId));

        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "任务不存在或无权访问");
        }

        return toResponse(entity);
    }

    /**
     * 按用户业务 ID 和幂等键查询已有任务。
     *
     * @param studyUserId 当前用户的业务 ID
     * @param idempotencyKey 当前用户范围内的任务幂等键
     * @return 已有任务，未找到时返回 null
     */
    private AiTaskEntity findByIdempotencyKey(String studyUserId, String idempotencyKey) {

        return aiTaskMapper.selectOne(
                new LambdaQueryWrapper<AiTaskEntity>()
                        .eq(AiTaskEntity::getStudyUserId, studyUserId)
                        .eq(AiTaskEntity::getIdempotencyKey, idempotencyKey));
    }

    /**
     * 检查同一幂等键是否对应相同任务类型、备考目标和文件，不一致时返回冲突错误。
     *
     * @param existing 同一幂等键下的已有任务
     * @param requested 本次请求的任务
     */
    private void validateSameRequest(AiTaskEntity existing, AiTaskEntity requested) {

        boolean same =
                Objects.equals(existing.getTaskType(), requested.getTaskType())
                        && Objects.equals(existing.getUserExamId(), requested.getUserExamId())
                        && Objects.equals(existing.getFileId(), requested.getFileId());

        if (!same) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "幂等键已被其他任务使用");
        }
    }

    /**
     * 转换任务响应，将长整型 ID 转为字符串，避免前端数值精度丢失。
     *
     * @param entity 任务实体
     * @return 转换后的任务详情
     */
    private AiTaskResponse toResponse(AiTaskEntity entity) {

        AiTaskResponse response = new AiTaskResponse();

        response.setTaskId(String.valueOf(entity.getId()));

        response.setUserExamId(String.valueOf(entity.getUserExamId()));

        if (entity.getFileId() != null) {
            response.setFileId(String.valueOf(entity.getFileId()));
        }

        response.setTaskType(entity.getTaskType());
        response.setTaskName(entity.getTaskName());
        response.setStatus(entity.getStatus());
        response.setCurrentStage(entity.getCurrentStage());
        response.setProgress(entity.getProgress());
        response.setRetryCount(entity.getRetryCount());
        response.setMaxRetries(entity.getMaxRetries());
        response.setErrorCode(entity.getErrorCode());
        response.setErrorMessage(entity.getErrorMessage());
        response.setCreateTime(entity.getCreateTime());
        response.setStartedAt(entity.getStartedAt());
        response.setFinishedAt(entity.getFinishedAt());

        return response;
    }

    /**
     * 仅允许对当前用户的 FAILED 任务手动重试，条件更新失败时提示状态冲突。
     *
     * @param studyUserId 当前用户的业务 ID
     * @param taskId AI 任务 ID
     * @return 更新后的任务详情
     */
    @Override
    public AiTaskResponse retryTask(String studyUserId, Long taskId) {

        AiTaskResponse task = getTask(studyUserId, taskId);

        if (!AiTaskStatusEnum.FAILED.name().equals(task.getStatus())) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "只有失败的任务才能重新执行");
        }

        int updated = aiTaskMapper.retryTask(taskId, studyUserId);

        if (updated == 0) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "任务状态已发生变化，请刷新后重试");
        }

        return getTask(studyUserId, taskId);
    }

    /**
     * 仅允许取消当前用户的 PENDING 任务，条件更新失败时提示状态冲突。
     *
     * @param studyUserId 当前用户的业务 ID
     * @param taskId AI 任务 ID
     * @return 更新后的任务详情
     */
    @Override
    public AiTaskResponse cancelTask(String studyUserId, Long taskId) {

        AiTaskResponse task = getTask(studyUserId, taskId);

        if (!AiTaskStatusEnum.PENDING.name().equals(task.getStatus())) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "只有等待执行的任务才能取消");
        }

        int updated = aiTaskMapper.cancelTask(taskId, studyUserId);

        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "任务状态已发生变化，请刷新后重试");
        }

        return getTask(studyUserId, taskId);
    }
}
