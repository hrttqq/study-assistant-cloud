package com.study.ai.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 模块配置属性，绑定 study.ai 前缀，包含任务执行和文档处理参数。
 */
@Data
@ConfigurationProperties(prefix = "study.ai")
public class AiProperties {

    /**
     * 任务执行和调度配置。
     */
    private Task task = new Task();

    /**
     * 文档解析与分块配置，供后续实际处理逻辑使用。
     */
    private Document document = new Document();

    /**
     * 任务执行、定时扫描及故障恢复配置。
     */
    @Data
    public static class Task {

        /**
         * 任务执行线程池核心线程数，默认 2。
         */
        private int corePoolSize = 2;

        /**
         * 任务执行线程池最大线程数，默认 4。
         */
        private int maxPoolSize = 4;

        /**
         * 任务执行线程池等待队列容量，默认 20。
         */
        private int queueCapacity = 20;

        /**
         * 待执行任务扫描的固定延迟，单位：毫秒，默认 5000。
         */
        private long scanIntervalMs = 5000;

        /**
         * 执行中任务的心跳上报间隔，单位：毫秒，默认 30000。
         */
        private long heartbeatIntervalMs = 30000;

        /**
         * 任务心跳超时阈值，单位：秒，默认 180。
         */
        private long heartbeatTimeoutSeconds = 180;

        /**
         * 超时任务恢复扫描的固定延迟，单位：毫秒，默认 30000。
         */
        private long recoveryIntervalMs = 30000;

        /**
         * 任务默认最大自动重试次数，默认 3。
         */
        private int maxRetries = 3;

        /**
         * 每次扫描最多读取的待执行任务数量，默认 10。
         */
        private int scanBatchSize = 10;

        /**
         * 自动重试重新排队后的等待时间，单位：秒，默认 30。
         */
        private long retryDelaySeconds = 30;

        /**
         * 是否启用文档分析模拟处理器，默认 false；启用后不代表已接入真实解析或模型调用。
         */
        private boolean mockEnabled = false;
    }

    /**
     * 文档处理预留配置，具体校验和切分逻辑尚待解析器、分块器接入。
     */
    @Data
    public static class Document {

        /**
         * 文档文件大小上限配置，单位：字节，默认 50 MiB，待实际文档处理接入使用。
         */
        private long maxFileSize = 52428800L;

        /**
         * 文档最大页数配置，默认 1000，待实际解析器接入校验。
         */
        private int maxPages = 1000;

        /**
         * 文档目标分块大小配置，默认 2000，具体切分单位待分块器实现时明确。
         */
        private int chunkSize = 2000;

        /**
         * 相邻文本块的重叠长度配置，默认 200，单位应与 chunkSize 保持一致。
         */
        private int chunkOverlap = 200;

        /**
         * 临时文件目录
         */
        private String tempDir = System.getProperty("java.io.tmpdir")
                + "/study-ai";

        /**
         * 允许下载的文件域名。
         * 必须配置实际七牛云下载域名。
         */
        private List<String> allowedDownloadHosts = new ArrayList<>();
    }
}
