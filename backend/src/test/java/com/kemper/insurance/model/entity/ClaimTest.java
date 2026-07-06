package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link Claim} entity.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class ClaimTest {

    @Test
    public void defaultStatus_IsOpen() {
        assertEquals(Claim.ClaimStatus.OPEN, new Claim().getStatus());
    }

    @Test
    public void convenienceConstructor_SetsFieldsAndDefaultsReportedDate() {
        Policy policy = new Policy();
        Claim claim = new Claim("CL-000001", policy, "Sarah Johnson",
            LocalDate.of(2024, 1, 10), "Water damage");

        assertEquals("CL-000001", claim.getClaimNumber());
        assertEquals(policy, claim.getPolicy());
        assertEquals("Sarah Johnson", claim.getClaimantName());
        assertEquals(LocalDate.of(2024, 1, 10), claim.getDateOfLoss());
        assertEquals("Water damage", claim.getDescription());
        // Constructor defaults reportedDate to today
        assertNotNull(claim.getReportedDate());
    }

    @Test
    public void claimStatusEnum_HasExpectedValues() {
        assertEquals(5, Claim.ClaimStatus.values().length);
        assertEquals(Claim.ClaimStatus.IN_REVIEW, Claim.ClaimStatus.valueOf("IN_REVIEW"));
        assertEquals(Claim.ClaimStatus.SETTLED, Claim.ClaimStatus.valueOf("SETTLED"));
    }

    @Test
    public void gettersAndSetters_RoundTrip() {
        Claim claim = new Claim();
        claim.setId(9L);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setDenialReason("Out of coverage");
        claim.setIncidentType("Collision");

        assertEquals(Long.valueOf(9L), claim.getId());
        assertEquals("Mike Chen", claim.getAssignedAdjuster());
        assertEquals("Out of coverage", claim.getDenialReason());
        assertEquals("Collision", claim.getIncidentType());
    }

    @Test
    public void toString_ContainsNumberAndStatus() {
        Claim claim = new Claim();
        claim.setClaimNumber("CL-000001");
        claim.setStatus(Claim.ClaimStatus.APPROVED);
        String s = claim.toString();
        assertTrue(s.contains("CL-000001"));
        assertTrue(s.contains("APPROVED"));
    }
}
