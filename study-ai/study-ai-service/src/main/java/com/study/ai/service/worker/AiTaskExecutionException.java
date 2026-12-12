package com.study.ai.service.worker;

import lombok.Getter;

@Getter
public class AiTaskExecutionException
        extends RuntimeException {

    private final String errorCode;

    private final boolean retryable;

    public AiTaskExecutionException(
            String errorCode,
            String message,
            boolean retryable) {

        super(message);

        this.errorCode = errorCode;
        this.retryable = retryable;
    }

    public AiTaskExecutionException(
            String errorCode,
            String message,
            boolean retryable,
            Throwable cause) {

        super(message, cause);

        this.errorCode = errorCode;
        this.retryable = retryable;
    }
}