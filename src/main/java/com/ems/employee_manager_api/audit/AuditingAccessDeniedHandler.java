package com.ems.employee_manager_api.audit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Handles 403 responses produced by the URL rules in SecurityConfig (before any controller runs),
 * records them in the audit chain and answers with the same JSON shape as GlobalExceptionHandler.
 */
@Component
public class AuditingAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger LOG = LoggerFactory.getLogger(AuditingAccessDeniedHandler.class);

    private final AuditService auditService;

    public AuditingAccessDeniedHandler(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        try {
            auditService.recordDenied(request.getMethod(), request.getRequestURI(), "Denied by URL access rule");
        } catch (RuntimeException e) {
            // The client must still receive its 403 even if the audit write fails.
            LOG.error("Could not write the audit entry for a denied request", e);
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/problem+json");
        response.getWriter().write(
                "{\"type\":\"about:blank\",\"title\":\"Forbidden\",\"status\":403,\"detail\":\"Access denied\"}");
    }
}