package com.orchestrator.core;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 工作流定义基类
 */
@Data
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = SequentialWorkflow.class, name = "sequential"),
    @JsonSubTypes.Type(value = ParallelWorkflow.class, name = "parallel"),
    @JsonSubTypes.Type(value = SingleTask.class, name = "task")
})
public abstract class WorkflowDefinition {
    /**
     * 工作流节点ID
     */
    private String id;

    /**
     * 工作流节点名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 执行工作流
     */
    public abstract WorkflowResult execute(ExecutionContext context);
}
