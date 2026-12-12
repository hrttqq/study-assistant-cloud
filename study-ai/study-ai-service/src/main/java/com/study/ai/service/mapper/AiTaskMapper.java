package com.study.ai.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.study.ai.api.entity.AiTaskEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiTaskMapper
        extends BaseMapper<AiTaskEntity> {

    List<Long> selectPendingTaskIds(
            @Param("limit") int limit);

    int claimTask(
            @Param("taskId") Long taskId,
            @Param("workerId") String workerId);

    int updateHeartbeat(
            @Param("taskId") Long taskId,
            @Param("workerId") String workerId,
            @Param("executionVersion") Long executionVersion);

    int updateProgress(
            @Param("taskId") Long taskId,
            @Param("workerId") String workerId,
            @Param("executionVersion") Long executionVersion,
            @Param("stage") String stage,
            @Param("progress") int progress);

    int completeTask(
            @Param("taskId") Long taskId,
            @Param("workerId") String workerId,
            @Param("executionVersion") Long executionVersion,
            @Param("resultData") String resultData);

    int failTask(
            @Param("taskId") Long taskId,
            @Param("workerId") String workerId,
            @Param("executionVersion") Long executionVersion,
            @Param("errorCode") String errorCode,
            @Param("errorMessage") String errorMessage,
            @Param("retryable") boolean retryable,
            @Param("retryDelaySeconds") long retryDelaySeconds);

    int recoverExpiredTasks(
            @Param("timeoutSeconds") long timeoutSeconds,
            @Param("retryDelaySeconds") long retryDelaySeconds);

    int cancelTask(
            @Param("taskId") Long taskId,
            @Param("studyUserId") String studyUserId);

    int retryTask(
            @Param("taskId") Long taskId,
            @Param("studyUserId") String studyUserId);
}