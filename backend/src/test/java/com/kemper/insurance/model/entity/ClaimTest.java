package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Claim entity — defaults and lifecycle callbacks.
 *
 * LEGACY: JUnit 4 + manually written getters/setters (no Lombok).
 */
public class ClaimTest {

    private Policy buildPolicy() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        return policy;
    }

    // --------------------------------------------------------
    // Constructors / defaults
    // --------------------------------------------------------

    @Test
    public void noArgConstructor_DefaultsToOpenStatus() {
        assertEquals(Claim.ClaimStatus.OPEN, new Claim().getStatus());
    }

    @Test
    public void allArgConstructor_SetsFieldsAndDefaultsReportedDateToToday() {
        Policy policy = buildPolicy();

        Claim claim = new Claim("CL-000005", policy, "Sarah Johnson",
            LocalDate.of(2024, 2, 10), "Rear-ended at a traffic light");

        assertEquals("CL-000005", claim.getClaimNumber());
        assertEquals(policy, claim.getPolicy());
        assertEquals("Sarah Johnson", claim.getClaimantName());
        assertEquals(LocalDate.of(2024, 2, 10), claim.getDateOfLoss());
        assertEquals(LocalDate.now(), claim.getReportedDate());
        assertEquals("Rear-ended at a traffic light", claim.getDescription());
    }

    // --------------------------------------------------------
    // Lifecycle callbacks
    // --------------------------------------------------------

    @Test
    public void onCreate_PopulatesTimestampsAndBackfillsReportedDate() {
        Claim claim = new Claim();

        claim.onCreate();

        assertNotNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
        assertEquals(LocalDate.now(), claim.getReportedDate());
    }

    @Test
    public void onCreate_KeepsExplicitReportedDate() {
        Claim claim = new Claim();
        claim.setReportedDate(LocalDate.of(2024, 2, 12));

        claim.onCreate();

        assertEquals(LocalDate.of(2024, 2, 12), claim.getReportedDate());
    }

    @Test
    public void onUpdate_RefreshesUpdatedAtOnly() {
        Claim claim = new Claim();
        LocalDateTime created = LocalDateTime.of(2020, 1, 1, 0, 0);
        claim.setCreatedAt(created);
        claim.setUpdatedAt(created);

        claim.onUpdate();

        assertEquals(created, claim.getCreatedAt());
        assertTrue(claim.getUpdatedAt().isAfter(created));
    }

    // --------------------------------------------------------
    // Enum
    // --------------------------------------------------------

    @Test
    public void claimStatusEnum_ContainsFullLifecycle() {
        assertEquals(5, Claim.ClaimStatus.values().length);
        assertEquals(Claim.ClaimStatus.OPEN, Claim.ClaimStatus.valueOf("OPEN"));
        assertEquals(Claim.ClaimStatus.IN_REVIEW, Claim.ClaimStatus.valueOf("IN_REVIEW"));
        assertEquals(Claim.ClaimStatus.APPROVED, Claim.ClaimStatus.valueOf("APPROVED"));
        assertEquals(Claim.ClaimStatus.DENIED, Claim.ClaimStatus.valueOf("DENIED"));
        assertEquals(Claim.ClaimStatus.SETTLED, Claim.ClaimStatus.valueOf("SETTLED"));
    }

    // --------------------------------------------------------
    // Accessors
    // --------------------------------------------------------

    @Test
    public void setters_MutateAllFields() {
        Claim claim = new Claim();
        Policy policy = buildPolicy();

        claim.setId(5L);
        claim.setClaimNumber("CL-000005");
        claim.setPolicy(policy);
        claim.setClaimantName("Sarah Johnson");
        claim.setDateOfLoss(LocalDate.of(2024, 2, 10));
        claim.setReportedDate(LocalDate.of(2024, 2, 12));
        claim.setDescription("Rear-ended");
        claim.setIncidentType("COLLISION");
        claim.setEstimatedAmount(new BigDecimal("4200.00"));
        claim.setSettledAmount(new BigDecimal("3900.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("d.chen@kemper.com");
        claim.setDenialReason("n/a");

        assertEquals(Long.valueOf(5L), claim.getId());
        assertEquals("CL-000005", claim.getClaimNumber());
        assertEquals(policy, claim.getPolicy());
        assertEquals("Sarah Johnson", claim.getClaimantName());
        assertEquals(LocalDate.of(2024, 2, 10), claim.getDateOfLoss());
        assertEquals(LocalDate.of(2024, 2, 12), claim.getReportedDate());
        assertEquals("Rear-ended", claim.getDescription());
        assertEquals("COLLISION", claim.getIncidentType());
        assertEquals(new BigDecimal("4200.00"), claim.getEstimatedAmount());
        assertEquals(new BigDecimal("3900.00"), claim.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, claim.getStatus());
        assertEquals("d.chen@kemper.com", claim.getAssignedAdjuster());
        assertEquals("n/a", claim.getDenialReason());
    }

    // --------------------------------------------------------
    // toString
    // --------------------------------------------------------

    @Test
    public void toString_IncludesClaimNumberAndStatus() {
        Claim claim = new Claim();
        claim.setId(5L);
        claim.setClaimNumber("CL-000005");
        claim.setStatus(Claim.ClaimStatus.IN_REVIEW);

        String rendered = claim.toString();

        assertTrue(rendered.contains("CL-000005"));
        assertTrue(rendered.contains("IN_REVIEW"));
    }
}
