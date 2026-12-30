package com.atlas.admin.repository;

import com.atlas.admin.domain.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    Page<AuditLog> findByActorUsernameOrderByTimestampDesc(String actorUsername, Pageable pageable);

    Page<AuditLog> findByActionOrderByTimestampDesc(String action, Pageable pageable);

    Page<AuditLog> findByEntityTypeAndEntityIdOrderByTimestampDesc(
            String entityType, UUID entityId, Pageable pageable);

    Page<AuditLog> findByTimestampBetweenOrderByTimestampDesc(
            LocalDateTime from, LocalDateTime to, Pageable pageable);

    Page<AuditLog> findByActorUsernameAndActionOrderByTimestampDesc(
            String actorUsername, String action, Pageable pageable);

    // No delete methods on purpose - audit rows are append-only.
    // Retention pruning, when added, should be a separate scheduled service
    // that uses a dedicated query, not general-purpose delete methods.
}