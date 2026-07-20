package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link AuditLog} entity — constructor, lifecycle callback
 * and accessors.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class AuditLogTest {

    @Test
    public void fullConstructor_SetsFieldsAndTimestamp() {
        AuditLog log = new AuditLog("User", 3L, "LOGIN", "a@b.com", "Successful login");

        assertEquals("User", log.getEntityType());
        assertEquals(Long.valueOf(3L), log.getEntityId());
        assertEquals("LOGIN", log.getAction());
        assertEquals("a@b.com", log.getPerformedBy());
        assertEquals("Successful login", log.getDetails());
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_SetsTimestampOnlyWhenNull() {
        AuditLog log = new AuditLog();
        log.onCreate();
        assertNotNull(log.getTimestamp());

        LocalDateTime fixed = LocalDateTime.of(2023, 1, 1, 0, 0);
        AuditLog preset = new AuditLog();
        preset.setTimestamp(fixed);
        preset.onCreate();
        assertEquals(fixed, preset.getTimestamp());
    }

    @Test
    public void settersAndGetters_RoundTrip() {
        AuditLog log = new AuditLog();
        log.setId(1L);
        log.setIpAddress("10.0.0.1");
        assertEquals(Long.valueOf(1L), log.getId());
        assertEquals("10.0.0.1", log.getIpAddress());
    }

    @Test
    public void toString_ContainsActionAndPerformer() {
        AuditLog log = new AuditLog("User", 3L, "LOGOUT", "a@b.com", "bye");
        String s = log.toString();
        assertTrue(s.contains("LOGOUT"));
        assertTrue(s.contains("a@b.com"));
    }
}
