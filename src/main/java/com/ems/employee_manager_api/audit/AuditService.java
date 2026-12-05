package com.ems.employee_manager_api.audit;

import com.ems.employee_manager_api.config.CurrentUserProvider;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Appends rows to the hash chain. Disabled (no-op) when app.audit.enabled=false.
 * record() joins the caller's transaction, so a business write and its audit row commit or roll back together.
 */
@Service
public class AuditService {

    // Arbitrary constant used as the PostgreSQL advisory lock key that serializes appends to the chain.
    private static final long CHAIN_LOCK_KEY = 7_190_001L;

    private static final String ANONYMOUS = "anonymous";
    private static final int MAX_ACTOR = 64;
    private static final int MAX_ACTION = 50;
    private static final int MAX_TARGET_TYPE = 50;
    private static final int MAX_TARGET_ID = 100;
    private static final int MAX_PAGE_SIZE = 500;

    private final boolean enabled;
    private final AuditLogRepository auditLogRepository;
    private final HashChainService hashChainService;
    private final CurrentUserProvider currentUser;

    @PersistenceContext
    private EntityManager entityManager;

    public AuditService(@Value("${app.audit.enabled:true}") boolean enabled,
                        AuditLogRepository auditLogRepository,
                        HashChainService hashChainService,
                        CurrentUserProvider currentUser) {
        this.enabled = enabled;
        this.auditLogRepository = auditLogRepository;
        this.hashChainService = hashChainService;
        this.currentUser = currentUser;
    }

    /** Records a successful critical write performed by the current user. */
    @Transactional
    public void record(String action, String targetType, Object targetId, String details) {
        if (!enabled) {
            return;
        }
        append(currentActorSub(), action, targetType, targetId == null ? "" : targetId.toString(), details);
    }

    /** Records a request rejected with 403 Forbidden. Must run outside the failed business transaction. */
    @Transactional
    public void recordDenied(String httpMethod, String path, String reason) {
        if (!enabled) {
            return;
        }
        append(currentActorSub(), "ACCESS_DENIED", "ENDPOINT", httpMethod + " " + path,
                "roles=" + currentRoles() + "; reason=" + reason);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> findPage(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return auditLogRepository.findAll(PageRequest.of(safePage, safeSize, Sort.by("id").ascending()))
                .map(AuditLogResponse::from)
                .getContent();
    }

    private void append(String actorSub, String action, String targetType, String targetId, String details) {
        // Serialize appends: held until the surrounding transaction commits or rolls back.
        // CAST(... AS text) because the function returns void, which JDBC/Hibernate cannot map.
        entityManager.createNativeQuery("SELECT CAST(pg_advisory_xact_lock(:key) AS text)")
                .setParameter("key", CHAIN_LOCK_KEY)
                .getSingleResult();

        // Values are normalized BEFORE hashing so that what is hashed is exactly what is stored.
        String actor = limit(actorSub, MAX_ACTOR);
        String act = limit(action, MAX_ACTION);
        String type = limit(targetType, MAX_TARGET_TYPE);
        String target = limit(targetId, MAX_TARGET_ID);
        String text = details == null ? "" : details;

        String prevHash = auditLogRepository.findTopByOrderByIdDesc()
                .map(AuditLog::getCurrHash)
                .orElse(HashChainService.GENESIS);
        // Taken after the lock, truncated to milliseconds (PostgreSQL column is TIMESTAMPTZ(3)).
        Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        String currHash = hashChainService.computeHash(prevHash, createdAt, actor, act, type, target, text);

        auditLogRepository.save(new AuditLog(createdAt, actor, act, type, target, text, prevHash, currHash));
    }

    private String currentActorSub() {
        try {
            return currentUser.getSub();
        } catch (IllegalStateException e) {
            return ANONYMOUS;
        }
    }

    private String currentRoles() {
        try {
            return currentUser.getRoles().toString();
        } catch (IllegalStateException e) {
            return "[]";
        }
    }

    private static String limit(String value, int max) {
        String safe = value == null ? "" : value;
        return safe.length() <= max ? safe : safe.substring(0, max);
    }
}