package com.study.ai.service;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.study")
@MapperScan("com.study.ai.service.mapper")
@EnableFeignClients(basePackages = "com.study.ai.api.feign")
public class StudyAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudyAiApplication.class, args);
    }
}
