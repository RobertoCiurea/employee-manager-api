package com.ems.employee_manager_api.repository;

import com.ems.employee_manager_api.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);

    boolean existsByKeycloakSub(UUID keycloakSub);

    Optional<Employee> findByKeycloakSub(UUID keycloakSub);

    List<Employee> findByTeamId(Long teamId);
}
