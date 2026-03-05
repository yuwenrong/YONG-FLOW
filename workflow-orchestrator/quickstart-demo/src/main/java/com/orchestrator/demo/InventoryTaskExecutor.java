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
 * 库存任务执行器
 * 演示重试机制
 */
@Slf4j
@Component("inventoryTaskExecutor")
public class InventoryTaskExecutor implements TaskExecutor {

    private final Random random = new Random();
    private int attemptCount = 0;

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        attemptCount++;
        log.info("执行库存任务 (第{}次尝试): {}", attemptCount, task.getName());

        String productId = context.get("productId", String.class);

        // 模拟：前两次失败，第三次成功（测试重试机制）
        if (attemptCount < 3) {
            log.warn("库存服务暂时不可用，等待重试...");
            throw new RuntimeException("库存服务暂时不可用");
        }

        // 重置计数器
        attemptCount = 0;

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getId());
        result.put("productId", productId);
        result.put("status", "SUCCESS");
        result.put("message", "库存扣减成功");
        result.put("quantity", 1);

        log.info("产品 {} 库存扣减成功", productId);
        return result;
    }
}
