package com.ems.employee_manager_api.dto;

import com.ems.employee_manager_api.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(
        @NotNull TaskStatus status
        ) {
}
