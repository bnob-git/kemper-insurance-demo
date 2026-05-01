package com.kemper.insurance.repository;

import com.kemper.insurance.model.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA repository for AuditLog entities.
 *
 * LEGACY NOTE: Spring Data JPA 2.7.x.
 * Migration: Spring Data JPA 3.x (Spring Boot 3.x) — also consider
 * replacing with Spring Data Envers for proper entity change tracking.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Find all audit log entries for a specific entity type and ID.
     * E.g., findByEntityTypeAndEntityId("Policy", 42L)
     */
    List<AuditLog> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, Long entityId);

    /**
     * Find recent actions performed by a specific user.
     */
    List<AuditLog> findByPerformedByOrderByTimestampDesc(String performedBy, Pageable pageable);

    /**
     * Find all audit logs within a time window.
     */
    List<AuditLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime start, LocalDateTime end);

    /**
     * Find all audit logs for a specific action type.
     */
    List<AuditLog> findByAction(String action);

    /**
     * Paginated view of the full audit trail, newest first.
     */
    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    /**
     * LEGACY: JPQL query for recent login activity.
     */
    @Query("SELECT a FROM AuditLog a WHERE a.action = 'LOGIN' AND a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<AuditLog> findRecentLogins(@Param("since") LocalDateTime since);
}
