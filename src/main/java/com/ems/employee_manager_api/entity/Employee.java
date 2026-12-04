package com.ems.employee_manager_api.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //keycloak userid (sub claim from jwt)
    @Column(name="keycloak_sub", unique = true, nullable = false)
    private UUID keycloakSub;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "team_id")
    private Long teamId;

    protected Employee() {

    }

    public Employee(Long id, UUID keycloakSub, String fullName, String email, Long teamId) {
        this.id = id;
        this.keycloakSub = keycloakSub;
        this.fullName = fullName;
        this.email = email;
        this.teamId = teamId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getKeycloakSub() {
        return keycloakSub;
    }

    public void setKeycloakSub(UUID keycloakSub) {
        this.keycloakSub = keycloakSub;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }
}
