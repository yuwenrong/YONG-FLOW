package com.orchestrator.demo;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SequentialWorkflow;
import com.orchestrator.core.SingleTask;
import com.orchestrator.core.WorkflowDefinition;
import com.orchestrator.engine.WorkflowExecutionEngine;
import com.orchestrator.policy.FallbackPolicy;
import com.orchestrator.policy.RetryPolicy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单处理快速接入Demo
 *
 * 场景：模拟电商订单处理流程
 * 1. 验证订单
 * 2. 扣减库存（带重试）
 * 3. 处理支付（带降级）
 * 4. 发送通知（并行）
 * 5. 保存订单
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProcessingDemo implements CommandLineRunner {

    private final WorkflowExecutionEngine executionEngine;

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("工作流编排工具 - 快速接入Demo");
        log.info("========================================");

        try {
            // 场景1: 简单的顺序执行
            demoSimpleSequential();

            // 场景2: 带重试机制的执行
            demoWithRetry();

            // 场景3: 带降级机制的执行
            demoWithFallback();

            // 场景4: 完整的订单处理流程
            demoCompleteOrderProcess();

            log.info("========================================");
            log.info("所有Demo执行完成！");
            log.info("========================================");

        } catch (Exception e) {
            log.error("Demo执行失败", e);
        }
    }

    /**
     * Demo 1: 简单的顺序执行
     */
    private void demoSimpleSequential() {
        log.info("\n--- Demo 1: 简单的顺序执行 ---");

        SequentialWorkflow workflow = new SequentialWorkflow();
        workflow.setId("demo1");
        workflow.setName("简单顺序流程");

        // 添加任务
        SingleTask task1 = createTask("task1", "任务1", "demoTaskExecutor");
        SingleTask task2 = createTask("task2", "任务2", "demoTaskExecutor");
        SingleTask task3 = createTask("task3", "任务3", "demoTaskExecutor");

        workflow.getChildren().add(task1);
        workflow.getChildren().add(task2);
        workflow.getChildren().add(task3);

        // 创建执行上下文
        ExecutionContext context = new ExecutionContext();
        context.put("demo", "simple-sequential");

        // 执行工作流
        var result = executionEngine.execute(workflow, context);

        log.info("执行结果: 成功={}, 耗时={}ms", result.isSuccess(), result.getExecutionTime());
    }

    /**
     * Demo 2: 带重试机制的执行
     */
    private void demoWithRetry() {
        log.info("\n--- Demo 2: 带重试机制的执行 ---");

        SequentialWorkflow workflow = new SequentialWorkflow();
        workflow.setId("demo2");
        workflow.setName("带重试的流程");

        // 添加任务（带重试策略）
        SingleTask task = createTask("retry_task", "重试任务", "demoTaskExecutor");

        // 配置重试策略
        RetryPolicy retryPolicy = new RetryPolicy();
        retryPolicy.setMaxAttempts(3);           // 最多重试3次
        retryPolicy.setBackoffPeriod(1000);      // 重试间隔1秒
        retryPolicy.setExponentialBackoff(true); // 启用指数退避
        retryPolicy.setMultiplier(2.0);          // 退避倍数
        task.setRetryPolicy(retryPolicy);

        workflow.getChildren().add(task);

        // 执行工作流
        ExecutionContext context = new ExecutionContext();
        context.put("demo", "retry");
        context.put("shouldFail", true); // 模拟失败，触发重试

        var result = executionEngine.execute(workflow, context);

        log.info("执行结果: 成功={}, 耗时={}ms", result.isSuccess(), result.getExecutionTime());
    }

    /**
     * Demo 3: 带降级机制的执行
     */
    private void demoWithFallback() {
        log.info("\n--- Demo 3: 带降级机制的执行 ---");

        SequentialWorkflow workflow = new SequentialWorkflow();
        workflow.setId("demo3");
        workflow.setName("带降级的流程");

        // 添加任务（带降级策略）
        SingleTask task = createTask("fallback_task", "降级任务", "demoTaskExecutor");

        // 配置降级策略
        FallbackPolicy fallbackPolicy = new FallbackPolicy();
        fallbackPolicy.setEnabled(true);
        fallbackPolicy.setStaticFallbackValue(Map.of(
            "status", "FALLBACK",
            "message", "使用降级方案"
        ));
        task.setFallbackPolicy(fallbackPolicy);

        workflow.getChildren().add(task);

        // 执行工作流
        ExecutionContext context = new ExecutionContext();
        context.put("demo", "fallback");
        context.put("shouldFail", true); // 模拟失败，触发降级

        var result = executionEngine.execute(workflow, context);

        log.info("执行结果: 成功={}, 耗时={}ms", result.isSuccess(), result.getExecutionTime());
    }

    /**
     * Demo 4: 完整的订单处理流程
     */
    private void demoCompleteOrderProcess() {
        log.info("\n--- Demo 4: 完整的订单处理流程 ---");

        SequentialWorkflow workflow = new SequentialWorkflow();
        workflow.setId("order_process");
        workflow.setName("订单处理流程");

        // 1. 验证订单
        SingleTask validateTask = createTask("validate", "验证订单", "orderTaskExecutor");

        // 2. 扣减库存（带重试）
        SingleTask inventoryTask = createTask("inventory", "扣减库存", "inventoryTaskExecutor");
        RetryPolicy inventoryRetry = new RetryPolicy();
        inventoryRetry.setMaxAttempts(3);
        inventoryRetry.setBackoffPeriod(500);
        inventoryTask.setRetryPolicy(inventoryRetry);

        // 3. 处理支付（带降级）
        SingleTask paymentTask = createTask("payment", "处理支付", "paymentTaskExecutor");
        FallbackPolicy paymentFallback = new FallbackPolicy();
        paymentFallback.setEnabled(true);
        paymentFallback.setFallbackExecutorBeanName("paymentFallbackExecutor");
        paymentTask.setFallbackPolicy(paymentFallback);

        // 4. 发送通知（并行）
        // 注意：这里简化为顺序，实际可以使用ParallelWorkflow

        // 5. 保存订单
        SingleTask saveTask = createTask("save", "保存订单", "orderTaskExecutor");

        workflow.getChildren().add(validateTask);
        workflow.getChildren().add(inventoryTask);
        workflow.getChildren().add(paymentTask);
        workflow.getChildren().add(saveTask);

        // 执行工作流
        ExecutionContext context = new ExecutionContext();
        context.put("orderId", "DEMO-2024-001");
        context.put("userId", "user-demo");
        context.put("amount", 299.00);
        context.put("productId", "PROD-001");

        var result = executionEngine.execute(workflow, context);

        log.info("订单处理结果: 成功={}, 耗时={}ms", result.isSuccess(), result.getExecutionTime());
        log.info("订单详情: {}", result.getData());
    }

    /**
     * 创建任务
     */
    private SingleTask createTask(String id, String name, String executorBeanName) {
        SingleTask task = new SingleTask();
        task.setId(id);
        task.setName(name);
        task.setExecutorBeanName(executorBeanName);
        return task;
    }
}
