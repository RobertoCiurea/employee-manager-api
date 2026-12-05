package com.ems.employee_manager_api.repository;

import com.ems.employee_manager_api.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByTeamId(Long id);
}
