package com.orchestrator.engine;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SingleTask;
import com.orchestrator.policy.FallbackPolicy;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.core.IntervalFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 降级引擎
 */
@Slf4j
@Component
public class FallbackEngine {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final ConcurrentHashMap<String, CircuitBreaker> circuitBreakerCache = new ConcurrentHashMap<>();

    public FallbackEngine() {
        this.circuitBreakerRegistry = CircuitBreakerRegistry.ofDefaults();
    }

    /**
     * 执行带降级的任务
     */
    public <T> T executeWithFallback(SingleTask task, ExecutionContext context, java.util.function.Supplier<T> supplier) {
        FallbackPolicy policy = task.getFallbackPolicy();
        if (policy == null || !policy.isEnabled()) {
            return supplier.get();
        }

        try {
            if (policy.isUseCircuitBreaker()) {
                CircuitBreaker circuitBreaker = getCircuitBreaker(task.getId(), policy);
                return CircuitBreaker.decorateSupplier(circuitBreaker, supplier).get();
            } else {
                return supplier.get();
            }
        } catch (Exception e) {
            log.warn("Task {} failed, executing fallback", task.getName());
            return executeFallback(task, context, policy, e);
        }
    }

    /**
     * 执行降级逻辑
     */
    @SuppressWarnings("unchecked")
    private <T> T executeFallback(SingleTask task, ExecutionContext context, FallbackPolicy policy, Exception exception) {
        // 1. 优先使用静态降级值
        if (policy.getStaticFallbackValue() != null) {
            log.info("Using static fallback value for task: {}", task.getName());
            return (T) policy.getStaticFallbackValue();
        }

        // 2. 使用降级执行器
        if (policy.getFallbackExecutorBeanName() != null) {
            try {
                Object fallbackExecutor = context.getBean(policy.getFallbackExecutorBeanName(), Object.class);
                // 这里可以通过反射调用降级方法
                log.info("Executing fallback method for task: {}", task.getName());
                // 简化处理，返回null，实际应用中需要实现方法调用
                return null;
            } catch (Exception e) {
                log.error("Fallback execution failed for task: {}", task.getName(), e);
            }
        }

        // 3. 默认处理
        log.error("No fallback available for task: {}, throwing exception", task.getName());
        throw new RuntimeException("Task failed and no fallback available", exception);
    }

    /**
     * 获取或创建熔断器
     */
    private CircuitBreaker getCircuitBreaker(String taskId, FallbackPolicy policy) {
        return circuitBreakerCache.computeIfAbsent(taskId, id -> {
            CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(policy.getFailureRateThreshold())
                .waitDurationInOpenState(Duration.ofMillis(policy.getWaitDurationInOpenState()))
                .permittedNumberOfCallsInHalfOpenState(policy.getPermittedNumberOfCallsInHalfOpenState())
                .slidingWindowSize(10)
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .build();

            CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(id, config);

            // 添加事件监听器
            circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                    log.info("Circuit breaker {} state changed from {} to {}",
                        event.getCircuitBreakerName(),
                        event.getStateTransition().getFromState(),
                        event.getStateTransition().getToState())
                );

            return circuitBreaker;
        });
    }
}
