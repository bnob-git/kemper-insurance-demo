package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Policy entity — expiry logic, defaults and lifecycle callbacks.
 *
 * LEGACY: JUnit 4 + manually written getters/setters (no Lombok).
 */
public class PolicyTest {

    private User buildHolder() {
        return new User("sarah.johnson@email.com", "hash", "Sarah", "Johnson", User.Role.CUSTOMER);
    }

    // --------------------------------------------------------
    // Constructors / defaults
    // --------------------------------------------------------

    @Test
    public void noArgConstructor_DefaultsToPendingWithEmptyClaims() {
        Policy policy = new Policy();

        assertEquals(Policy.PolicyStatus.PENDING, policy.getStatus());
        assertNotNull(policy.getClaims());
        assertTrue(policy.getClaims().isEmpty());
    }

    @Test
    public void allArgConstructor_SetsCoreFields() {
        User holder = buildHolder();

        Policy policy = new Policy("KP-000001", holder, Policy.CoverageType.AUTO,
            LocalDate.of(2023, 7, 1), LocalDate.of(2024, 7, 1),
            new BigDecimal("142.50"), new BigDecimal("500.00"));

        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(holder, policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.AUTO, policy.getCoverageType());
        assertEquals(LocalDate.of(2023, 7, 1), policy.getEffectiveDate());
        assertEquals(LocalDate.of(2024, 7, 1), policy.getExpirationDate());
        assertEquals(new BigDecimal("142.50"), policy.getPremium());
        assertEquals(new BigDecimal("500.00"), policy.getDeductible());
    }

    // --------------------------------------------------------
    // isExpired
    // --------------------------------------------------------

    @Test
    public void isExpired_WithPastExpirationDate_ReturnsTrue() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().minusDays(1));

        assertTrue(policy.isExpired());
    }

    @Test
    public void isExpired_WithFutureExpirationDate_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now().plusDays(1));

        assertFalse(policy.isExpired());
    }

    @Test
    public void isExpired_OnExpirationDate_ReturnsFalse() {
        Policy policy = new Policy();
        policy.setExpirationDate(LocalDate.now());

        assertFalse("the expiration date itself is still covered", policy.isExpired());
    }

    // --------------------------------------------------------
    // Lifecycle callbacks
    // --------------------------------------------------------

    @Test
    public void onCreate_PopulatesCreatedAndUpdatedTimestamps() {
        Policy policy = new Policy();

        policy.onCreate();

        assertNotNull(policy.getCreatedAt());
        assertNotNull(policy.getUpdatedAt());
    }

    @Test
    public void onUpdate_RefreshesUpdatedAtOnly() {
        Policy policy = new Policy();
        LocalDateTime created = LocalDateTime.of(2020, 1, 1, 0, 0);
        policy.setCreatedAt(created);
        policy.setUpdatedAt(created);

        policy.onUpdate();

        assertEquals(created, policy.getCreatedAt());
        assertTrue(policy.getUpdatedAt().isAfter(created));
    }

    // --------------------------------------------------------
    // Enums
    // --------------------------------------------------------

    @Test
    public void coverageTypeEnum_ContainsExpectedValues() {
        assertEquals(4, Policy.CoverageType.values().length);
        assertEquals(Policy.CoverageType.AUTO, Policy.CoverageType.valueOf("AUTO"));
        assertEquals(Policy.CoverageType.HOME, Policy.CoverageType.valueOf("HOME"));
        assertEquals(Policy.CoverageType.LIFE, Policy.CoverageType.valueOf("LIFE"));
        assertEquals(Policy.CoverageType.COMMERCIAL, Policy.CoverageType.valueOf("COMMERCIAL"));
    }

    @Test
    public void policyStatusEnum_ContainsExpectedValues() {
        assertEquals(4, Policy.PolicyStatus.values().length);
        assertEquals(Policy.PolicyStatus.ACTIVE, Policy.PolicyStatus.valueOf("ACTIVE"));
        assertEquals(Policy.PolicyStatus.PENDING, Policy.PolicyStatus.valueOf("PENDING"));
        assertEquals(Policy.PolicyStatus.EXPIRED, Policy.PolicyStatus.valueOf("EXPIRED"));
        assertEquals(Policy.PolicyStatus.CANCELLED, Policy.PolicyStatus.valueOf("CANCELLED"));
    }

    // --------------------------------------------------------
    // Accessors
    // --------------------------------------------------------

    @Test
    public void setters_MutateAllFields() {
        Policy policy = new Policy();
        User holder = buildHolder();
        List<Claim> claims = new ArrayList<>(Arrays.asList(new Claim()));

        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(holder);
        policy.setCoverageType(Policy.CoverageType.COMMERCIAL);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2025, 1, 1));
        policy.setPremium(new BigDecimal("999.99"));
        policy.setDeductible(new BigDecimal("2500.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("1000000.00"));
        policy.setNotes("Fleet coverage");
        policy.setClaims(claims);

        assertEquals(Long.valueOf(1L), policy.getId());
        assertEquals("KP-000001", policy.getPolicyNumber());
        assertEquals(holder, policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.COMMERCIAL, policy.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), policy.getEffectiveDate());
        assertEquals(LocalDate.of(2025, 1, 1), policy.getExpirationDate());
        assertEquals(new BigDecimal("999.99"), policy.getPremium());
        assertEquals(new BigDecimal("2500.00"), policy.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, policy.getStatus());
        assertEquals(new BigDecimal("1000000.00"), policy.getCoverageAmount());
        assertEquals("Fleet coverage", policy.getNotes());
        assertEquals(claims, policy.getClaims());
    }

    // --------------------------------------------------------
    // toString
    // --------------------------------------------------------

    @Test
    public void toString_IncludesPolicyNumberAndStatus() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setStatus(Policy.PolicyStatus.ACTIVE);

        String rendered = policy.toString();

        assertTrue(rendered.contains("KP-000001"));
        assertTrue(rendered.contains("ACTIVE"));
    }
}
