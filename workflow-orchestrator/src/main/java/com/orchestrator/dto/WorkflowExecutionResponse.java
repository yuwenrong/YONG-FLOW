package com.orchestrator.dto;

import lombok.Data;

/**
 * 工作流执行响应
 */
@Data
public class WorkflowExecutionResponse {
    private String executionId;

    private String workflowName;

    private boolean success;

    private String message;

    private Object data;

    private Long executionTime;

    private String status;
}
