package com.ems.employee_manager_api.controller;

import com.ems.employee_manager_api.dto.EmployeeRequest;
import com.ems.employee_manager_api.dto.EmployeeResponse;
import com.ems.employee_manager_api.services.EmployeeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employees")
public class EmployeeController {

    public final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<EmployeeResponse> getEmployees()
    {
        return employeeService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest employeeRequest){
        return employeeService.create(employeeRequest);
    }
}
