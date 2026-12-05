package com.ems.employee_manager_api.controller;

import com.ems.employee_manager_api.dto.TeamRequest;
import com.ems.employee_manager_api.dto.TeamResponse;
import com.ems.employee_manager_api.services.TeamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@Tag(name = "Teams")
public class TeamController {
    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    public List<TeamResponse> listTeams() {
        return teamService.findAll();
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TeamResponse createTeam(@Valid @RequestBody TeamRequest teamRequest) {
        return teamService.create(teamRequest);
    }
}
