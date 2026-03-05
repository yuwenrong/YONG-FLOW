package com.orchestrator.policy;

import lombok.Data;

/**
 * 降级策略
 */
@Data
public class FallbackPolicy {
    /**
     * 降级执行器Bean名称
     */
    private String fallbackExecutorBeanName;

    /**
     * 降级方法名称
     */
    private String fallbackMethodName;

    /**
     * 静态降级值
     */
    private Object staticFallbackValue;

    /**
     * 是否启用降级
     */
    private boolean enabled = true;

    /**
     * 是否使用熔断器
     */
    private boolean useCircuitBreaker = true;

    /**
     * 熔断器失败率阈值（百分比）
     */
    private float failureRateThreshold = 50f;

    /**
     * 熔断器等待时长（毫秒）
     */
    private long waitDurationInOpenState = 60000;

    /**
     * 熔断器半开状态允许调用次数
     */
    private int permittedNumberOfCallsInHalfOpenState = 3;
}
