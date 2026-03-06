package com.orchestrator.core;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 顺序执行的工作流
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SequentialWorkflow extends WorkflowDefinition {
    /**
     * 子工作流列表，按顺序执行
     */
    private List<WorkflowDefinition> children;

    public SequentialWorkflow() {
        this.children = new ArrayList<>();
    }

    @Override
    public WorkflowResult execute(ExecutionContext context) {
        WorkflowResult finalResult = new WorkflowResult();
        finalResult.setWorkflowId(this.getId());
        finalResult.setSuccess(true);

        for (WorkflowDefinition child : children) {
            WorkflowResult result = child.execute(context);
            finalResult.getResults().add(result);

            if (!result.isSuccess()) {
                finalResult.setSuccess(false);
                finalResult.setMessage("Sequential workflow failed at: " + child.getName());
                return finalResult;
            }
        }

        finalResult.setMessage("Sequential workflow completed successfully");
        return finalResult;
    }
}
