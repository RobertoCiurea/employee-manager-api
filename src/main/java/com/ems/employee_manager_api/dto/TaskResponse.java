package com.ems.employee_manager_api.dto;

import com.ems.employee_manager_api.entity.Task;
import com.ems.employee_manager_api.entity.TaskStatus;

import java.time.Instant;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Long teamId,
        Long assigneeId,
        Instant createdAt
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getTeamId(),
                task.getAssigneeId(),
                task.getCreatedAt()
        );
    }
}
