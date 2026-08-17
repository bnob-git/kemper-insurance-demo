package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for entity behaviour that is not a plain accessor:
 * JPA lifecycle callbacks, derived values and toString output.
 *
 * LEGACY: audit timestamps are set in @PrePersist/@PreUpdate methods rather than
 * by Spring Data JPA auditing, so they are invoked reflectively here.
 * Migration: @EnableJpaAuditing + @CreatedDate/@LastModifiedDate.
 */
public class EntityLifecycleTest {

    private User holder() {
        User user = new User("holder@kemper.com", "hashed", "Hank", "Holder", User.Role.CUSTOMER);
        user.setId(3L);
        return user;
    }

    private Policy policy(LocalDate expiration) {
        Policy policy = new Policy("KP-000045", holder(), Policy.CoverageType.HOME,
                                   LocalDate.of(2024, 1, 1), expiration,
                                   new BigDecimal("120.00"), new BigDecimal("500.00"));
        policy.setId(45L);
        return policy;
    }

    // --------------------------------------------------------
    // User
    // --------------------------------------------------------

    @Test
    public void testUserDefaultsToActive() {
        assertTrue(holder().isActive());
    }

    @Test
    public void testUserFullNameConcatenatesNames() {
        assertEquals("Hank Holder", holder().getFullName());
    }

    @Test
    public void testUserPrePersistSetsTimestamps() {
        User user = holder();
        assertNull(user.getCreatedAt());

        ReflectionTestUtils.invokeMethod(user, "onCreate");

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void testUserPreUpdateOnlyTouchesUpdatedAt() {
        User user = holder();
        LocalDateTime created = LocalDateTime.of(2024, 1, 1, 0, 0);
        user.setCreatedAt(created);
        user.setUpdatedAt(created);

        ReflectionTestUtils.invokeMethod(user, "onUpdate");

        assertEquals(created, user.getCreatedAt());
        assertTrue(user.getUpdatedAt().isAfter(created));
    }

    // --------------------------------------------------------
    // Policy
    // --------------------------------------------------------

    @Test
    public void testPolicyConstructorPopulatesCoreFields() {
        Policy policy = policy(LocalDate.of(2024, 12, 31));

        assertEquals("KP-000045", policy.getPolicyNumber());
        assertEquals(Policy.CoverageType.HOME, policy.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), policy.getEffectiveDate());
        assertEquals(new BigDecimal("120.00"), policy.getPremium());
        assertEquals(new BigDecimal("500.00"), policy.getDeductible());
        assertEquals("holder@kemper.com", policy.getPolicyHolder().getEmail());
        assertNotNull(policy.getClaims());
        assertTrue(policy.getClaims().isEmpty());
    }

    @Test
    public void testPolicyIsExpiredForPastExpirationDate() {
        assertTrue(policy(LocalDate.now().minusDays(1)).isExpired());
    }

    @Test
    public void testPolicyIsNotExpiredForFutureExpirationDate() {
        assertFalse(policy(LocalDate.now().plusDays(1)).isExpired());
    }

    @Test
    public void testPolicyIsNotExpiredOnExpirationDayItself() {
        assertFalse(policy(LocalDate.now()).isExpired());
    }

    @Test
    public void testPolicyPrePersistAndPreUpdateTimestamps() {
        Policy policy = policy(LocalDate.now().plusYears(1));

        ReflectionTestUtils.invokeMethod(policy, "onCreate");
        LocalDateTime created = policy.getCreatedAt();
        assertNotNull(created);
        assertNotNull(policy.getUpdatedAt());

        ReflectionTestUtils.invokeMethod(policy, "onUpdate");
        assertEquals(created, policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void testPolicyToStringIncludesIdentifiers() {
        Policy policy = policy(LocalDate.now().plusYears(1));
        policy.setStatus(Policy.PolicyStatus.PENDING);

        String text = policy.toString();

        assertTrue(text.contains("id=45"));
        assertTrue(text.contains("KP-000045"));
        assertTrue(text.contains("HOME"));
        assertTrue(text.contains("PENDING"));
    }

    // --------------------------------------------------------
    // Claim
    // --------------------------------------------------------

    @Test
    public void testClaimDefaultsToOpenAndReportedToday() {
        Claim claim = new Claim("CL-000012", policy(LocalDate.now().plusYears(1)), "Hank Holder",
                                LocalDate.now().minusDays(2), "Kitchen fire");

        assertEquals(Claim.ClaimStatus.OPEN, claim.getStatus());
        assertEquals(LocalDate.now(), claim.getReportedDate());
        assertNull(claim.getSettledAmount());
    }

    @Test
    public void testClaimPrePersistBackfillsReportedDate() {
        Claim claim = new Claim();
        claim.setClaimNumber("CL-000013");

        ReflectionTestUtils.invokeMethod(claim, "onCreate");

        assertEquals(LocalDate.now(), claim.getReportedDate());
        assertNotNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
    }

    @Test
    public void testClaimPrePersistKeepsExistingReportedDate() {
        Claim claim = new Claim();
        claim.setReportedDate(LocalDate.of(2024, 2, 2));

        ReflectionTestUtils.invokeMethod(claim, "onCreate");

        assertEquals(LocalDate.of(2024, 2, 2), claim.getReportedDate());
    }

    @Test
    public void testClaimPreUpdateSetsUpdatedAt() {
        Claim claim = new Claim();

        ReflectionTestUtils.invokeMethod(claim, "onUpdate");

        assertNotNull(claim.getUpdatedAt());
    }

    @Test
    public void testClaimToStringIncludesIdentifiers() {
        Claim claim = new Claim("CL-000012", policy(LocalDate.now().plusYears(1)), "Hank Holder",
                                LocalDate.now(), "Kitchen fire");
        claim.setId(12L);

        String text = claim.toString();

        assertTrue(text.contains("id=12"));
        assertTrue(text.contains("CL-000012"));
        assertTrue(text.contains("OPEN"));
    }

    // --------------------------------------------------------
    // AuditLog
    // --------------------------------------------------------

    @Test
    public void testAuditLogConstructorSetsTimestampAndFields() {
        AuditLog log = new AuditLog("Policy", 45L, "CREATE", "admin@kemper.com", "created policy");

        assertEquals("Policy", log.getEntityType());
        assertEquals(Long.valueOf(45L), log.getEntityId());
        assertEquals("CREATE", log.getAction());
        assertEquals("admin@kemper.com", log.getPerformedBy());
        assertEquals("created policy", log.getDetails());
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void testAuditLogPrePersistBackfillsMissingTimestamp() {
        AuditLog log = new AuditLog();
        assertNull(log.getTimestamp());

        ReflectionTestUtils.invokeMethod(log, "onCreate");

        assertNotNull(log.getTimestamp());
    }

    @Test
    public void testAuditLogPrePersistKeepsExistingTimestamp() {
        AuditLog log = new AuditLog();
        LocalDateTime original = LocalDateTime.of(2024, 1, 1, 12, 0);
        log.setTimestamp(original);

        ReflectionTestUtils.invokeMethod(log, "onCreate");

        assertEquals(original, log.getTimestamp());
    }

    @Test
    public void testAuditLogToStringIncludesActionAndActor() {
        AuditLog log = new AuditLog("Claim", 12L, "STATUS_CHANGE", "agent@kemper.com", "OPEN -> SETTLED");
        log.setId(5L);
        log.setIpAddress("10.0.0.1");

        String text = log.toString();

        assertTrue(text.contains("id=5"));
        assertTrue(text.contains("Claim"));
        assertTrue(text.contains("STATUS_CHANGE"));
        assertTrue(text.contains("agent@kemper.com"));
        assertEquals("10.0.0.1", log.getIpAddress());
    }
}
