package com.atlas.admin.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.atlas.admin.domain.AuditAction;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Append-only audit trail. Never updated, never deleted from application code.
 * One table serves both "audit log" (technical view) and "activity history"
 * (human-readable view) - they are the same rows, different projections.
 */
@Getter
@Setter
@Entity
@Table(
        name = "AUDIT_LOGS",
        indexes = {
                @Index(name = "idx_audit_ts",     columnList = "timestamp"),
                @Index(name = "idx_audit_actor",  columnList = "actor_username"),
                @Index(name = "idx_audit_action", columnList = "action"),
                @Index(name = "idx_audit_entity", columnList = "entity_type, entity_id")
        }
)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    /** Username of the actor. Null for anonymous events (e.g. failed login before auth). */
    @Column(name = "actor_username", length = 100)
    private String actorUsername;

    /**
     * One of the well-known verbs in {@link AuditAction}, or a custom string
     * for module-specific events. Stored as a plain string so new actions
     * don't require a schema change.
     */
    @Column(nullable = false, length = 60)
    private String action;

    /** Entity class name ("User", "Product", ...). Null for non-entity events. */
    @Column(name = "entity_type", length = 60)
    private String entityType;

    /** UUID of the affected entity. Null for non-entity events. */
    @Column(name = "entity_id")
    private UUID entityId;

    /** Human-readable one-liner shown in the activity feed. */
    @Column(length = 500)
    private String summary;

    /** JSON snapshot of the entity before the change. Null for creates. */
    @Lob
    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues;

    /** JSON snapshot of the entity after the change. Null for deletes. */
    @Lob
    @Column(name = "new_values", columnDefinition = "TEXT")
    private String newValues;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @PrePersist
    void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}