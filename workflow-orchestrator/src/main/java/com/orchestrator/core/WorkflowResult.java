package com.orchestrator.core;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作流执行结果
 */
@Data
public class WorkflowResult {
    /**
     * 工作流ID
     */
    private String workflowId;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 结果消息
     */
    private String message;

    /**
     * 结果数据
     */
    private Object data;

    /**
     * 子工作流结果列表
     */
    private List<WorkflowResult> results = new ArrayList<>();

    /**
     * 执行时间（毫秒）
     */
    private long executionTime;

    /**
     * 扩展属性
     */
    private Map<String, Object> attributes = new HashMap<>();
}
