package com.orchestrator.core;

/**
 * 任务执行器接口
 */
public interface TaskExecutor {
    /**
     * 执行任务
     *
     * @param task    任务定义
     * @param context 执行上下文
     * @return 执行结果
     */
    Object execute(SingleTask task, ExecutionContext context);
}
