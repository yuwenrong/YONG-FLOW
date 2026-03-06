package com.orchestrator.core;

import com.orchestrator.policy.FallbackPolicy;
import com.orchestrator.policy.RetryPolicy;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 单个任务节点
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SingleTask extends WorkflowDefinition {
    /**
     * 任务执行器Bean名称
     */
    private String executorBeanName;

    /**
     * 任务执行方法
     */
    private String methodName;

    /**
     * 输入参数
     */
    private Object inputParams;

    /**
     * 重试策略
     */
    private RetryPolicy retryPolicy;

    /**
     * 降级策略
     */
    private FallbackPolicy fallbackPolicy;

    @Override
    public WorkflowResult execute(ExecutionContext context) {
        WorkflowResult result = new WorkflowResult();
        result.setWorkflowId(this.getId());

        try {
            // 从Spring容器获取任务执行器
            TaskExecutor executor = context.getBean(executorBeanName, TaskExecutor.class);

            // 执行任务（带重试和降级）
            Object taskResult = executor.execute(this, context);

            result.setSuccess(true);
            result.setMessage("Task executed successfully: " + this.getName());
            result.setData(taskResult);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Task execution failed: " + e.getMessage());
        }

        return result;
    }
}
