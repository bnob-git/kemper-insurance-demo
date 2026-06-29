package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AuditLogEntityTest {

    @Test
    public void defaultConstructor_CreatesInstance() {
        AuditLog log = new AuditLog();

        assertNotNull(log);
    }

    @Test
    public void parameterizedConstructor_SetsAllFields() {
        AuditLog log = new AuditLog("Policy", 42L, "CREATE", "admin@kemper.com", "Policy created");

        assertEquals("Policy", log.getEntityType());
        assertEquals(Long.valueOf(42L), log.getEntityId());
        assertEquals("CREATE", log.getAction());
        assertEquals("admin@kemper.com", log.getPerformedBy());
        assertEquals("Policy created", log.getDetails());
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_SetsTimestampIfNull() {
        AuditLog log = new AuditLog();
        log.onCreate();

        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_DoesNotOverrideExistingTimestamp() {
        AuditLog log = new AuditLog();
        LocalDateTime existingTime = LocalDateTime.of(2024, 1, 1, 12, 0);
        log.setTimestamp(existingTime);

        log.onCreate();

        assertEquals(existingTime, log.getTimestamp());
    }

    @Test
    public void settersAndGetters_WorkCorrectly() {
        AuditLog log = new AuditLog();
        log.setId(1L);
        log.setEntityType("Claim");
        log.setEntityId(5L);
        log.setAction("UPDATE");
        log.setPerformedBy("agent@kemper.com");
        log.setDetails("Status changed to IN_REVIEW");
        log.setIpAddress("192.168.1.1");
        LocalDateTime now = LocalDateTime.now();
        log.setTimestamp(now);

        assertEquals(Long.valueOf(1L), log.getId());
        assertEquals("Claim", log.getEntityType());
        assertEquals(Long.valueOf(5L), log.getEntityId());
        assertEquals("UPDATE", log.getAction());
        assertEquals("agent@kemper.com", log.getPerformedBy());
        assertEquals("Status changed to IN_REVIEW", log.getDetails());
        assertEquals("192.168.1.1", log.getIpAddress());
        assertEquals(now, log.getTimestamp());
    }

    @Test
    public void toString_ContainsKeyFields() {
        AuditLog log = new AuditLog("User", 3L, "LOGIN", "admin@kemper.com", "Successful login");
        log.setId(1L);

        String result = log.toString();

        assertTrue(result.contains("User"));
        assertTrue(result.contains("LOGIN"));
        assertTrue(result.contains("admin@kemper.com"));
    }
}
