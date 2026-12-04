package com.ems.employee_manager_api.dto;

import com.ems.employee_manager_api.entity.Employee;

import java.util.UUID;

public record EmployeeResponse(
        Long id,
        UUID keycloakSub,
        String fullName,
        String email,
        Long teamId
) {
    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getKeycloakSub(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getTeamId()
        );
    }
}
