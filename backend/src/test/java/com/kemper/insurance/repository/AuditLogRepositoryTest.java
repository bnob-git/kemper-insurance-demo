package com.kemper.insurance.repository;

import com.kemper.insurance.config.DatabaseConfig;
import com.kemper.insurance.model.entity.AuditLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Integration tests for AuditLogRepository using an in-memory H2 database.
 *
 * LEGACY: JUnit 4 Spring runner + explicit @ContextConfiguration, mirroring
 * PolicyRepositoryTest. Migration: @DataJpaTest on JUnit 5.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {DatabaseConfig.class})
@TestPropertySource(properties = {
    "db.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "db.driver=org.h2.Driver",
    "db.username=sa",
    "db.password=",
    "hibernate.hbm2ddl.auto=create-drop",
    "hibernate.show_sql=false",
    "hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@Transactional
public class AuditLogRepositoryTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2024, 4, 1, 12, 0);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Before
    public void setUp() {
        save("Policy", 1L, "CREATE", "agent@kemper.com", BASE);
        save("Policy", 1L, "UPDATE", "agent@kemper.com", BASE.plusHours(1));
        save("Policy", 2L, "CREATE", "admin@kemper.com", BASE.plusHours(2));
        save("User", 5L, "LOGIN", "customer@kemper.com", BASE.plusHours(3));
    }

    // --------------------------------------------------------
    // Save
    // --------------------------------------------------------

    @Test
    public void save_NewAuditLog_AssignsIdAndTimestamp() {
        AuditLog log = new AuditLog("Claim", 3L, "CREATE", "agent@kemper.com", "details");

        AuditLog saved = auditLogRepository.save(log);

        assertNotNull(saved.getId());
        assertNotNull("@PrePersist populates timestamp", saved.getTimestamp());
    }

    // --------------------------------------------------------
    // Entity-scoped trail
    // --------------------------------------------------------

    @Test
    public void findByEntityTypeAndEntityId_ReturnsNewestFirst() {
        List<AuditLog> trail =
            auditLogRepository.findByEntityTypeAndEntityIdOrderByTimestampDesc("Policy", 1L);

        assertEquals(2, trail.size());
        assertEquals("UPDATE", trail.get(0).getAction());
        assertEquals("CREATE", trail.get(1).getAction());
    }

    @Test
    public void findByEntityTypeAndEntityId_WhenNoMatches_ReturnsEmptyList() {
        assertTrue(auditLogRepository
            .findByEntityTypeAndEntityIdOrderByTimestampDesc("Policy", 999L)
            .isEmpty());
    }

    // --------------------------------------------------------
    // Actor-scoped trail
    // --------------------------------------------------------

    @Test
    public void findByPerformedBy_ReturnsNewestFirstAndHonoursPageSize() {
        List<AuditLog> logs = auditLogRepository.findByPerformedByOrderByTimestampDesc(
            "agent@kemper.com", PageRequest.of(0, 1));

        assertEquals(1, logs.size());
        assertEquals("UPDATE", logs.get(0).getAction());
    }

    @Test
    public void findByPerformedBy_WhenUnknownActor_ReturnsEmptyList() {
        assertTrue(auditLogRepository.findByPerformedByOrderByTimestampDesc(
            "nobody@kemper.com", PageRequest.of(0, 10)).isEmpty());
    }

    // --------------------------------------------------------
    // Action and time-window queries
    // --------------------------------------------------------

    @Test
    public void findByAction_ReturnsOnlyMatchingAction() {
        List<AuditLog> creates = auditLogRepository.findByAction("CREATE");

        assertEquals(2, creates.size());
        creates.forEach(l -> assertEquals("CREATE", l.getAction()));
    }

    @Test
    public void findByTimestampBetween_IsInclusiveAndOrderedDesc() {
        List<AuditLog> logs = auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(
            BASE, BASE.plusHours(2));

        assertEquals(3, logs.size());
        assertEquals(BASE.plusHours(2), logs.get(0).getTimestamp());
        assertEquals(BASE, logs.get(2).getTimestamp());
    }

    @Test
    public void findByTimestampBetween_OutsideWindow_ReturnsEmptyList() {
        assertTrue(auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(
            BASE.plusDays(1), BASE.plusDays(2)).isEmpty());
    }

    @Test
    public void findRecentLogins_ReturnsOnlyLoginActionsSinceCutoff() {
        save("User", 6L, "LOGIN", "old@kemper.com", BASE.minusDays(10));

        List<AuditLog> logins = auditLogRepository.findRecentLogins(BASE);

        assertEquals(1, logins.size());
        assertEquals("customer@kemper.com", logins.get(0).getPerformedBy());
    }

    // --------------------------------------------------------
    // Pagination over full trail
    // --------------------------------------------------------

    @Test
    public void findAllByOrderByTimestampDesc_PaginatesNewestFirst() {
        Page<AuditLog> page = auditLogRepository.findAllByOrderByTimestampDesc(
            PageRequest.of(0, 2));

        assertEquals(2, page.getContent().size());
        assertEquals(4L, page.getTotalElements());
        assertEquals(BASE.plusHours(3), page.getContent().get(0).getTimestamp());
        assertEquals(BASE.plusHours(2), page.getContent().get(1).getTimestamp());
    }

    private void save(String entityType, Long entityId, String action,
                      String performedBy, LocalDateTime timestamp) {
        AuditLog log = new AuditLog(entityType, entityId, action, performedBy, "details");
        log.setTimestamp(timestamp);
        auditLogRepository.save(log);
    }
}
