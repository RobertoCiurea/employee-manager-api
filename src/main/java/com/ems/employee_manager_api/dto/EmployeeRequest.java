package com.ems.employee_manager_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record EmployeeRequest(
       @NotNull UUID keycloakSub,
       @NotBlank @Size(max = 150) String fullName,
       @NotBlank String email,
       Long teamId
) {
}
