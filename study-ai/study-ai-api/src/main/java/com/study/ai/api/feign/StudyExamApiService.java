package com.study.ai.api.feign;

import com.study.exam.api.response.UserExamResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "study-exam-service",
        contextId = "aiStudyExamApiService",
        url = "${studyExam.host}"
)
public interface StudyExamApiService {

    @PostMapping("/api/studyExam/user/getUserExam")
    UserExamResponse getUserExam(
            @RequestParam("userExamId") Long userExamId);
}