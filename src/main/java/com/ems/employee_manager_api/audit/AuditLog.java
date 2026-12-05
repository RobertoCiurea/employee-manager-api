package com.ems.employee_manager_api.audit;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //data when audit was created
    @Column(name = "created_at", nullable = false, updatable = false, precision = 3)
    private Instant createdAt;

    //keycloak subject (the user who did the action)
    @Column(name = "actor_sub", nullable = false, length = 64)
    private String actorSub;

    //rest method (GET, POST, PUT, PATCH)
    @Column(name = "action", nullable = false, length = 50)
    private String action;

    //target's entity type (Employee, Team, Task)
    @Column(name = "target_type", nullable = false, length = 50)
    private String targetType;

    //target's entity id
    @Column(name = "target_id", nullable = false, length = 100)
    private String targetId;

    //audit details
    @Column(name = "details", nullable = false, columnDefinition = "TEXT")
    private String details;

    //previous audit hash (sha-256) (hash-chain implementation - if an audit log is modified it will
    //affect the whole chain)
    @Column(name = "prev_hash", nullable = false, length = 64)
    private String prevHash;

    //current hash
    @Column(name = "curr_hash", nullable = false, length = 64)
    private String currHash;

    protected AuditLog() {

    }

    public AuditLog(Instant createdAt, String actorSub, String action, String targetType, String targetId, String details, String prevHash, String currHash) {
        this.createdAt = createdAt;
        this.actorSub = actorSub;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.details = details;
        this.prevHash = prevHash;
        this.currHash = currHash;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getActorSub() {
        return actorSub;
    }

    public void setActorSub(String actorSub) {
        this.actorSub = actorSub;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getPrevHash() {
        return prevHash;
    }

    public void setPrevHash(String prevHash) {
        this.prevHash = prevHash;
    }

    public String getCurrHash() {
        return currHash;
    }

    public void setCurrHash(String currHash) {
        this.currHash = currHash;
    }
}
