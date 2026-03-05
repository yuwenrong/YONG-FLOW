package com.orchestrator.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 工作流执行请求
 */
@Data
public class WorkflowExecutionRequest {
    @NotNull(message = "工作流ID不能为空")
    private Long workflowId;

    private String triggeredBy;

    private Object contextData;
}
