package com.atlas.admin.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import com.atlas.admin.domain.AuditLog;
import com.atlas.admin.repository.AuditLogRepository;
import com.atlas.admin.service.IAuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Single entry point for writing audit records and reading them back.
 *
 * Must remain a LEAF service: it must not depend on any other business
 * service (UserService, ProductService, ...) to avoid circular dependencies.
 *
 * Never pass passwords, tokens, or full request bodies as old/new values.
 */
@Service
@RequiredArgsConstructor
public class AuditService implements IAuditService {

    private final AuditLogRepository auditLogRepository;

    // -----------------------------------------------------------------
    // Reads
    // -----------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> list(String actor,
                               String action,
                               String entityType,
                               UUID entityId,
                               LocalDateTime from,
                               LocalDateTime to,
                               Pageable pageable) {

        if (actor != null && action != null) {
            return auditLogRepository
                    .findByActorUsernameAndActionOrderByTimestampDesc(actor, action, pageable);
        }
        if (actor != null) {
            return auditLogRepository
                    .findByActorUsernameOrderByTimestampDesc(actor, pageable);
        }
        if (action != null) {
            return auditLogRepository
                    .findByActionOrderByTimestampDesc(action, pageable);
        }
        if (entityType != null && entityId != null) {
            return auditLogRepository
                    .findByEntityTypeAndEntityIdOrderByTimestampDesc(entityType, entityId, pageable);
        }
        if (from != null && to != null) {
            return auditLogRepository
                    .findByTimestampBetweenOrderByTimestampDesc(from, to, pageable);
        }
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuditLog> findById(UUID id) {
        return auditLogRepository.findById(id);
    }

    // -----------------------------------------------------------------
    // Writes: security events
    // -----------------------------------------------------------------

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSecurity(String action, String actorUsername, String summary) {
        AuditLog log = newLog(action, null, null, summary, null, null);
        log.setActorUsername(actorUsername);
        save(log);
    }

    // -----------------------------------------------------------------
    // Writes: business events
    // -----------------------------------------------------------------

    @Override
    @Transactional
    public void record(String action, String entityType, UUID entityId, String summary) {
        save(newLog(action, entityType, entityId, summary, null, null));
    }

    @Override
    @Transactional
    public void recordChange(String action, String entityType, UUID entityId,
                             String summary, String oldValues, String newValues) {
        save(newLog(action, entityType, entityId, summary, oldValues, newValues));
    }

    // -----------------------------------------------------------------
    // Internals
    // -----------------------------------------------------------------

    private AuditLog newLog(String action, String entityType, UUID entityId,
                            String summary, String oldValues, String newValues) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setSummary(truncate(summary, 500));
        log.setOldValues(oldValues);
        log.setNewValues(newValues);
        log.setActorUsername(currentUsername());
        populateRequestInfo(log);
        return log;
    }

    private void save(AuditLog log) {
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Audit must never break the caller. Log to stderr and move on.
            System.err.println("[audit] failed to persist audit entry: " + e.getMessage());
        }
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        String name = auth.getName();
        return (name == null || name.isBlank() || "anonymousUser".equals(name)) ? null : name;
    }

    private void populateRequestInfo(AuditLog log) {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return;

            HttpServletRequest req = attrs.getRequest();
            log.setIpAddress(clientIp(req));

            String ua = req.getHeader("User-Agent");
            if (ua != null) {
                log.setUserAgent(truncate(ua, 255));
            }
        } catch (Exception ignored) {
            // No web context (scheduled job, test, etc.) - leave IP/UA null.
        }
    }

    private String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma > 0 ? xff.substring(0, comma) : xff).trim();
        }
        String realIp = req.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return req.getRemoteAddr();
    }

    private String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }
}