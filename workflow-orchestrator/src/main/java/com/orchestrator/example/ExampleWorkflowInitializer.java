package com.orchestrator.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orchestrator.entity.WorkflowEntity;
import com.orchestrator.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 示例工作流初始化器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExampleWorkflowInitializer implements CommandLineRunner {

    private final WorkflowRepository workflowRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) {
        // 检查是否已存在示例工作流
        if (workflowRepository.existsByName("示例顺序工作流")) {
            log.info("Example workflows already exist, skipping initialization");
            return;
        }

        try {
            // 创建示例顺序工作流
            createSequentialWorkflow();

            // 创建示例并行工作流
            createParallelWorkflow();

            log.info("Example workflows initialized successfully");

        } catch (Exception e) {
            log.error("Failed to initialize example workflows", e);
        }
    }

    private void createSequentialWorkflow() throws Exception {
        Map<String, Object> workflowDef = new HashMap<>();
        workflowDef.put("type", "sequential");
        workflowDef.put("id", "example_sequential");
        workflowDef.put("name", "示例顺序工作流");
        workflowDef.put("description", "演示顺序执行多个任务");

        // 添加任务节点
        Map<String, Object> task1 = new HashMap<>();
        task1.put("type", "task");
        task1.put("id", "task_1");
        task1.put("name", "数据验证");
        task1.put("description", "验证输入数据的完整性");
        task1.put("executorBeanName", "exampleTaskExecutor");

        Map<String, Object> task2 = new HashMap<>();
        task2.put("type", "task");
        task2.put("id", "task_2");
        task2.put("name", "数据处理");
        task2.put("description", "处理业务逻辑");
        task2.put("executorBeanName", "exampleTaskExecutor");

        // 配置重试策略
        Map<String, Object> retryPolicy = new HashMap<>();
        retryPolicy.put("maxAttempts", 3);
        retryPolicy.put("backoffPeriod", 1000);
        retryPolicy.put("exponentialBackoff", true);
        retryPolicy.put("multiplier", 2.0);
        task2.put("retryPolicy", retryPolicy);

        // 配置降级策略
        Map<String, Object> fallbackPolicy = new HashMap<>();
        fallbackPolicy.put("enabled", true);
        fallbackPolicy.put("staticFallbackValue", Map.of("status", "FALLBACK"));
        task2.put("fallbackPolicy", fallbackPolicy);

        Map<String, Object> task3 = new HashMap<>();
        task3.put("type", "task");
        task3.put("id", "task_3");
        task3.put("name", "结果保存");
        task3.put("description", "保存处理结果");
        task3.put("executorBeanName", "exampleTaskExecutor");

        workflowDef.put("children", java.util.List.of(task1, task2, task3));

        WorkflowEntity entity = new WorkflowEntity();
        entity.setName("示例顺序工作流");
        entity.setDescription("演示顺序执行多个任务的完整流程");
        entity.setDefinition(objectMapper.writeValueAsString(workflowDef));
        entity.setStatus("ACTIVE");
        entity.setVersion("1.0");
        entity.setCreatedBy("system");

        workflowRepository.save(entity);
        log.info("Created example sequential workflow");
    }

    private void createParallelWorkflow() throws Exception {
        Map<String, Object> workflowDef = new HashMap<>();
        workflowDef.put("type", "sequential");
        workflowDef.put("id", "example_parallel");
        workflowDef.put("name", "示例并行工作流");
        workflowDef.put("description", "演示并行执行多个任务");

        // 创建并行任务组
        Map<String, Object> parallelGroup = new HashMap<>();
        parallelGroup.put("type", "parallel");
        parallelGroup.put("id", "parallel_group");
        parallelGroup.put("name", "并行任务组");
        parallelGroup.put("description", "同时执行多个通知任务");

        // 添加并行任务
        Map<String, Object> emailTask = new HashMap<>();
        emailTask.put("type", "task");
        emailTask.put("id", "send_email");
        emailTask.put("name", "发送邮件");
        emailTask.put("description", "发送邮件通知");
        emailTask.put("executorBeanName", "exampleTaskExecutor");

        Map<String, Object> smsTask = new HashMap<>();
        smsTask.put("type", "task");
        smsTask.put("id", "send_sms");
        smsTask.put("name", "发送短信");
        smsTask.put("description", "发送短信通知");
        smsTask.put("executorBeanName", "exampleTaskExecutor");

        Map<String, Object> pushTask = new HashMap<>();
        pushTask.put("type", "task");
        pushTask.put("id", "send_push");
        pushTask.put("name", "发送推送");
        pushTask.put("description", "发送推送通知");
        pushTask.put("executorBeanName", "exampleTaskExecutor");

        parallelGroup.put("children", java.util.List.of(emailTask, smsTask, pushTask));

        // 添加后续任务
        Map<String, Object> logTask = new HashMap<>();
        logTask.put("type", "task");
        logTask.put("id", "log_result");
        logTask.put("name", "记录结果");
        logTask.put("description", "记录执行结果");
        logTask.put("executorBeanName", "exampleTaskExecutor");

        workflowDef.put("children", java.util.List.of(parallelGroup, logTask));

        WorkflowEntity entity = new WorkflowEntity();
        entity.setName("示例并行工作流");
        entity.setDescription("演示并行执行多个通知任务的完整流程");
        entity.setDefinition(objectMapper.writeValueAsString(workflowDef));
        entity.setStatus("ACTIVE");
        entity.setVersion("1.0");
        entity.setCreatedBy("system");

        workflowRepository.save(entity);
        log.info("Created example parallel workflow");
    }
}
