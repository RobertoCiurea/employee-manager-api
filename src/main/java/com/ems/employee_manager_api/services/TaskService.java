package com.ems.employee_manager_api.services;

import com.ems.employee_manager_api.audit.AuditService;
import com.ems.employee_manager_api.dto.TaskRequest;
import com.ems.employee_manager_api.dto.TaskResponse;
import com.ems.employee_manager_api.entity.Task;
import com.ems.employee_manager_api.entity.TaskStatus;
import com.ems.employee_manager_api.repository.EmployeeRepository;
import com.ems.employee_manager_api.repository.TaskRepository;
import com.ems.employee_manager_api.repository.TeamRepository;
import com.ems.employee_manager_api.security.OwnershipEvaluator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;
    private final TeamRepository teamRepository;
    private final OwnershipEvaluator  ownershipEvaluator;
    private final AuditService auditService;

    public TaskService(TaskRepository taskRepository,
                       EmployeeRepository employeeRepository,
                       TeamRepository teamRepository,
                       OwnershipEvaluator ownershipEvaluator,
                       AuditService auditService) {
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
        this.teamRepository = teamRepository;
        this.ownershipEvaluator = ownershipEvaluator;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll(){
        List<Task> tasks = ownershipEvaluator.visibleTeamId()
                .map(id->taskRepository.findByTeamId(id))
                .orElseGet(taskRepository::findAll);
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(Long id){
        Task task = findTask(id);
        //check if user can access team's task
        //user can access only their assigned team tasks (except for admins)
        ownershipEvaluator.requireAccessToTeam(task.getTeamId());
        //if it passes it means the task was indeed assigned to user's team
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse create(TaskRequest taskRequest){
        ownershipEvaluator.requireAccessToTeam(taskRequest.teamId());
      validateReferences(taskRequest);
        TaskStatus status = taskRequest.status()!=null ? taskRequest.status() : TaskStatus.TODO;
        Task createdTask = taskRepository.save( new Task(taskRequest.title(), taskRequest.description(), status, taskRequest.teamId(), taskRequest.assigneeId()));
        auditService.record("CREATE_TASK", "TASK", createdTask.getId(), describe(createdTask));
        return TaskResponse.from(createdTask);

    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest taskRequest){
        Task task = findTask(id);

        //check if user's team owns both the updated task and already existing task
        ownershipEvaluator.requireAccessToTeam(task.getTeamId());
        ownershipEvaluator.requireAccessToTeam(taskRequest.teamId());
        validateReferences(taskRequest);
        task.setTitle(taskRequest.title());
        task.setDescription(taskRequest.description());
        task.setTeamId(taskRequest.teamId());
        task.setAssigneeId(taskRequest.assigneeId());
        if(taskRequest.status()!=null){
            task.setStatus(taskRequest.status());
        }
        Task saved = taskRepository.save(task);
        auditService.record("UPDATE_TASK", "TASK", saved.getId(), describe(saved));
        return TaskResponse.from(saved);
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus status){
        Task task = findTask(id);
        ownershipEvaluator.requireAccessToUpdateTaskStatus(task);
        //get previous task status before updating it
        TaskStatus previous = task.getStatus();
        task.setStatus(status);
        Task saved = taskRepository.save(task);
        auditService.record("UPDATE_TASK_STATUS", "TASK", saved.getId(), "status=" + previous + "->" + status);
        return TaskResponse.from(saved);
    }

    private static String describe(Task task) {
        return "teamId=" + task.getTeamId()
                + ", assigneeId=" + task.getAssigneeId()
                + ", status=" + task.getStatus();
    }

    private void validateReferences(TaskRequest taskRequest) {
        if(!teamRepository.existsById(taskRequest.teamId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Team Not Found: "+taskRequest.teamId());
        if(taskRequest.assigneeId()!=null && !employeeRepository.existsById(taskRequest.assigneeId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assignee Not Found: "+taskRequest.assigneeId());
        }
    }

    private Task findTask(Long id){
        return taskRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

}
