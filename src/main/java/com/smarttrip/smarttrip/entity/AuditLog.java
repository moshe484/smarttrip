package com.smarttrip.smarttrip.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_occurred", columnList = "occurred_at"),
    @Index(name = "idx_audit_school_time", columnList = "actor_school_id,occurred_at")
})
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;
    @Column(name = "actor_id", updatable = false)
    private Long actorId;
    @Column(name = "actor_school_id", updatable = false)
    private Long actorSchoolId;
    @Column(name = "target_school_id", updatable = false)
    private Long targetSchoolId;
    @Column(name = "actor_role", length = 40, updatable = false)
    private String actorRole;
    @Column(nullable = false, length = 40, updatable = false)
    private String action;
    @Column(nullable = false, length = 10, updatable = false)
    private String method;
    @Column(nullable = false, length = 250, updatable = false)
    private String route;
    @Column(name = "http_status", nullable = false, updatable = false)
    private int httpStatus;
    @Column(nullable = false, length = 20, updatable = false)
    private String outcome;

    protected AuditLog() {}

    public AuditLog(Long actorId, Long actorSchoolId, Long targetSchoolId,
                    String actorRole, String action, String method, String route,
                    int httpStatus, String outcome) {
        this.occurredAt = Instant.now();
        this.actorId = actorId;
        this.actorSchoolId = actorSchoolId;
        this.targetSchoolId = targetSchoolId;
        this.actorRole = actorRole;
        this.action = action;
        this.method = method;
        this.route = route;
        this.httpStatus = httpStatus;
        this.outcome = outcome;
    }
}
