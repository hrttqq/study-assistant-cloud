package com.study.ai.api.feign;

import com.study.exam.api.response.UserExamResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * AI 模块调用考试服务的 Feign 接口，用于读取用户备考目标信息。
 */
@FeignClient(
        name = "study-exam-service",
        contextId = "aiStudyExamApiService",
        url = "${studyExam.host}"
)
public interface StudyExamApiService {

    /**
     * 根据用户备考目标记录 ID 查询目标详情；调用方需校验目标所属用户。
     *
     * @param userExamId 用户备考目标记录 ID，非标准考试项目 ID
     * @return 用户备考目标详情
     */
    @PostMapping("/api/studyExam/user/getUserExam")
    UserExamResponse getUserExam(
            @RequestParam("userExamId") Long userExamId);
}
