package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link Claim} entity — constructor, default status,
 * lifecycle callbacks and enum.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ClaimTest {

    @Test
    public void defaultStatus_IsOpen() {
        assertEquals(Claim.ClaimStatus.OPEN, new Claim().getStatus());
    }

    @Test
    public void convenienceConstructor_SetsFieldsAndReportedDate() {
        Claim claim = new Claim("CL-000001", new Policy(), "Sarah Johnson",
            LocalDate.of(2023, 9, 14), "Rear-end collision");

        assertEquals("CL-000001", claim.getClaimNumber());
        assertEquals("Sarah Johnson", claim.getClaimantName());
        assertEquals(LocalDate.of(2023, 9, 14), claim.getDateOfLoss());
        assertEquals("Rear-end collision", claim.getDescription());
        // Constructor defaults reportedDate to today.
        assertEquals(LocalDate.now(), claim.getReportedDate());
    }

    @Test
    public void onCreate_SetsTimestampsAndDefaultsReportedDate() {
        Claim claim = new Claim();
        claim.onCreate();
        assertNotNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
        assertEquals(LocalDate.now(), claim.getReportedDate());
    }

    @Test
    public void onCreate_KeepsExplicitReportedDate() {
        Claim claim = new Claim();
        claim.setReportedDate(LocalDate.of(2023, 1, 2));
        claim.onCreate();
        assertEquals(LocalDate.of(2023, 1, 2), claim.getReportedDate());
    }

    @Test
    public void onUpdate_RefreshesUpdatedTimestamp() {
        Claim claim = new Claim();
        claim.onUpdate();
        assertNotNull(claim.getUpdatedAt());
    }

    @Test
    public void claimStatus_EnumHasFiveValues() {
        assertEquals(5, Claim.ClaimStatus.values().length);
        assertEquals(Claim.ClaimStatus.IN_REVIEW, Claim.ClaimStatus.valueOf("IN_REVIEW"));
    }

    @Test
    public void toString_ContainsNumberAndStatus() {
        Claim claim = new Claim();
        claim.setClaimNumber("CL-000001");
        String s = claim.toString();
        assertTrue(s.contains("CL-000001"));
        assertTrue(s.contains("OPEN"));
    }
}
