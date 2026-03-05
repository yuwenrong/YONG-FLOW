package com.orchestrator.demo;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SingleTask;
import com.orchestrator.core.TaskExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单任务执行器
 */
@Slf4j
@Component("orderTaskExecutor")
public class OrderTaskExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        log.info("执行订单任务: {}", task.getName());

        String orderId = context.get("orderId", String.class);

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getId());
        result.put("orderId", orderId);
        result.put("status", "SUCCESS");

        switch (task.getName()) {
            case "验证订单":
                result.put("message", "订单验证通过");
                log.info("订单 {} 验证通过", orderId);
                break;

            case "保存订单":
                result.put("message", "订单保存成功");
                log.info("订单 {} 保存成功", orderId);
                break;

            default:
                result.put("message", "任务执行完成");
        }

        return result;
    }
}
