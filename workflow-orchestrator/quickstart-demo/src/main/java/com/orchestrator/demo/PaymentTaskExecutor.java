package com.orchestrator.demo;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SingleTask;
import com.orchestrator.core.TaskExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 支付任务执行器
 * 演示降级机制
 */
@Slf4j
@Component("paymentTaskExecutor")
public class PaymentTaskExecutor implements TaskExecutor {

    private final Random random = new Random();

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        log.info("执行支付任务: {}", task.getName());

        String orderId = context.get("orderId", String.class);
        Double amount = context.get("amount", Double.class);

        // 模拟：30%概率失败（测试降级机制）
        if (random.nextInt(100) < 30) {
            log.warn("支付服务暂时不可用，触发降级");
            throw new RuntimeException("支付服务暂时不可用");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getId());
        result.put("orderId", orderId);
        result.put("amount", amount);
        result.put("status", "SUCCESS");
        result.put("message", "支付成功");
        result.put("transactionId", "TXN-" + System.currentTimeMillis());

        log.info("订单 {} 支付成功，金额: {}", orderId, amount);
        return result;
    }
}
