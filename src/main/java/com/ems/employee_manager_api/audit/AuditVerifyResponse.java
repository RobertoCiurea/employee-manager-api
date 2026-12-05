package com.ems.employee_manager_api.audit;
/**
 * Result of the chain verification. When valid=false, brokenAtId points to the first row that fails:
 * reason HASH_MISMATCH   -> expectedHash is the recomputed hash, actualHash the stored curr_hash;
 * reason CHAIN_LINK_BROKEN -> expectedHash is the curr_hash of the previous row, actualHash the stored prev_hash.
 */
public record AuditVerifyResponse(
        boolean valid,
        long checkedCount,
        Long brokenAtId,
        String reason,
        String expectedHash,
        String actualHash) {

    public static AuditVerifyResponse ok(long checkedCount) {
        return new AuditVerifyResponse(true, checkedCount, null, null, null, null);
    }

    public static AuditVerifyResponse broken(long checkedCount, Long brokenAtId, String reason,
                                             String expectedHash, String actualHash) {
        return new AuditVerifyResponse(false, checkedCount, brokenAtId, reason, expectedHash, actualHash);
    }
}