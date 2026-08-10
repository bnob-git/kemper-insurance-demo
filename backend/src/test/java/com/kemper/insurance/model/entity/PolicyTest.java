package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Policy entity: defaults, derived state and lifecycle callbacks.
 */
public class PolicyTest {

    @Test
    public void defaultConstructor_StatusDefaultsToPending() {
        assertEquals(Policy.PolicyStatus.PENDING, new Policy().getStatus());
    }

    @Test
    public void convenienceConstructor_SetsCoreFields() {
        User holder = new User("sarah.johnson@email.com", "hash", "Sarah", "Johnson", User.Role.CUSTOMER);

        Policy policy = new Policy("KP-000001", holder, Policy.CoverageType.AUTO,
            LocalDate.of(2023, 7, 1), LocalDate.of(2024, 7, 1),
            new BigDecimal("142.50"), new BigDecimal("500.00"));

        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(holder, policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.AUTO, policy.getCoverageType());
        assertEquals(new BigDecimal("142.50"), policy.getPremium());
        assertEquals(new BigDecimal("500.00"), policy.getDeductible());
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
    public void isExpired_OnExpirationDate_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now());

        assertFalse(policy.isExpired());
    }

    @Test
    public void getClaims_DefaultsToEmptyList() {
        assertNotNull(new Policy().getClaims());
        assertTrue(new Policy().getClaims().isEmpty());
    }

    @Test
    public void onCreate_SetsCreatedAndUpdatedTimestamps() {
        Policy policy = new Policy();

        ReflectionTestUtils.invokeMethod(policy, "onCreate");

        assertNotNull(policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void onUpdate_SetsUpdatedTimestampOnly() {
        Policy policy = new Policy();

        ReflectionTestUtils.invokeMethod(policy, "onUpdate");

        assertNull(policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void statusEnum_ContainsExpectedValues() {
        assertEquals(Policy.PolicyStatus.ACTIVE, Policy.PolicyStatus.valueOf("ACTIVE"));
        assertEquals(Policy.PolicyStatus.PENDING, Policy.PolicyStatus.valueOf("PENDING"));
        assertEquals(Policy.PolicyStatus.CANCELLED, Policy.PolicyStatus.valueOf("CANCELLED"));
        assertEquals(Policy.PolicyStatus.EXPIRED, Policy.PolicyStatus.valueOf("EXPIRED"));
    }

    @Test
    public void toString_IncludesPolicyNumberAndCoverageType() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setCoverageType(Policy.CoverageType.HOME);

        String rendered = policy.toString();

        assertTrue(rendered.contains("KP-000001"));
        assertTrue(rendered.contains("HOME"));
    }
}
