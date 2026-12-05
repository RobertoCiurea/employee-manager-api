package com.ems.employee_manager_api.services;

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

import java.net.http.HttpRequest;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;
    private final TeamRepository teamRepository;
    private final OwnershipEvaluator  ownershipEvaluator;

    public TaskService(TaskRepository taskRepository,
                       EmployeeRepository employeeRepository,
                       TeamRepository teamRepository,
                       OwnershipEvaluator ownershipEvaluator) {
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
        this.teamRepository = teamRepository;
        this.ownershipEvaluator = ownershipEvaluator;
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
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus status){
        Task task = findTask(id);
        ownershipEvaluator.requireAccessToUpdateTaskStatus(task);
        task.setStatus(status);
        return TaskResponse.from(taskRepository.save(task));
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
