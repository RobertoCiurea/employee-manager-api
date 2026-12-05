package com.ems.employee_manager_api.services;

import com.ems.employee_manager_api.audit.AuditService;
import com.ems.employee_manager_api.dto.TeamRequest;
import com.ems.employee_manager_api.dto.TeamResponse;
import com.ems.employee_manager_api.entity.Team;
import com.ems.employee_manager_api.repository.EmployeeRepository;
import com.ems.employee_manager_api.repository.TeamRepository;
import com.ems.employee_manager_api.security.OwnershipEvaluator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TeamService {
    private final TeamRepository teamRepository;
    private final EmployeeRepository employeeRepository;
    private final OwnershipEvaluator ownershipEvaluator;
    private final AuditService auditService;

    public TeamService(TeamRepository teamRepository, EmployeeRepository employeeRepository, OwnershipEvaluator ownershipEvaluator, AuditService auditService) {
        this.teamRepository = teamRepository;
        this.employeeRepository = employeeRepository;
        this.ownershipEvaluator = ownershipEvaluator;
        this.auditService = auditService;
    }

    //find all teams and return them in a list of dtos
    @Transactional(readOnly = true)
    public List<TeamResponse> findAll() {
      List<Team> teams = ownershipEvaluator.visibleTeamId()
              .map(id->teamRepository.findById(id).stream().toList())
              .orElseGet(teamRepository::findAll);
      return teams.stream().map(TeamResponse::from).toList();

    }

    @Transactional
    public TeamResponse create(TeamRequest teamRequest) {
        if(teamRepository.existsByName(teamRequest.name())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Team name already exists");
        }

        if(teamRequest.managerId() != null && !employeeRepository.existsById(teamRequest.managerId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Manager not found: "+teamRequest.managerId());
        }

        Team createdTeam = teamRepository.save(new Team(teamRequest.name(), teamRequest.managerId()));
        auditService.record("CREATE_TEAM", "TEAM", createdTeam.getId(), "managerId=" + createdTeam.getManagerId());
        return TeamResponse.from(createdTeam);
    }
}
