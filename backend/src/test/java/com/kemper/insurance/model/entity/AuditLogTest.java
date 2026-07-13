package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link AuditLog}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class AuditLogTest {

    @Test
    public void defaultConstructor_LeavesFieldsNull() {
        AuditLog log = new AuditLog();
        assertNull(log.getId());
        assertNull(log.getEntityType());
        assertNull(log.getEntityId());
        assertNull(log.getAction());
        assertNull(log.getPerformedBy());
        assertNull(log.getTimestamp());
        assertNull(log.getDetails());
        assertNull(log.getIpAddress());
    }

    @Test
    public void allArgsConstructor_AssignsFieldsAndSetsTimestamp() {
        AuditLog log = new AuditLog(
            "Policy", 1L, "CREATE", "admin@kemper.com", "Created KP-000001");

        assertEquals("Policy",             log.getEntityType());
        assertEquals(Long.valueOf(1L),     log.getEntityId());
        assertEquals("CREATE",             log.getAction());
        assertEquals("admin@kemper.com",   log.getPerformedBy());
        assertEquals("Created KP-000001",  log.getDetails());
        assertNotNull("Constructor must set timestamp", log.getTimestamp());
    }

    @Test
    public void onCreate_DefaultsMissingTimestamp() {
        AuditLog log = new AuditLog();

        ReflectionTestUtils.invokeMethod(log, "onCreate");

        assertNotNull(log.getTimestamp());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 0, 0);
        AuditLog log = new AuditLog();

        log.setId(42L);
        log.setEntityType("Claim");
        log.setEntityId(7L);
        log.setAction("UPDATE");
        log.setPerformedBy("agent@kemper.com");
        log.setTimestamp(now);
        log.setDetails("status: OPEN → IN_REVIEW");
        log.setIpAddress("192.168.1.1");

        assertEquals(Long.valueOf(42L),         log.getId());
        assertEquals("Claim",                   log.getEntityType());
        assertEquals(Long.valueOf(7L),          log.getEntityId());
        assertEquals("UPDATE",                  log.getAction());
        assertEquals("agent@kemper.com",        log.getPerformedBy());
        assertEquals(now,                       log.getTimestamp());
        assertEquals("status: OPEN → IN_REVIEW", log.getDetails());
        assertEquals("192.168.1.1",             log.getIpAddress());
    }

    @Test
    public void toString_IncludesKeyFields() {
        AuditLog log = new AuditLog("Policy", 1L, "CREATE", "admin@kemper.com", "x");
        log.setId(99L);
        String s = log.toString();
        assertTrue(s.contains("99"));
        assertTrue(s.contains("Policy"));
        assertTrue(s.contains("CREATE"));
        assertTrue(s.contains("admin@kemper.com"));
    }
}
