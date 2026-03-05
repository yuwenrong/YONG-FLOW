package com.orchestrator.demo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付降级执行器
 * 当支付服务不可用时使用
 */
@Slf4j
@Component("paymentFallbackExecutor")
public class PaymentFallbackExecutor {

    public Object fallback(String taskId, Exception exception) {
        log.warn("支付降级方案已触发，任务ID: {}", taskId);

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", taskId);
        result.put("status", "FALLBACK");
        result.put("message", "支付服务暂时不可用，已记录待处理");
        result.put("fallbackType", "PENDING_PAYMENT");

        log.info("使用降级方案：订单标记为待支付状态");
        return result;
    }
}
