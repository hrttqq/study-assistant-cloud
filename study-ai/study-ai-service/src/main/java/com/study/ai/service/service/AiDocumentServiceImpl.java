package com.study.ai.service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.ai.api.constant.AiConstants;
import com.study.ai.api.dto.DocumentAnalyzeRequest;
import com.study.ai.api.entity.AiTaskEntity;
import com.study.ai.api.enums.AiTaskTypeEnum;
import com.study.ai.api.enums.DocumentTypeEnum;
import com.study.ai.api.feign.StudyExamApiService;
import com.study.ai.api.feign.StudyFileApiService;
import com.study.ai.api.response.AiTaskResponse;
import com.study.ai.api.service.AiDocumentService;
import com.study.ai.api.service.AiTaskService;
import com.study.exam.api.response.UserExamResponse;
import com.study.file.api.response.StudyFileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

/**
 * 文档分析业务实现，校验用户、备考目标和资料文件后幂等创建异步任务。
 */
@Service
@RequiredArgsConstructor
public class AiDocumentServiceImpl implements AiDocumentService {

    /**
     * 文件服务远程调用接口，用于查询资料及业务关联。
     */
    private final StudyFileApiService studyFileApiService;

    /**
     * 考试服务远程调用接口，用于查询和校验用户备考目标。
     */
    private final StudyExamApiService studyExamApiService;

    /**
     * 异步任务业务服务。
     */
    private final AiTaskService aiTaskService;

    /**
     * JSON 序列化组件，用于保存请求参数或任务结果。
     */
    private final ObjectMapper objectMapper;

    /**
     * 校验请求、备考目标归属、文件关联和格式后创建文档分析任务，不在此处解析正文。
     *
     * @param studyUserId 当前用户的业务 ID
     * @param request     文档分析请求参数
     * @return 新建或幂等命中的任务详情
     */
    @Override
    public AiTaskResponse analyzeDocument(String studyUserId, DocumentAnalyzeRequest request) {
        requireUser(studyUserId);
        if (request == null || request.getUserExamId() == null || request.getFileId() == null
                || request.getUserExamId() <= 0 || request.getFileId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "文档分析参数不完整或不合法");
        }

        // 1. 校验考试项目归属
        validateExamOwnership(studyUserId, request.getUserExamId());

        // 2. 校验文件是否属于当前考试项目
        StudyFileResponse file = requireRelatedFile(studyUserId, request.getUserExamId(), request.getFileId());

        // 3. 校验文件格式
        validateDocumentType(file);

        // 4. 创建任务
        AiTaskEntity entity = new AiTaskEntity();

        entity.setStudyUserId(studyUserId);
        entity.setUserExamId(request.getUserExamId());
        entity.setFileId(request.getFileId());

        entity.setTaskType(AiTaskTypeEnum.DOCUMENT_ANALYSIS.name());

        entity.setTaskName(buildTaskName(file.getOriginalName()));

        entity.setIdempotencyKey(buildIdempotencyKey(request));

        entity.setRequestParams(serializeRequest(request));

        return aiTaskService.createTask(entity);
    }

    /**
     * 校验备考目标存在且归当前用户所有。
     *
     * @param studyUserId 当前用户的业务 ID
     * @param userExamId  用户备考目标记录 ID
     */
    private void validateExamOwnership(String studyUserId, Long userExamId) {

        UserExamResponse exam = studyExamApiService.getUserExam(userExamId);

        if (exam == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "考试项目不存在");
        }

        if (!studyUserId.equals(exam.getStudyUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "无权访问该考试项目");
        }
    }

    /**
     * 从指定备考目标关联的资料中，查找属于当前用户且状态正常的目标文件。
     *
     * @param studyUserId 当前用户的业务 ID
     * @param userExamId  用户备考目标记录 ID
     * @param fileId      文件服务中的文件 ID
     * @return 属于当前用户且已关联备考目标的有效文件
     */
    private StudyFileResponse requireRelatedFile(String studyUserId, Long userExamId, Long fileId) {

        List<StudyFileResponse> files = studyFileApiService.listByBusiness(studyUserId,
                        AiConstants.BUSINESS_TYPE_USER_EXAM, userExamId);

        if (files == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "文件服务返回异常");
        }

        return files.stream().filter(Objects::nonNull)
                .filter(file -> Objects.equals(file.getId(), fileId))
                .filter(file -> studyUserId.equals(file.getStudyUserId()))
                .filter(file -> Objects.equals(file.getStatus(), 1))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "文件不存在或未关联当前考试项目"));
    }

    /**
     * 校验资料扩展名是否为受支持的文档格式，不支持时返回 HTTP 415。
     *
     * @param file 待校验的资料文件
     */
    private void validateDocumentType(
            StudyFileResponse file) {

        try {
            DocumentTypeEnum.fromExtension(file.getExtension());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, e.getMessage());
        }
    }

    /**
     * 按备考目标和文件生成幂等键；强制重新分析时追加合法 requestId，以区分新的分析请求。
     *
     * @param request 文档分析请求参数
     * @return 任务幂等键
     */
    private String buildIdempotencyKey(
            DocumentAnalyzeRequest request) {

        String baseKey = "DOC_ANALYSIS:" + request.getUserExamId()
                        + ":" + request.getFileId();

        if (!Boolean.TRUE.equals(request.getForceReanalyze())) {
            return baseKey;
        }

        String requestId = request.getRequestId();

        if (requestId == null || !requestId.matches("[a-zA-Z0-9_-]{1,64}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "重新解析必须提供合法的requestId");
        }

        return baseKey + ":" + requestId;
    }

    /**
     * 构建文档分析任务名称，按 Unicode 码点截断至最多 128 个字符。
     *
     * @param fileName 原始文件名
     * @return 长度受限的任务名称
     */
    private String buildTaskName(String fileName) {

        String name = "文档分析：" + fileName;

        int count = name.codePointCount(0, name.length());

        if (count <= 128) {
            return name;
        }

        return name.substring(0, name.offsetByCodePoints(0, 128));
    }

    /**
     * 将请求参数保存为 JSON 快照，序列化失败时中止任务创建。
     *
     * @param request 文档分析请求参数
     * @return 请求参数 JSON 字符串
     */
    private String serializeRequest(
            DocumentAnalyzeRequest request) {

        try {
            return objectMapper.writeValueAsString(request);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException("任务参数序列化失败", e);
        }
    }

    /**
     * 要求提供已登录用户的业务 ID，否则返回 HTTP 401。
     *
     * @param studyUserId 当前用户的业务 ID
     */
    private void requireUser(String studyUserId) {
        if (studyUserId == null || studyUserId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户未登录");
        }
    }
}
