package com.kemper.insurance.model.entity;

import com.kemper.insurance.util.Constants;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the AuditLog entity.
 *
 * LEGACY: JUnit 4 + manually written getters/setters (no Lombok).
 */
public class AuditLogTest {

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    @Test
    public void noArgConstructor_LeavesTimestampUnset() {
        assertNull(new AuditLog().getTimestamp());
    }

    @Test
    public void allArgConstructor_SetsFieldsAndStampsTimestamp() {
        AuditLog log = new AuditLog(Constants.ENTITY_POLICY, 1L, Constants.AUDIT_ACTION_CREATE,
            "j.martinez@kemper.com", "Policy created: KP-000001");

        assertEquals("Policy", log.getEntityType());
        assertEquals(Long.valueOf(1L), log.getEntityId());
        assertEquals("CREATE", log.getAction());
        assertEquals("j.martinez@kemper.com", log.getPerformedBy());
        assertEquals("Policy created: KP-000001", log.getDetails());
        assertNotNull(log.getTimestamp());
    }

    // --------------------------------------------------------
    // Lifecycle callback
    // --------------------------------------------------------

    @Test
    public void onCreate_StampsTimestampWhenMissing() {
        AuditLog log = new AuditLog();

        log.onCreate();

        assertNotNull(log.getTimestamp());
    }

    @Test
    public void onCreate_KeepsExistingTimestamp() {
        AuditLog log = new AuditLog();
        LocalDateTime explicit = LocalDateTime.of(2024, 1, 1, 12, 0);
        log.setTimestamp(explicit);

        log.onCreate();

        assertEquals(explicit, log.getTimestamp());
    }

    // --------------------------------------------------------
    // Accessors
    // --------------------------------------------------------

    @Test
    public void setters_MutateAllFields() {
        AuditLog log = new AuditLog();
        LocalDateTime timestamp = LocalDateTime.of(2024, 3, 9, 10, 15);

        log.setId(11L);
        log.setEntityType(Constants.ENTITY_CLAIM);
        log.setEntityId(5L);
        log.setAction(Constants.AUDIT_ACTION_STATUS_CHANGE);
        log.setPerformedBy("d.chen@kemper.com");
        log.setTimestamp(timestamp);
        log.setDetails("Status: OPEN -> IN_REVIEW");
        log.setIpAddress("10.0.0.1");

        assertEquals(Long.valueOf(11L), log.getId());
        assertEquals("Claim", log.getEntityType());
        assertEquals(Long.valueOf(5L), log.getEntityId());
        assertEquals("STATUS_CHANGE", log.getAction());
        assertEquals("d.chen@kemper.com", log.getPerformedBy());
        assertEquals(timestamp, log.getTimestamp());
        assertEquals("Status: OPEN -> IN_REVIEW", log.getDetails());
        assertEquals("10.0.0.1", log.getIpAddress());
    }

    // --------------------------------------------------------
    // toString
    // --------------------------------------------------------

    @Test
    public void toString_IncludesEntityTypeActionAndPerformer() {
        AuditLog log = new AuditLog(Constants.ENTITY_USER, 7L, Constants.AUDIT_ACTION_LOGIN,
            "admin@kemper.com", "Successful login");

        String rendered = log.toString();

        assertTrue(rendered.contains("User"));
        assertTrue(rendered.contains("LOGIN"));
        assertTrue(rendered.contains("admin@kemper.com"));
    }
}
