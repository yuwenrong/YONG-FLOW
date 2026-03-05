package com.orchestrator.policy;

import lombok.Data;

/**
 * 重试策略
 */
@Data
public class RetryPolicy {
    /**
     * 最大重试次数
     */
    private int maxAttempts = 3;

    /**
     * 重试间隔（毫秒）
     */
    private long backoffPeriod = 1000;

    /**
     * 是否启用指数退避
     */
    private boolean exponentialBackoff = false;

    /**
     * 指数退避倍数
     */
    private double multiplier = 2.0;

    /**
     * 可重试的异常类型
     */
    private Class<? extends Throwable>[] retryableExceptions;

    /**
     * 不可重试的异常类型
     */
    private Class<? extends Throwable>[] notRetryableExceptions;
}
