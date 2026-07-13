package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link Policy}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class PolicyTest {

    @Test
    public void defaultConstructor_DefaultsStatusToPending() {
        Policy policy = new Policy();
        assertNull(policy.getId());
        assertNull(policy.getPolicyNumber());
        assertNull(policy.getPolicyHolder());
        assertEquals(Policy.PolicyStatus.PENDING, policy.getStatus());
        assertNotNull(policy.getClaims());
        assertTrue(policy.getClaims().isEmpty());
    }

    @Test
    public void allArgsConstructor_AssignsFields() {
        User holder = new User();
        Policy policy = new Policy(
            "KP-000123",
            holder,
            Policy.CoverageType.AUTO,
            LocalDate.of(2024, 1, 1),
            LocalDate.of(2025, 1, 1),
            new BigDecimal("100.00"),
            new BigDecimal("500.00")
        );

        assertEquals("KP-000123",                policy.getPolicyNumber());
        assertEquals(holder,                     policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.AUTO,   policy.getCoverageType());
        assertEquals(LocalDate.of(2024,1,1),     policy.getEffectiveDate());
        assertEquals(LocalDate.of(2025,1,1),     policy.getExpirationDate());
        assertEquals(new BigDecimal("100.00"),   policy.getPremium());
        assertEquals(new BigDecimal("500.00"),   policy.getDeductible());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LocalDateTime now = LocalDateTime.of(2024, 6, 1, 0, 0);
        Policy policy = new Policy();

        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(new User());
        policy.setCoverageType(Policy.CoverageType.LIFE);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2030, 1, 1));
        policy.setPremium(new BigDecimal("200.00"));
        policy.setDeductible(new BigDecimal("1000.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("500000.00"));
        policy.setNotes("notes");
        policy.setCreatedAt(now);
        policy.setUpdatedAt(now);
        policy.setClaims(new ArrayList<>());

        assertEquals(Long.valueOf(1L),           policy.getId());
        assertEquals("KP-000001",                policy.getPolicyNumber());
        assertNotNull(policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.LIFE,   policy.getCoverageType());
        assertEquals(LocalDate.of(2024,1,1),     policy.getEffectiveDate());
        assertEquals(LocalDate.of(2030,1,1),     policy.getExpirationDate());
        assertEquals(new BigDecimal("200.00"),   policy.getPremium());
        assertEquals(new BigDecimal("1000.00"),  policy.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, policy.getStatus());
        assertEquals(new BigDecimal("500000.00"),policy.getCoverageAmount());
        assertEquals("notes",                    policy.getNotes());
        assertEquals(now, policy.getCreatedAt());
        assertEquals(now, policy.getUpdatedAt());
        assertEquals(Collections.emptyList(),    policy.getClaims());
    }

    @Test
    public void isExpired_PastExpiration_ReturnsTrue() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().minusDays(1));
        assertTrue(policy.isExpired());
    }

    @Test
    public void isExpired_FutureExpiration_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().plusDays(1));
        assertFalse(policy.isExpired());
    }

    @Test
    public void isExpired_TodaysExpiration_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now());
        assertFalse(policy.isExpired());
    }

    @Test
    public void coverageTypeEnum_HasAllExpectedValues() {
        Policy.CoverageType[] values = Policy.CoverageType.values();
        assertEquals(4, values.length);
        assertEquals(Policy.CoverageType.AUTO,       Policy.CoverageType.valueOf("AUTO"));
        assertEquals(Policy.CoverageType.HOME,       Policy.CoverageType.valueOf("HOME"));
        assertEquals(Policy.CoverageType.LIFE,       Policy.CoverageType.valueOf("LIFE"));
        assertEquals(Policy.CoverageType.COMMERCIAL, Policy.CoverageType.valueOf("COMMERCIAL"));
    }

    @Test
    public void policyStatusEnum_HasAllExpectedValues() {
        Policy.PolicyStatus[] values = Policy.PolicyStatus.values();
        assertEquals(4, values.length);
        assertEquals(Policy.PolicyStatus.ACTIVE,    Policy.PolicyStatus.valueOf("ACTIVE"));
        assertEquals(Policy.PolicyStatus.PENDING,   Policy.PolicyStatus.valueOf("PENDING"));
        assertEquals(Policy.PolicyStatus.CANCELLED, Policy.PolicyStatus.valueOf("CANCELLED"));
        assertEquals(Policy.PolicyStatus.EXPIRED,   Policy.PolicyStatus.valueOf("EXPIRED"));
    }

    @Test
    public void toString_IncludesIdAndPolicyNumber() {
        Policy policy = new Policy();
        policy.setId(42L);
        policy.setPolicyNumber("KP-000042");
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        String s = policy.toString();
        assertTrue(s.contains("42"));
        assertTrue(s.contains("KP-000042"));
        assertTrue(s.contains("AUTO"));
        assertTrue(s.contains("ACTIVE"));
    }

    @Test
    public void lifecycleCallbacks_SetCreationAndUpdateTimestamps() {
        Policy policy = new Policy();

        ReflectionTestUtils.invokeMethod(policy, "onCreate");
        ReflectionTestUtils.invokeMethod(policy, "onUpdate");

        assertNotNull(policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }
}
