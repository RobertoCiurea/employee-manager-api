package com.ems.employee_manager_api.audit;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Walks the whole chain in id order and recomputes every hash. */
@Service
public class AuditVerificationService {

    private static final int BATCH_SIZE = 500;

    private final AuditLogRepository auditLogRepository;
    private final HashChainService hashChainService;

    @PersistenceContext
    private EntityManager entityManager;

    public AuditVerificationService(AuditLogRepository auditLogRepository, HashChainService hashChainService) {
        this.auditLogRepository = auditLogRepository;
        this.hashChainService = hashChainService;
    }

    @Transactional(readOnly = true)
    public AuditVerifyResponse verify() {
        String expectedPrevHash = HashChainService.GENESIS;
        long checkedCount = 0;
        long lastId = 0;

        while (true) {
            List<AuditLog> batch = auditLogRepository
                    .findByIdGreaterThanOrderByIdAsc(lastId, PageRequest.ofSize(BATCH_SIZE));
            if (batch.isEmpty()) {
                break;
            }
            for (AuditLog entry : batch) {
                checkedCount++;

                // 1. The row must point to the stored hash of the previous row (detects deleted/reordered rows).
                if (!entry.getPrevHash().equals(expectedPrevHash)) {
                    return AuditVerifyResponse.broken(checkedCount, entry.getId(), "CHAIN_LINK_BROKEN",
                            expectedPrevHash, entry.getPrevHash());
                }
                // 2. The stored hash must match the row's own content (detects edited rows).
                String recomputed = hashChainService.computeHash(entry);
                if (!recomputed.equals(entry.getCurrHash())) {
                    return AuditVerifyResponse.broken(checkedCount, entry.getId(), "HASH_MISMATCH",
                            recomputed, entry.getCurrHash());
                }
                expectedPrevHash = entry.getCurrHash();
                lastId = entry.getId();
            }
            entityManager.clear(); // keep memory flat on large tables
        }
        return AuditVerifyResponse.ok(checkedCount);
    }
}