package com.study.ai.api.feign;

import com.study.file.api.response.StudyFileResponse;
import com.study.file.api.vo.StudyFileDownloadVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "study-file",
        contextId = "aiStudyFileApiService",
        url = "${studyFile.host}"
)
public interface StudyFileApiService {

    @GetMapping("/api/studyFile/getFile")
    StudyFileResponse getFile(
            @RequestParam("studyUserId") String studyUserId,
            @RequestParam("fileId") Long fileId);

    @GetMapping("/api/studyFile/listByBusiness")
    List<StudyFileResponse> listByBusiness(
            @RequestParam("studyUserId") String studyUserId,
            @RequestParam("businessType") String businessType,
            @RequestParam("businessId") Long businessId);

    @GetMapping("/api/studyFile/getDownloadUrl")
    StudyFileDownloadVO getDownloadUrl(
            @RequestParam("studyUserId") String studyUserId,
            @RequestParam("fileId") Long fileId);
}