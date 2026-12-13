package com.study.ai.service.controller;

import com.study.common.core.constant.ServiceNamesConstant;
import com.study.common.core.model.ResultMode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 服务基础接口，提供模块健康状态查询。
 */
@RestController
@RequestMapping("/ai")
public class StudyAiController {

    /**
     * 返回 AI 模块名称和基础运行状态，不执行外部依赖连通性检查。
     *
     * @return 模块名称和基础运行状态
     */
    @GetMapping("/health")
    public ResultMode<Map<String, String>> health() {
        ResultMode<Map<String, String>> resultMode = new ResultMode<>();
        Map<String, String> result = new HashMap<>();
        result.put("service", ServiceNamesConstant.AI);
        result.put("status", "UP");
        resultMode.setData(result);
        return resultMode;
    }
}
