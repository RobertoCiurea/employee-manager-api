package com.ems.employee_manager_api.services;

import com.ems.employee_manager_api.audit.AuditService;
import com.ems.employee_manager_api.dto.EmployeeRequest;
import com.ems.employee_manager_api.dto.EmployeeResponse;
import com.ems.employee_manager_api.entity.Employee;
import com.ems.employee_manager_api.repository.EmployeeRepository;
import com.ems.employee_manager_api.repository.TeamRepository;
import com.ems.employee_manager_api.security.OwnershipEvaluator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final TeamRepository teamRepository;
    private final OwnershipEvaluator ownershipEvaluator;
    private final AuditService auditService;

    public EmployeeService(EmployeeRepository employeeRepository, TeamRepository teamRepository, OwnershipEvaluator ownershipEvaluator, AuditService auditService) {
        this.employeeRepository = employeeRepository;
        this.teamRepository = teamRepository;
        this.ownershipEvaluator = ownershipEvaluator;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(){
        //check whose team data can user
        List<Employee> employees = ownershipEvaluator.visibleTeamId()
                .map(id->employeeRepository.findByTeamId(id))
                .orElseGet(employeeRepository::findAll);
        return employees.stream().map(EmployeeResponse::from).toList();
    }


    @Transactional
    public EmployeeResponse create(EmployeeRequest employeeRequest){

        //check if user can create user and assign it to its team if it's not admin
        ownershipEvaluator.requireAccessToTeam(employeeRequest.teamId());
        if(employeeRepository.existsByKeycloakSub(employeeRequest.keycloakSub()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee already registered");
        if(employeeRepository.existsByEmail(employeeRequest.email())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee email already registered");
        }
        if(employeeRequest.teamId()!=null && !this.teamRepository.existsById(employeeRequest.teamId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Team not found: " +employeeRequest.teamId());
        }
        Employee createdEmployee = employeeRepository.save(new Employee(employeeRequest.keycloakSub(), employeeRequest.fullName(), employeeRequest.email(), employeeRequest.teamId()));
        auditService.record("CREATE_EMPLOYEE", "EMPLOYEE", createdEmployee.getId(),
                "teamId=" + createdEmployee.getTeamId() + ", keycloakSub=" + createdEmployee.getKeycloakSub());
        return EmployeeResponse.from(createdEmployee);
    }
}
