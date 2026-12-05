package com.ems.employee_manager_api.audit;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

@Component
/**
 * Pure hash computation for the audit chain (no database access, easy to unit test).
 * hash = SHA-256(prev_hash | created_at | actor_sub | action | target_type | target_id | details)
 */
public class HashChainService {
    public static final String GENESIS = "GENESIS";

    private static final String SEPARATOR = "|";

    // Fixed width (always 3 fractional digits), UTC, so the text is identical on every machine.
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    public String formatTimestamp(Instant createdAt) {
        return TIMESTAMP_FORMAT.format(createdAt.truncatedTo(ChronoUnit.MILLIS));
    }

    public String computeHash(String prevHash, Instant createdAt, String actorSub, String action,
                              String targetType, String targetId, String details) {
        String input = String.join(SEPARATOR,
                nullToEmpty(prevHash),
                formatTimestamp(createdAt),
                nullToEmpty(actorSub),
                nullToEmpty(action),
                nullToEmpty(targetType),
                nullToEmpty(targetId),
                nullToEmpty(details));
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /** Recomputes the hash of a stored row from its own fields (used by the verification). */
    public String computeHash(AuditLog entry) {
        return computeHash(entry.getPrevHash(), entry.getCreatedAt(), entry.getActorSub(), entry.getAction(),
                entry.getTargetType(), entry.getTargetId(), entry.getDetails());
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
