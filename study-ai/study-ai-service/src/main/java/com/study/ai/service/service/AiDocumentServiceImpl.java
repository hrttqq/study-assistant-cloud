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

@Service
@RequiredArgsConstructor
public class AiDocumentServiceImpl
        implements AiDocumentService {

    private final StudyFileApiService studyFileApiService;

    private final StudyExamApiService studyExamApiService;

    private final AiTaskService aiTaskService;

    private final ObjectMapper objectMapper;

    @Override
    public AiTaskResponse analyzeDocument(
            String studyUserId,
            DocumentAnalyzeRequest request) {

        requireUser(studyUserId);

        if (request == null
                || request.getUserExamId() == null
                || request.getFileId() == null
                || request.getUserExamId() <= 0
                || request.getFileId() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "文档分析参数不完整或不合法");
        }

        // 1. 校验考试项目归属
        validateExamOwnership(
                studyUserId,
                request.getUserExamId());

        // 2. 校验文件是否属于当前考试项目
        StudyFileResponse file = requireRelatedFile(
                studyUserId,
                request.getUserExamId(),
                request.getFileId());

        // 3. 校验文件格式
        validateDocumentType(file);

        // 4. 创建任务
        AiTaskEntity entity = new AiTaskEntity();

        entity.setStudyUserId(studyUserId);
        entity.setUserExamId(request.getUserExamId());
        entity.setFileId(request.getFileId());

        entity.setTaskType(
                AiTaskTypeEnum.DOCUMENT_ANALYSIS.name());

        entity.setTaskName(
                buildTaskName(file.getOriginalName()));

        entity.setIdempotencyKey(
                buildIdempotencyKey(request));

        entity.setRequestParams(
                serializeRequest(request));

        return aiTaskService.createTask(entity);
    }

    private void validateExamOwnership(
            String studyUserId,
            Long userExamId) {

        UserExamResponse exam =
                studyExamApiService.getUserExam(userExamId);

        if (exam == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "考试项目不存在");
        }

        if (!studyUserId.equals(exam.getStudyUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "无权访问该考试项目");
        }
    }

    private StudyFileResponse requireRelatedFile(
            String studyUserId,
            Long userExamId,
            Long fileId) {

        List<StudyFileResponse> files =
                studyFileApiService.listByBusiness(
                        studyUserId,
                        AiConstants.BUSINESS_TYPE_USER_EXAM,
                        userExamId);

        if (files == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "文件服务返回异常");
        }

        return files.stream()
                .filter(Objects::nonNull)
                .filter(file ->
                        Objects.equals(file.getId(), fileId))
                .filter(file ->
                        studyUserId.equals(file.getStudyUserId()))
                .filter(file ->
                        Objects.equals(file.getStatus(), 1))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "文件不存在或未关联当前考试项目"));
    }

    private void validateDocumentType(
            StudyFileResponse file) {

        try {
            DocumentTypeEnum.fromExtension(
                    file.getExtension());
        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    e.getMessage());
        }
    }

    private String buildIdempotencyKey(
            DocumentAnalyzeRequest request) {

        String baseKey =
                "DOC_ANALYSIS:"
                        + request.getUserExamId()
                        + ":"
                        + request.getFileId();

        if (!Boolean.TRUE.equals(
                request.getForceReanalyze())) {

            return baseKey;
        }

        String requestId = request.getRequestId();

        if (requestId == null
                || !requestId.matches(
                "[a-zA-Z0-9_-]{1,64}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "重新解析必须提供合法的requestId");
        }

        return baseKey + ":" + requestId;
    }

    private String buildTaskName(String fileName) {

        String name = "文档分析：" + fileName;

        int count = name.codePointCount(0, name.length());

        if (count <= 128) {
            return name;
        }

        return name.substring(
                0, name.offsetByCodePoints(0, 128));
    }

    private String serializeRequest(
            DocumentAnalyzeRequest request) {

        try {

            return objectMapper.writeValueAsString(request);

        } catch (JsonProcessingException e) {

            throw new IllegalStateException(
                    "任务参数序列化失败", e);
        }
    }

    private void requireUser(String studyUserId) {

        if (studyUserId == null
                || studyUserId.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "用户未登录");
        }
    }
}