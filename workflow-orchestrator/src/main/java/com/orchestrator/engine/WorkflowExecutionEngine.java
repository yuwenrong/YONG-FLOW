package com.orchestrator.engine;

import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.SingleTask;
import com.orchestrator.core.TaskExecutor;
import com.orchestrator.core.WorkflowDefinition;
import com.orchestrator.core.WorkflowResult;
import com.orchestrator.policy.FallbackPolicy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * 工作流执行引擎
 */
@Slf4j
@Component
public class WorkflowExecutionEngine {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RetryEngine retryEngine;

    @Autowired
    private FallbackEngine fallbackEngine;

    @Autowired
    private ExceptionHandlerEngine exceptionHandlerEngine;

    /**
     * 执行工作流
     */
    public WorkflowResult execute(WorkflowDefinition workflow) {
        return execute(workflow, createExecutionContext());
    }

    /**
     * 执行工作流（带上下文）
     */
    public WorkflowResult execute(WorkflowDefinition workflow, ExecutionContext context) {
        long startTime = System.currentTimeMillis();

        try {
            WorkflowResult result = workflow.execute(context);
            result.setExecutionTime(System.currentTimeMillis() - startTime);
            return result;
        } catch (Exception e) {
            log.error("Workflow execution failed: {}", e.getMessage(), e);
            WorkflowResult result = new WorkflowResult();
            result.setSuccess(false);
            result.setMessage("Workflow execution error: " + e.getMessage());
            result.setExecutionTime(System.currentTimeMillis() - startTime);
            return result;
        }
    }

    /**
     * 创建执行上下文
     */
    private ExecutionContext createExecutionContext() {
        ExecutionContext context = new ExecutionContext();
        context.setBeanProvider(applicationContext::getBean);
        return context;
    }

    /**
     * 执行单个任务（带重试和降级）
     */
    public Object executeTask(SingleTask task, ExecutionContext context) throws Exception {
        TaskExecutor executor = context.getBean(task.getExecutorBeanName(), TaskExecutor.class);

        // 使用降级引擎包装执行
        return fallbackEngine.executeWithFallback(task, context, () -> {
            // 使用重试引擎包装执行
            try {
                return retryEngine.executeWithRetry(task, context, retryContext -> {
                    return executor.execute(task, context);
                });
            } catch (Exception e) {
                Exception handledException = exceptionHandlerEngine.handleException(task, e, context);
                if (handledException != null) {
                    throw new RuntimeException(handledException) ;
                }
                return null;
            }
        });
    }
}
