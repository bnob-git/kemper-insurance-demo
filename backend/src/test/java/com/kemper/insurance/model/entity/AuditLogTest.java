package com.kemper.insurance.model.entity;

import com.kemper.insurance.util.Constants;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the AuditLog entity.
 *
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class AuditLogTest {

    @Test
    public void allArgsConstructor_PopulatesFieldsAndTimestamp() {
        AuditLog log = new AuditLog(Constants.ENTITY_POLICY, 9L,
            Constants.AUDIT_ACTION_CREATE, "agent@kemper.com", "Policy created: KP-000009");

        assertEquals("Policy", log.getEntityType());
        assertEquals(Long.valueOf(9L), log.getEntityId());
        assertEquals("CREATE", log.getAction());
        assertEquals("agent@kemper.com", log.getPerformedBy());
        assertEquals("Policy created: KP-000009", log.getDetails());
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_WhenTimestampMissing_SetsTimestamp() {
        AuditLog log = new AuditLog();

        log.onCreate();

        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_WhenTimestampPresent_PreservesIt() {
        LocalDateTime original = LocalDateTime.of(2023, 5, 1, 12, 0);
        AuditLog log = new AuditLog();
        log.setTimestamp(original);

        log.onCreate();

        assertEquals(original, log.getTimestamp());
    }

    @Test
    public void setters_MutateAllFields() {
        AuditLog log = new AuditLog();
        log.setId(3L);
        log.setEntityType(Constants.ENTITY_CLAIM);
        log.setEntityId(11L);
        log.setAction(Constants.AUDIT_ACTION_STATUS_CHANGE);
        log.setPerformedBy("system");
        log.setDetails("Status: OPEN -> IN_REVIEW");
        log.setIpAddress("10.0.0.1");

        assertEquals(Long.valueOf(3L), log.getId());
        assertEquals("Claim", log.getEntityType());
        assertEquals(Long.valueOf(11L), log.getEntityId());
        assertEquals("STATUS_CHANGE", log.getAction());
        assertEquals("system", log.getPerformedBy());
        assertEquals("Status: OPEN -> IN_REVIEW", log.getDetails());
        assertEquals("10.0.0.1", log.getIpAddress());
    }

    @Test
    public void toString_ContainsAuditMetadata() {
        AuditLog log = new AuditLog(Constants.ENTITY_USER, 1L,
            Constants.AUDIT_ACTION_LOGIN, "admin@kemper.com", "Successful login");
        log.setId(8L);

        String printed = log.toString();

        assertTrue(printed.contains("User"));
        assertTrue(printed.contains("LOGIN"));
        assertTrue(printed.contains("admin@kemper.com"));
    }
}
