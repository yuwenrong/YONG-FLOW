package com.orchestrator.repository;

import com.orchestrator.entity.WorkflowExecutionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 工作流执行历史Repository
 */
@Repository
public interface WorkflowExecutionHistoryRepository extends JpaRepository<WorkflowExecutionHistory, Long> {

    /**
     * 根据执行ID查找历史记录
     */
    Optional<WorkflowExecutionHistory> findByExecutionId(String executionId);

    /**
     * 根据工作流ID查找执行历史
     */
    List<WorkflowExecutionHistory> findByWorkflowIdOrderByStartTimeDesc(Long workflowId);

    /**
     * 根据状态查找执行历史
     */
    List<WorkflowExecutionHistory> findByStatusOrderByStartTimeDesc(String status);
}
