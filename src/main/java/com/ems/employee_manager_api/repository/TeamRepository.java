package com.ems.employee_manager_api.repository;

import com.ems.employee_manager_api.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {

     boolean existsByName(String name);
}
