package com.ems.employee_manager_api.dto;

import com.ems.employee_manager_api.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 2000) String description,
        TaskStatus status,
        @NotNull Long teamId,
        Long assigneeId

) {
}
