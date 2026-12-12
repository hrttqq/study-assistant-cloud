package com.study.ai.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "study.ai")
public class AiProperties {

    private Task task = new Task();

    private Document document = new Document();

    @Data
    public static class Task {

        private int corePoolSize = 2;

        private int maxPoolSize = 4;

        private int queueCapacity = 20;

        private long scanIntervalMs = 5000;

        private long heartbeatIntervalMs = 30000;

        private long heartbeatTimeoutSeconds = 180;

        private long recoveryIntervalMs = 30000;

        private int maxRetries = 3;

        private int scanBatchSize = 10;

        private long retryDelaySeconds = 30;

        private boolean mockEnabled = false;
    }

    @Data
    public static class Document {

        private long maxFileSize = 52428800L;

        private int maxPages = 1000;

        private int chunkSize = 2000;

        private int chunkOverlap = 200;
    }
}