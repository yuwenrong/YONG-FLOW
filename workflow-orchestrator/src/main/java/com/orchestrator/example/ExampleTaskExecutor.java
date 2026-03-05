package com.orchestrator.example;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SingleTask;
import com.orchestrator.core.TaskExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 示例任务执行器
 */
@Slf4j
@Component("exampleTaskExecutor")
public class ExampleTaskExecutor implements TaskExecutor {

    private final Random random = new Random();

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        log.info("Executing task: {}", task.getName());

        // 模拟任务执行
        try {
            // 模拟偶尔失败（用于测试重试和降级）
            if (random.nextInt(100) < 20) {
                log.warn("Task {} failed randomly (for testing)", task.getName());
                throw new RuntimeException("Random failure for testing retry/fallback");
            }

            // 模拟处理时间
            Thread.sleep(500 + random.nextInt(1000));

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("taskId", task.getId());
            result.put("taskName", task.getName());
            result.put("status", "SUCCESS");
            result.put("timestamp", System.currentTimeMillis());

            // 从上下文获取并传递数据
            if (context.getContextData() != null) {
                result.put("context", context.getContextData());
            }

            log.info("Task {} completed successfully", task.getName());
            return result;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Task {} interrupted", task.getName(), e);
            throw new RuntimeException("Task interrupted", e);
        } catch (Exception e) {
            log.error("Task {} failed", task.getName(), e);
            throw e;
        }
    }
}
