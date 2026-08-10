package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the AuditLog entity.
 */
public class AuditLogTest {

    @Test
    public void defaultConstructor_LeavesTimestampUnset() {
        assertNull(new AuditLog().getTimestamp());
    }

    @Test
    public void convenienceConstructor_SetsFieldsAndTimestamp() {
        AuditLog log = new AuditLog("Policy", 1L, "CREATE", "admin@kemper.com", "Created KP-000001");

        assertEquals("Policy", log.getEntityType());
        assertEquals(Long.valueOf(1L), log.getEntityId());
        assertEquals("CREATE", log.getAction());
        assertEquals("admin@kemper.com", log.getPerformedBy());
        assertEquals("Created KP-000001", log.getDetails());
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_WhenTimestampMissing_SetsTimestamp() {
        AuditLog log = new AuditLog();

        ReflectionTestUtils.invokeMethod(log, "onCreate");

        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_WhenTimestampPresent_LeavesItUnchanged() {
        LocalDateTime original = LocalDateTime.of(2023, 1, 1, 0, 0);
        AuditLog log = new AuditLog();
        log.setTimestamp(original);

        ReflectionTestUtils.invokeMethod(log, "onCreate");

        assertEquals(original, log.getTimestamp());
    }

    @Test
    public void setters_UpdateOptionalFields() {
        AuditLog log = new AuditLog();
        log.setId(7L);
        log.setIpAddress("10.0.0.1");

        assertEquals(Long.valueOf(7L), log.getId());
        assertEquals("10.0.0.1", log.getIpAddress());
    }

    @Test
    public void toString_IncludesActionAndPerformer() {
        AuditLog log = new AuditLog("Claim", 2L, "UPDATE", "agent@kemper.com", "Status changed");

        String rendered = log.toString();

        assertTrue(rendered.contains("Claim"));
        assertTrue(rendered.contains("UPDATE"));
        assertTrue(rendered.contains("agent@kemper.com"));
    }
}
