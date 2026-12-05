package com.ems.employee_manager_api.audit;

import java.time.Instant;

//dto class for audit logs
public record AuditLogResponse(
        Long id,
        Instant createdAt,
        String actorSub,
        String action,
        String targetType,
        String targetId,
        String details,
        String prevHash,
        String currHash
) {

    public static AuditLogResponse from(AuditLog entry){
        return new AuditLogResponse(
                entry.getId(),
                entry.getCreatedAt(),
                entry.getActorSub(),
                entry.getAction(),
                entry.getTargetType(),
                entry.getTargetId(),
                entry.getDetails(),
                entry.getPrevHash(),
                entry.getCurrHash()
        );
    }
}
