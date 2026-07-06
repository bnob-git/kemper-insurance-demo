package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link AuditLog} entity.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class AuditLogTest {

    @Test
    public void fullConstructor_SetsFieldsAndTimestamp() {
        AuditLog log = new AuditLog("Policy", 42L, "CREATE", "admin@kemper.com", "Policy created");

        assertEquals("Policy", log.getEntityType());
        assertEquals(Long.valueOf(42L), log.getEntityId());
        assertEquals("CREATE", log.getAction());
        assertEquals("admin@kemper.com", log.getPerformedBy());
        assertEquals("Policy created", log.getDetails());
        // Constructor eagerly sets a timestamp
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void gettersAndSetters_RoundTrip() {
        AuditLog log = new AuditLog();
        LocalDateTime now = LocalDateTime.now();
        log.setId(1L);
        log.setEntityType("Claim");
        log.setEntityId(5L);
        log.setAction("UPDATE");
        log.setPerformedBy("agent@kemper.com");
        log.setTimestamp(now);
        log.setDetails("details");
        log.setIpAddress("127.0.0.1");

        assertEquals(Long.valueOf(1L), log.getId());
        assertEquals("Claim", log.getEntityType());
        assertEquals(Long.valueOf(5L), log.getEntityId());
        assertEquals("UPDATE", log.getAction());
        assertEquals("agent@kemper.com", log.getPerformedBy());
        assertEquals(now, log.getTimestamp());
        assertEquals("details", log.getDetails());
        assertEquals("127.0.0.1", log.getIpAddress());
    }

    @Test
    public void toString_ContainsActionAndPerformer() {
        AuditLog log = new AuditLog("User", 3L, "LOGIN", "sarah@email.com", "Login");
        String s = log.toString();
        assertTrue(s.contains("LOGIN"));
        assertTrue(s.contains("sarah@email.com"));
    }
}
