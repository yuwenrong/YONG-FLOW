package com.orchestrator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orchestrator.core.ExecutionContext;
import com.orchestrator.core.WorkflowDefinition;
import com.orchestrator.core.WorkflowResult;
import com.orchestrator.dto.WorkflowDTO;
import com.orchestrator.dto.WorkflowExecutionRequest;
import com.orchestrator.dto.WorkflowExecutionResponse;
import com.orchestrator.entity.WorkflowEntity;
import com.orchestrator.entity.WorkflowExecutionHistory;
import com.orchestrator.engine.WorkflowExecutionEngine;
import com.orchestrator.repository.WorkflowExecutionHistoryRepository;
import com.orchestrator.repository.WorkflowRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 工作流控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionHistoryRepository executionHistoryRepository;
    private final WorkflowExecutionEngine executionEngine;
    private final ObjectMapper objectMapper;

    /**
     * 创建工作流
     */
    @PostMapping
    public ResponseEntity<WorkflowDTO> createWorkflow(@Valid @RequestBody WorkflowDTO workflowDTO) {
        WorkflowEntity entity = new WorkflowEntity();
        entity.setName(workflowDTO.getName());
        entity.setDescription(workflowDTO.getDescription());
        entity.setDefinition(workflowDTO.getDefinition());
        entity.setStatus(workflowDTO.getStatus() != null ? workflowDTO.getStatus() : "ACTIVE");
        entity.setVersion(workflowDTO.getVersion() != null ? workflowDTO.getVersion() : "1.0");
        entity.setCreatedBy("system");

        WorkflowEntity saved = workflowRepository.save(entity);
        return ResponseEntity.ok(toDTO(saved));
    }

    /**
     * 获取所有工作流
     */
    @GetMapping
    public ResponseEntity<List<WorkflowDTO>> getAllWorkflows() {
        List<WorkflowEntity> workflows = workflowRepository.findAll();
        return ResponseEntity.ok(workflows.stream().map(this::toDTO).toList());
    }

    /**
     * 获取工作流详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<WorkflowDTO> getWorkflow(@PathVariable Long id) {
        return workflowRepository.findById(id)
            .map(this::toDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 更新工作流
     */
    @PutMapping("/{id}")
    public ResponseEntity<WorkflowDTO> updateWorkflow(
            @PathVariable Long id,
            @Valid @RequestBody WorkflowDTO workflowDTO) {
        return workflowRepository.findById(id)
            .map(entity -> {
                entity.setName(workflowDTO.getName());
                entity.setDescription(workflowDTO.getDescription());
                entity.setDefinition(workflowDTO.getDefinition());
                entity.setStatus(workflowDTO.getStatus());
                entity.setUpdatedBy("system");
                return workflowRepository.save(entity);
            })
            .map(this::toDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 删除工作流
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkflow(@PathVariable Long id) {
        if (workflowRepository.existsById(id)) {
            workflowRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * 执行工作流
     */
    @PostMapping("/{id}/execute")
    public ResponseEntity<WorkflowExecutionResponse> executeWorkflow(
            @PathVariable Long id,
            @RequestBody(required = false) WorkflowExecutionRequest request) {
        return workflowRepository.findById(id)
            .map(entity -> {
                try {
                    // 解析工作流定义
                    WorkflowDefinition workflow = objectMapper.readValue(
                        entity.getDefinition(),
                        WorkflowDefinition.class
                    );

                    // 创建执行上下文
                    ExecutionContext context = new ExecutionContext();
                    if (request != null && request.getContextData() != null) {
                        context.getContextData().putAll((java.util.Map<String, Object>) request.getContextData());
                    }

                    // 执行工作流
                    WorkflowResult result = executionEngine.execute(workflow, context);

                    // 记录执行历史
                    String executionId = UUID.randomUUID().toString();
                    WorkflowExecutionHistory history = new WorkflowExecutionHistory();
                    history.setWorkflowId(entity.getId());
                    history.setWorkflowName(entity.getName());
                    history.setExecutionId(executionId);
                    history.setStatus(result.isSuccess() ? "COMPLETED" : "FAILED");
                    history.setResult(objectMapper.writeValueAsString(result));
                    history.setErrorMessage(result.isSuccess() ? null : result.getMessage());
                    history.setExecutionTime(result.getExecutionTime());
                    history.setEndTime(LocalDateTime.now());
                    history.setTriggeredBy(request != null ? request.getTriggeredBy() : "system");
                    executionHistoryRepository.save(history);

                    // 构建响应
                    WorkflowExecutionResponse response = new WorkflowExecutionResponse();
                    response.setExecutionId(executionId);
                    response.setWorkflowName(entity.getName());
                    response.setSuccess(result.isSuccess());
                    response.setMessage(result.getMessage());
                    response.setData(result.getData());
                    response.setExecutionTime(result.getExecutionTime());
                    response.setStatus(result.isSuccess() ? "COMPLETED" : "FAILED");

                    return ResponseEntity.ok(response);

                } catch (Exception e) {
                    log.error("Failed to execute workflow: {}", e.getMessage(), e);
                    WorkflowExecutionResponse response = new WorkflowExecutionResponse();
                    response.setSuccess(false);
                    response.setMessage("Execution error: " + e.getMessage());
                    response.setStatus("FAILED");
                    return ResponseEntity.internalServerError().body(response);
                }
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 获取工作流执行历史
     */
    @GetMapping("/{id}/history")
    public ResponseEntity<List<WorkflowExecutionHistory>> getExecutionHistory(@PathVariable Long id) {
        List<WorkflowExecutionHistory> history = executionHistoryRepository
            .findByWorkflowIdOrderByStartTimeDesc(id);
        return ResponseEntity.ok(history);
    }

    /**
     * 获取执行历史详情
     */
    @GetMapping("/executions/{executionId}")
    public ResponseEntity<WorkflowExecutionHistory> getExecutionDetail(@PathVariable String executionId) {
        return executionHistoryRepository.findByExecutionId(executionId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    private WorkflowDTO toDTO(WorkflowEntity entity) {
        WorkflowDTO dto = new WorkflowDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setDefinition(entity.getDefinition());
        dto.setStatus(entity.getStatus());
        dto.setVersion(entity.getVersion());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setUpdatedBy(entity.getUpdatedBy());
        return dto;
    }
}
