package com.orchestrator.core;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 并行执行的工作流
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ParallelWorkflow extends WorkflowDefinition {
    /**
     * 子工作流列表，并行执行
     */
    private List<WorkflowDefinition> children;

    public ParallelWorkflow() {
        this.children = new ArrayList<>();
    }

    @Override
    public WorkflowResult execute(ExecutionContext context) {
        WorkflowResult finalResult = new WorkflowResult();
        finalResult.setWorkflowId(this.getId());
        finalResult.setSuccess(true);

        ExecutorService executor = Executors.newFixedThreadPool(children.size());
        List<CompletableFuture<WorkflowResult>> futures = new ArrayList<>();

        try {
            // 并行执行所有子工作流
            for (WorkflowDefinition child : children) {
                CompletableFuture<WorkflowResult> future = CompletableFuture.supplyAsync(
                    () -> child.execute(context),
                    executor
                );
                futures.add(future);
            }

            // 等待所有任务完成
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            // 收集结果
            for (CompletableFuture<WorkflowResult> future : futures) {
                WorkflowResult result = future.get();
                finalResult.getResults().add(result);

                if (!result.isSuccess()) {
                    finalResult.setSuccess(false);
                    finalResult.setMessage("Parallel workflow had failures");
                }
            }

            if (finalResult.isSuccess()) {
                finalResult.setMessage("Parallel workflow completed successfully");
            }

        } catch (Exception e) {
            finalResult.setSuccess(false);
            finalResult.setMessage("Parallel workflow execution error: " + e.getMessage());
        } finally {
            executor.shutdown();
        }

        return finalResult;
    }
}
