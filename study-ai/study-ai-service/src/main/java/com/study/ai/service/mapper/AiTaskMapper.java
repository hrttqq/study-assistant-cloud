package com.study.ai.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.study.ai.api.entity.AiTaskEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI 任务持久化接口，通过条件更新实现多节点任务领取、执行权校验和状态流转。
 */
public interface AiTaskMapper extends BaseMapper<AiTaskEntity> {

    /**
     * 按优先级降序、创建时间和 ID 升序查询已到执行时间的待执行任务；当前 SQL 仅扫描文档分析类型。
     *
     * @param limit 单次查询数量上限
     * @return 按调度顺序排列的任务 ID 列表
     */
    List<Long> selectPendingTaskIds(@Param("limit") int limit);

    /**
     * 原子领取已到执行时间的待执行任务，设置节点标识并递增执行版本；返回 0 表示未领取成功。
     *
     * @param taskId AI 任务 ID
     * @param workerId 工作节点标识
     * @return 受影响行数，1 表示领取成功，0 表示未领取
     */
    int claimTask(@Param("taskId") Long taskId, @Param("workerId") String workerId);

    /**
     * 按任务 ID、节点标识和执行版本更新运行中任务的心跳。
     *
     * @param taskId AI 任务 ID
     * @param workerId 工作节点标识
     * @param executionVersion 当前执行轮次的版本号
     * @return 受影响行数，0 表示未匹配到当前执行权
     */
    int updateHeartbeat(@Param("taskId") Long taskId, @Param("workerId") String workerId, @Param("executionVersion") Long executionVersion);

    /**
     * 条件更新运行中任务的阶段、进度和心跳，不允许进度回退。
     *
     * @param taskId AI 任务 ID
     * @param workerId 工作节点标识
     * @param executionVersion 当前执行轮次的版本号
     * @param stage 当前处理阶段
     * @param progress 运行中进度，取值 0～99
     * @return 受影响行数，0 表示执行权失效或进度条件不满足
     */
    int updateProgress(@Param("taskId") Long taskId, @Param("workerId") String workerId, @Param("executionVersion") Long executionVersion, @Param("stage") String stage, @Param("progress") int progress);

    /**
     * 在执行权仍有效时标记任务成功，将进度设为 100 并保存 JSON 结果。
     *
     * @param taskId AI 任务 ID
     * @param workerId 工作节点标识
     * @param executionVersion 当前执行轮次的版本号
     * @param resultData JSON 格式的任务结果
     * @return 受影响行数，1 表示成功提交结果，0 表示未更新
     */
    int completeTask(@Param("taskId") Long taskId, @Param("workerId") String workerId, @Param("executionVersion") Long executionVersion, @Param("resultData") String resultData);

    /**
     * 在执行权仍有效时记录失败；允许自动重试且未达到上限则延迟重新排队，否则标记最终失败。
     *
     * @param taskId AI 任务 ID
     * @param workerId 工作节点标识
     * @param executionVersion 当前执行轮次的版本号
     * @param errorCode 业务错误编码
     * @param errorMessage 错误描述
     * @param retryable 是否允许自动重试
     * @param retryDelaySeconds 自动重试等待秒数
     * @return 受影响行数，0 表示未匹配到当前执行权
     */
    int failTask(@Param("taskId") Long taskId, @Param("workerId") String workerId, @Param("executionVersion") Long executionVersion, @Param("errorCode") String errorCode, @Param("errorMessage") String errorMessage, @Param("retryable") boolean retryable, @Param("retryDelaySeconds") long retryDelaySeconds);

    /**
     * 回收心跳缺失或已超时的运行中任务，递增执行版本使旧执行失效，并按重试上限决定重新排队或失败。
     *
     * @param timeoutSeconds 心跳超时阈值，单位：秒
     * @param retryDelaySeconds 自动重试等待秒数
     * @return 已处理的超时任务数量
     */
    int recoverExpiredTasks(@Param("timeoutSeconds") long timeoutSeconds, @Param("retryDelaySeconds") long retryDelaySeconds);

    /**
     * 按用户归属取消等待执行的任务，非 PENDING 状态不更新。
     *
     * @param taskId AI 任务 ID
     * @param studyUserId 当前用户的业务 ID
     * @return 受影响行数，1 表示更新成功，0 表示状态或归属不满足条件
     */
    int cancelTask(@Param("taskId") Long taskId, @Param("studyUserId") String studyUserId);

    /**
     * 按用户归属将最终失败任务重新排队，重置重试次数和运行信息并递增执行版本。
     *
     * @param taskId AI 任务 ID
     * @param studyUserId 当前用户的业务 ID
     * @return 受影响行数，1 表示更新成功，0 表示状态或归属不满足条件
     */
    int retryTask(@Param("taskId") Long taskId, @Param("studyUserId") String studyUserId);

    /**
     * 在事务内锁定并校验任务执行权。
     */
    Long lockExecutionOwner(@Param("taskId") Long taskId, @Param("workerId") String workerId, @Param("executionVersion") Long executionVersion);
}
