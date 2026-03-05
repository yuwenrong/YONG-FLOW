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
 * Demo任务执行器
 * 用于演示基本的工作流执行
 */
@Slf4j
@Component("demoTaskExecutor")
public class DemoTaskExecutor implements TaskExecutor {

    private final Random random = new Random();

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        log.info("执行任务: {} - {}", task.getName(), task.getId());

        // 模拟处理时间
        try {
            Thread.sleep(300 + random.nextInt(500));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getId());
        result.put("taskName", task.getName());
        result.put("status", "SUCCESS");
        result.put("timestamp", System.currentTimeMillis());

        log.info("任务 {} 执行完成", task.getName());
        return result;
    }
}
