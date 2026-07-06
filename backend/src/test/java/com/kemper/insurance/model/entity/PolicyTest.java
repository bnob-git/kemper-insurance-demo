package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link Policy} entity.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class PolicyTest {

    @Test
    public void defaultStatus_IsPending() {
        assertEquals(Policy.PolicyStatus.PENDING, new Policy().getStatus());
    }

    @Test
    public void allArgsConstructor_SetsFields() {
        User holder = new User();
        Policy policy = new Policy("KP-000001", holder, Policy.CoverageType.HOME,
            LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1),
            new BigDecimal("200.00"), new BigDecimal("1000.00"));

        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(holder, policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.HOME, policy.getCoverageType());
        assertEquals(new BigDecimal("200.00"), policy.getPremium());
        assertEquals(new BigDecimal("1000.00"), policy.getDeductible());
    }

    @Test
    public void isExpired_WhenExpirationInPast_ReturnsTrue() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().minusDays(1));
        assertTrue(policy.isExpired());
    }

    @Test
    public void isExpired_WhenExpirationInFuture_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().plusDays(1));
        assertFalse(policy.isExpired());
    }

    @Test
    public void coverageTypeEnum_HasExpectedValues() {
        assertEquals(4, Policy.CoverageType.values().length);
        assertEquals(Policy.CoverageType.AUTO, Policy.CoverageType.valueOf("AUTO"));
        assertEquals(Policy.CoverageType.COMMERCIAL, Policy.CoverageType.valueOf("COMMERCIAL"));
    }

    @Test
    public void policyStatusEnum_HasExpectedValues() {
        assertEquals(4, Policy.PolicyStatus.values().length);
        assertEquals(Policy.PolicyStatus.CANCELLED, Policy.PolicyStatus.valueOf("CANCELLED"));
    }

    @Test
    public void toString_ContainsNumberAndStatus() {
        Policy policy = new Policy();
        policy.setPolicyNumber("KP-000001");
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        String s = policy.toString();
        assertTrue(s.contains("KP-000001"));
        assertTrue(s.contains("ACTIVE"));
    }
}
