package com.ems.employee_manager_api.audit;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@Tag(name = "Audit logs")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {
    private final AuditService auditService;
    private final AuditVerificationService verificationService;

    public AuditLogController(AuditService auditService, AuditVerificationService verificationService) {
        this.auditService = auditService;
        this.verificationService = verificationService;
    }

    @GetMapping("/logs")
    public List<AuditLogResponse> logs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ){
        return auditService.findPage(page, size);

    }

    @GetMapping("/verify")
    public AuditVerifyResponse verify() {
        return verificationService.verify();
    }
}
