package com.ems.employee_manager_api.controller;

import com.ems.employee_manager_api.dto.TaskRequest;
import com.ems.employee_manager_api.dto.TaskResponse;
import com.ems.employee_manager_api.dto.TaskStatusRequest;
import com.ems.employee_manager_api.services.TaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskResponse> listTasks() {
        return taskService.findAll();
    }

    @GetMapping("/{id}")
    public TaskResponse findTaskById(@PathVariable long id) {
        return taskService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TaskResponse create(@Valid @RequestBody TaskRequest taskRequest ) {
        return taskService.create(taskRequest);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TaskResponse update( @PathVariable Long id,
                                @Valid @RequestBody TaskRequest taskRequest ) {

        return taskService.update(id, taskRequest);
    }

    @PatchMapping("/{id}/status")
    public TaskResponse updateStatus(@PathVariable Long id, @Valid @RequestBody TaskStatusRequest statusRequest ) {
        return taskService.updateStatus(id, statusRequest.status());
    }
}
