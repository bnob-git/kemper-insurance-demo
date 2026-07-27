package com.kemper.insurance.model.entity;

import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Policy entity: constructors, defaults, lifecycle callbacks
 * and the isExpired() business rule.
 *
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class PolicyTest {

    private User holder;

    @Before
    public void setUp() {
        holder = new User("holder@kemper.com", "hash", "Alice", "Nguyen", User.Role.CUSTOMER);
        holder.setId(1L);
    }

    @Test
    public void defaultConstructor_StatusDefaultsToPending() {
        assertEquals(Policy.PolicyStatus.PENDING, new Policy().getStatus());
    }

    @Test
    public void allArgsConstructor_PopulatesFields() {
        Policy policy = new Policy("KP-000001", holder, Policy.CoverageType.AUTO,
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
            new BigDecimal("100.00"), new BigDecimal("500.00"));

        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(holder, policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.AUTO, policy.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), policy.getEffectiveDate());
        assertEquals(LocalDate.of(2024, 12, 31), policy.getExpirationDate());
        assertEquals(new BigDecimal("100.00"), policy.getPremium());
        assertEquals(new BigDecimal("500.00"), policy.getDeductible());
        assertTrue(policy.getClaims().isEmpty());
    }

    @Test
    public void isExpired_WhenExpirationInPast_ReturnsTrue() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().minusDays(1));

        assertTrue(policy.isExpired());
    }

    @Test
    public void isExpired_WhenExpirationTodayOrFuture_ReturnsFalse() {
        Policy today = new Policy();
        today.setExpirationDate(LocalDate.now());
        assertFalse(today.isExpired());

        Policy future = new Policy();
        future.setExpirationDate(LocalDate.now().plusDays(30));
        assertFalse(future.isExpired());
    }

    @Test
    public void onCreate_SetsCreatedAndUpdatedTimestamps() {
        Policy policy = new Policy();

        policy.onCreate();

        assertNotNull(policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void onUpdate_RefreshesUpdatedTimestampOnly() {
        Policy policy = new Policy();
        policy.onCreate();
        java.time.LocalDateTime created = policy.getCreatedAt();

        policy.setUpdatedAt(null);
        policy.onUpdate();

        assertEquals(created, policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void toString_ContainsIdentifyingFields() {
        Policy policy = new Policy();
        policy.setId(7L);
        policy.setPolicyNumber("KP-000007");
        policy.setCoverageType(Policy.CoverageType.LIFE);

        String printed = policy.toString();

        assertTrue(printed.contains("7"));
        assertTrue(printed.contains("KP-000007"));
        assertTrue(printed.contains("LIFE"));
        assertTrue(printed.contains("PENDING"));
    }

    @Test
    public void enums_ExposeAllSupportedValues() {
        assertEquals(4, Policy.CoverageType.values().length);
        assertEquals(4, Policy.PolicyStatus.values().length);
        assertEquals(Policy.CoverageType.COMMERCIAL, Policy.CoverageType.valueOf("COMMERCIAL"));
        assertEquals(Policy.PolicyStatus.CANCELLED, Policy.PolicyStatus.valueOf("CANCELLED"));
    }
}
