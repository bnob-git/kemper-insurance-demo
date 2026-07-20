package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link Policy} entity — constructor, isExpired,
 * lifecycle callbacks, default status and enums.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class PolicyTest {

    @Test
    public void defaultStatus_IsPending() {
        assertEquals(Policy.PolicyStatus.PENDING, new Policy().getStatus());
    }

    @Test
    public void convenienceConstructor_SetsCoreFields() {
        Policy policy = new Policy("KP-000001", new User(), Policy.CoverageType.AUTO,
            LocalDate.of(2023, 1, 1), LocalDate.of(2024, 1, 1),
            new BigDecimal("142.50"), new BigDecimal("500.00"));

        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(Policy.CoverageType.AUTO, policy.getCoverageType());
        assertEquals(new BigDecimal("142.50"), policy.getPremium());
        assertEquals(new BigDecimal("500.00"), policy.getDeductible());
    }

    @Test
    public void isExpired_TrueWhenExpirationInPast() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().minusDays(1));
        assertTrue(policy.isExpired());
    }

    @Test
    public void isExpired_FalseWhenExpirationInFuture() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().plusDays(10));
        assertFalse(policy.isExpired());
    }

    @Test
    public void onCreateAndOnUpdate_SetTimestamps() {
        Policy policy = new Policy();
        policy.onCreate();
        assertNotNull(policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
        policy.onUpdate();
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void enums_HaveExpectedValues() {
        assertEquals(4, Policy.CoverageType.values().length);
        assertEquals(4, Policy.PolicyStatus.values().length);
        assertEquals(Policy.CoverageType.COMMERCIAL, Policy.CoverageType.valueOf("COMMERCIAL"));
        assertEquals(Policy.PolicyStatus.CANCELLED, Policy.PolicyStatus.valueOf("CANCELLED"));
    }

    @Test
    public void toString_ContainsNumberAndStatus() {
        Policy policy = new Policy();
        policy.setPolicyNumber("KP-000001");
        policy.setCoverageType(Policy.CoverageType.HOME);
        String s = policy.toString();
        assertTrue(s.contains("KP-000001"));
        assertTrue(s.contains("PENDING"));
    }
}
