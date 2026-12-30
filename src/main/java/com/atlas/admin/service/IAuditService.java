package com.atlas.admin.service;

import com.atlas.admin.domain.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface IAuditService {

    // --- reads ---

    Page<AuditLog> list(String actor,
                        String action,
                        String entityType,
                        UUID entityId,
                        LocalDateTime from,
                        LocalDateTime to,
                        Pageable pageable);

    Optional<AuditLog> findById(UUID id);

    // --- writes ---

    /**
     * Security event, written in its own transaction so it survives a
     * rollback of the surrounding business operation.
     */
    void recordSecurity(String action, String actorUsername, String summary);

    /** Business event without before/after payload. */
    void record(String action, String entityType, UUID entityId, String summary);

    /** Business event with before/after JSON snapshots. */
    void recordChange(String action, String entityType, UUID entityId,
                      String summary, String oldValues, String newValues);
}