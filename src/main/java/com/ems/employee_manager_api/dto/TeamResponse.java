package com.ems.employee_manager_api.dto;

import com.ems.employee_manager_api.entity.Team;

public record TeamResponse(Long id, String name, Long managerId) {
    public static TeamResponse from(Team team) {
        return new TeamResponse(team.getId(), team.getName(), team.getManagerId());
    }
}
