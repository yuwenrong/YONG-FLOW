package com.orchestrator.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工作流执行历史
 */
@Data
@Entity
@Table(name = "workflow_execution_history")
public class WorkflowExecutionHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workflow_id", nullable = false)
    private Long workflowId;

    @Column(name = "workflow_name", nullable = false, length = 255)
    private String workflowName;

    @Column(name = "execution_id", nullable = false, length = 100)
    private String executionId;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "result", columnDefinition = "TEXT")
    private String result;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "execution_time")
    private Long executionTime;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "triggered_by", length = 100)
    private String triggeredBy;

    @PrePersist
    protected void onCreate() {
        startTime = LocalDateTime.now();
    }
}
