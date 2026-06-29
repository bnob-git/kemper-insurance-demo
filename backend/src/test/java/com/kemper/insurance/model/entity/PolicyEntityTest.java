package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PolicyEntityTest {

    @Test
    public void defaultConstructor_SetsDefaultStatus() {
        Policy policy = new Policy();

        assertEquals(Policy.PolicyStatus.PENDING, policy.getStatus());
    }

    @Test
    public void parameterizedConstructor_SetsFields() {
        User user = new User();
        user.setId(1L);

        Policy policy = new Policy("KP-000001", user, Policy.CoverageType.AUTO,
            LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1),
            new BigDecimal("150.00"), new BigDecimal("500.00"));

        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(user, policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.AUTO, policy.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), policy.getEffectiveDate());
        assertEquals(LocalDate.of(2025, 1, 1), policy.getExpirationDate());
        assertEquals(new BigDecimal("150.00"), policy.getPremium());
        assertEquals(new BigDecimal("500.00"), policy.getDeductible());
    }

    @Test
    public void onCreate_SetsTimestamps() {
        Policy policy = new Policy();
        policy.onCreate();

        assertNotNull(policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void onUpdate_SetsUpdatedAt() {
        Policy policy = new Policy();
        policy.onUpdate();

        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void isExpired_WhenExpirationInPast_ReturnsTrue() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().minusDays(1));

        assertTrue(policy.isExpired());
    }

    @Test
    public void isExpired_WhenExpirationIsToday_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now());

        assertFalse(policy.isExpired());
    }

    @Test
    public void isExpired_WhenExpirationInFuture_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().plusDays(30));

        assertFalse(policy.isExpired());
    }

    @Test
    public void settersAndGetters_WorkCorrectly() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setCoverageType(Policy.CoverageType.HOME);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2025, 1, 1));
        policy.setPremium(new BigDecimal("200.00"));
        policy.setDeductible(new BigDecimal("1000.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("500000.00"));
        policy.setNotes("Test notes");

        assertEquals(Long.valueOf(1L), policy.getId());
        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(Policy.CoverageType.HOME, policy.getCoverageType());
        assertEquals(new BigDecimal("200.00"), policy.getPremium());
        assertEquals(Policy.PolicyStatus.ACTIVE, policy.getStatus());
        assertEquals(new BigDecimal("500000.00"), policy.getCoverageAmount());
        assertEquals("Test notes", policy.getNotes());
    }

    @Test
    public void coverageTypeEnum_HasExpectedValues() {
        assertEquals(4, Policy.CoverageType.values().length);
        assertNotNull(Policy.CoverageType.valueOf("AUTO"));
        assertNotNull(Policy.CoverageType.valueOf("HOME"));
        assertNotNull(Policy.CoverageType.valueOf("LIFE"));
        assertNotNull(Policy.CoverageType.valueOf("COMMERCIAL"));
    }

    @Test
    public void policyStatusEnum_HasExpectedValues() {
        assertEquals(4, Policy.PolicyStatus.values().length);
        assertNotNull(Policy.PolicyStatus.valueOf("ACTIVE"));
        assertNotNull(Policy.PolicyStatus.valueOf("PENDING"));
        assertNotNull(Policy.PolicyStatus.valueOf("CANCELLED"));
        assertNotNull(Policy.PolicyStatus.valueOf("EXPIRED"));
    }

    @Test
    public void claims_DefaultsToEmptyList() {
        Policy policy = new Policy();

        assertNotNull(policy.getClaims());
        assertTrue(policy.getClaims().isEmpty());
    }

    @Test
    public void toString_ContainsKeyFields() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setStatus(Policy.PolicyStatus.ACTIVE);

        String result = policy.toString();

        assertTrue(result.contains("KP-000001"));
        assertTrue(result.contains("AUTO"));
        assertTrue(result.contains("ACTIVE"));
    }
}
