package com.study.file.api.feign;

import com.study.exam.api.response.UserExamResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 文件模块调用考试模块的 Feign 接口。
 *
 * 调用方：study-file
 * 提供方：study-exam
 */
@FeignClient(
        name = "study-exam-service",
        url = "${studyExam.host}"
)
public interface StudyExamApiService {

    /**
     * 查询用户考试项目
     *
     * 对应：
     * StudyExamApiController#getUserExam
     */
    @PostMapping("/api/studyExam/user/getUserExam")
    UserExamResponse getUserExam(
            @RequestParam("userExamId") Long userExamId);
}
