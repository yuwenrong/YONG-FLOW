package com.orchestrator.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 工作流DTO
 */
@Data
public class WorkflowDTO {
    private Long id;

    @NotBlank(message = "工作流名称不能为空")
    private String name;

    private String description;

    @NotNull(message = "工作流定义不能为空")
    private String definition;

    private String status;

    private String version;

    private String createdBy;

    private String updatedBy;
}
