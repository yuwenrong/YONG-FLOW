package com.orchestrator.engine;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SingleTask;
import com.orchestrator.policy.RetryPolicy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.backoff.FixedBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 重试引擎
 */
@Slf4j
@Component
public class RetryEngine {

    /**
     * 执行带重试的任务
     */
    public <T> T executeWithRetry(SingleTask task, ExecutionContext context, RetryCallback<T, Exception> callback) throws Exception {
        RetryPolicy policy = task.getRetryPolicy();
        if (policy == null) {
            // 默认重试策略
            policy = new RetryPolicy();
        }

        RetryTemplate retryTemplate = createRetryTemplate(policy);

        return retryTemplate.execute(context1 -> {
            log.info("Executing task: {} (attempt: {})", task.getName(), context1.getRetryCount() + 1);
            return callback.doWithRetry(context1);
        }, context1 -> {
            // 重试耗尽后的恢复策略
            log.error("Task {} failed after {} retries", task.getName(), policy.getMaxAttempts());
            throw new RuntimeException("Task failed after all retries");
        });
    }

    /**
     * 创建重试模板
     */
    private RetryTemplate createRetryTemplate(RetryPolicy policy) {
        RetryTemplate retryTemplate = new RetryTemplate();

        // 配置重试策略
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy();
        retryPolicy.setMaxAttempts(policy.getMaxAttempts());

        // 配置回退策略
        if (policy.isExponentialBackoff()) {
            ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
            backOffPolicy.setInitialInterval(policy.getBackoffPeriod());
            backOffPolicy.setMultiplier(policy.getMultiplier());
            retryTemplate.setBackOffPolicy(backOffPolicy);
        } else {
            FixedBackOffPolicy backOffPolicy = new FixedBackOffPolicy();
            backOffPolicy.setBackOffPeriod(policy.getBackoffPeriod());
            retryTemplate.setBackOffPolicy(backOffPolicy);
        }

        retryTemplate.setRetryPolicy(retryPolicy);

        return retryTemplate;
    }
}
