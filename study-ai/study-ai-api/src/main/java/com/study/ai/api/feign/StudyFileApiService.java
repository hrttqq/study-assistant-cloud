package com.study.ai.api.feign;

import com.study.file.api.response.StudyFileResponse;
import com.study.file.api.vo.StudyFileDownloadVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * AI 模块调用文件服务的 Feign 接口，用于查询学习资料及获取下载地址。
 */
@FeignClient(
        name = "study-file",
        contextId = "aiStudyFileApiService",
        url = "${studyFile.host}"
)
public interface StudyFileApiService {

    /**
     * 查询指定用户的文件元数据。
     *
     * @param studyUserId 文件所属用户的业务 ID
     * @param fileId 文件 ID
     * @return 文件详情
     */
    @GetMapping("/api/studyFile/getFile")
    StudyFileResponse getFile(
            @RequestParam("studyUserId") String studyUserId,
            @RequestParam("fileId") Long fileId);

    /**
     * 查询指定用户在某一业务记录下关联的资料文件。
     *
     * @param studyUserId 文件所属用户的业务 ID
     * @param businessType 业务类型，例如 USER_EXAM
     * @param businessId 对应类型的业务记录 ID
     * @return 关联的文件列表
     */
    @GetMapping("/api/studyFile/listByBusiness")
    List<StudyFileResponse> listByBusiness(
            @RequestParam("studyUserId") String studyUserId,
            @RequestParam("businessType") String businessType,
            @RequestParam("businessId") Long businessId);

    /**
     * 获取指定用户文件的下载信息。
     *
     * @param studyUserId 文件所属用户的业务 ID
     * @param fileId 文件 ID
     * @return 文件下载地址及相关信息
     */
    @GetMapping("/api/studyFile/getDownloadUrl")
    StudyFileDownloadVO getDownloadUrl(
            @RequestParam("studyUserId") String studyUserId,
            @RequestParam("fileId") Long fileId);
}
