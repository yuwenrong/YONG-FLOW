package com.orchestrator.repository;

import com.orchestrator.entity.WorkflowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 工作流Repository
 */
@Repository
public interface WorkflowRepository extends JpaRepository<WorkflowEntity, Long> {

    /**
     * 根据名称查找工作流
     */
    Optional<WorkflowEntity> findByName(String name);

    /**
     * 根据状态查找工作流列表
     */
    List<WorkflowEntity> findByStatus(String status);

    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);
}
