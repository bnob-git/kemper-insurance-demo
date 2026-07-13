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
import static org.junit.Assert.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = DatabaseConfig.class)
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

    @Autowired
    private AuditLogRepository auditLogRepository;

    private LocalDateTime baseTime;

    @Before
    public void setUp() {
        baseTime = LocalDateTime.of(2026, 7, 13, 10, 0);
        saveLog("Policy", 1L, "CREATE", "agent@test.com", baseTime);
        saveLog("Policy", 1L, "UPDATE", "agent@test.com", baseTime.plusMinutes(10));
        saveLog("User", 2L, "LOGIN", "customer@test.com", baseTime.plusMinutes(20));
        saveLog("User", 3L, "LOGIN", "agent@test.com", baseTime.plusMinutes(30));
    }

    @Test
    public void findByEntityTypeAndEntityId_OrdersNewestFirst() {
        List<AuditLog> logs =
            auditLogRepository.findByEntityTypeAndEntityIdOrderByTimestampDesc("Policy", 1L);

        assertEquals(2, logs.size());
        assertEquals("UPDATE", logs.get(0).getAction());
        assertEquals("CREATE", logs.get(1).getAction());
    }

    @Test
    public void findByPerformedBy_RespectsLimitAndOrdering() {
        List<AuditLog> logs = auditLogRepository.findByPerformedByOrderByTimestampDesc(
            "agent@test.com", PageRequest.of(0, 2));

        assertEquals(2, logs.size());
        assertTrue(logs.get(0).getTimestamp().isAfter(logs.get(1).getTimestamp()));
    }

    @Test
    public void findByTimestampBetween_ReturnsWindowInDescendingOrder() {
        List<AuditLog> logs = auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(
            baseTime.plusMinutes(5), baseTime.plusMinutes(25));

        assertEquals(2, logs.size());
        assertEquals("LOGIN", logs.get(0).getAction());
        assertEquals("UPDATE", logs.get(1).getAction());
    }

    @Test
    public void findByAction_ReturnsOnlyMatchingAction() {
        List<AuditLog> logs = auditLogRepository.findByAction("LOGIN");

        assertEquals(2, logs.size());
        assertTrue(logs.stream().allMatch(log -> "LOGIN".equals(log.getAction())));
    }

    @Test
    public void findAllByOrderByTimestampDesc_ReturnsPagedAuditTrail() {
        Page<AuditLog> page =
            auditLogRepository.findAllByOrderByTimestampDesc(PageRequest.of(0, 2));

        assertEquals(4, page.getTotalElements());
        assertEquals(2, page.getContent().size());
        assertEquals(baseTime.plusMinutes(30), page.getContent().get(0).getTimestamp());
    }

    @Test
    public void findRecentLogins_FiltersActionAndTimestamp() {
        List<AuditLog> logs =
            auditLogRepository.findRecentLogins(baseTime.plusMinutes(25));

        assertEquals(1, logs.size());
        assertEquals(Long.valueOf(3L), logs.get(0).getEntityId());
    }

    private void saveLog(String entityType, Long entityId, String action,
                         String performedBy, LocalDateTime timestamp) {
        AuditLog log = new AuditLog(entityType, entityId, action, performedBy, action + " details");
        log.setTimestamp(timestamp);
        auditLogRepository.save(log);
    }
}
