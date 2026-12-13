package com.study.ai.service.worker;

import lombok.Getter;

/**
 * 任务处理业务异常，携带错误编码与是否允许自动重试的标记。
 */
@Getter
public class AiTaskExecutionException
        extends RuntimeException {

    /**
     * 任务执行失败的业务错误编码。
     */
    private final String errorCode;

    /**
     * 是否允许自动重试；仍受任务最大重试次数限制。
     */
    private final boolean retryable;

    /**
     * 构造任务业务异常，指定错误编码、描述及自动重试策略。
     *
     * @param errorCode 业务错误编码
     * @param message 异常描述
     * @param retryable 是否允许自动重试
     */
    public AiTaskExecutionException(String errorCode, String message, boolean retryable) {
        super(message);
        this.errorCode = errorCode;
        this.retryable = retryable;
    }

    /**
     * 构造任务业务异常，指定错误编码、描述及自动重试策略。
     *
     * @param errorCode 业务错误编码
     * @param message 异常描述
     * @param retryable 是否允许自动重试
     * @param cause 原始异常原因
     */
    public AiTaskExecutionException(String errorCode, String message, boolean retryable, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.retryable = retryable;
    }
}
