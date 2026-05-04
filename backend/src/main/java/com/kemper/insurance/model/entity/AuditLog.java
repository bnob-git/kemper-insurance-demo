package com.kemper.insurance.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * AuditLog entity for tracking state changes across the application.
 *
 * LEGACY NOTE: javax.persistence — migrate to jakarta.persistence for Spring Boot 3.x.
 * LEGACY NOTE: Written to directly in service layer.
 * Migration suggestion: Replace with Spring Data Envers or a proper audit framework.
 */
@Entity
@Table(name = "audit_logs",
       indexes = {
           @Index(name = "idx_audit_entity", columnList = "entity_type, entity_id"),
           @Index(name = "idx_audit_performer", columnList = "performed_by"),
           @Index(name = "idx_audit_timestamp", columnList = "timestamp")
       })
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The type of the entity that was changed (e.g., "Policy", "Claim", "User").
     */
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    /**
     * The database ID of the entity that was changed.
     */
    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    /**
     * The action performed: CREATE, UPDATE, DELETE, STATUS_CHANGE, LOGIN, LOGOUT, etc.
     */
    @Column(name = "action", nullable = false, length = 50)
    private String action;

    /**
     * Email or username of the user who performed the action.
     */
    @Column(name = "performed_by", nullable = false, length = 150)
    private String performedBy;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    /**
     * JSON or plain-text details of what changed (before/after values, etc.).
     * LEGACY: Stored as plain text string rather than using a proper JSON column type.
     */
    @Column(name = "details", length = 4000)
    private String details;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    // --------------------------------------------------------
    // Lifecycle callbacks
    // --------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    public AuditLog() {}

    public AuditLog(String entityType, Long entityId, String action, String performedBy, String details) {
        this.entityType  = entityType;
        this.entityId    = entityId;
        this.action      = action;
        this.performedBy = performedBy;
        this.details     = details;
        this.timestamp   = LocalDateTime.now();
    }

    // --------------------------------------------------------
    // LEGACY: Manual getters/setters (no Lombok)
    // --------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    @Override
    public String toString() {
        return "AuditLog{id=" + id + ", entityType='" + entityType + "', action='" + action
               + "', performedBy='" + performedBy + "', timestamp=" + timestamp + "}";
    }
}
