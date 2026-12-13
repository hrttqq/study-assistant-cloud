package com.study.ai.service;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * AI 微服务启动入口，启用模块组件、MyBatis Mapper 和 Feign 客户端扫描。
 */
@SpringBootApplication(scanBasePackages = "com.study")
@MapperScan("com.study.ai.service.mapper")
@EnableFeignClients(basePackages = "com.study.ai.api.feign")
public class StudyAiApplication {

    /**
     * 启动 AI 微服务。
     *
     * @param args 应用启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(StudyAiApplication.class, args);
    }
}
