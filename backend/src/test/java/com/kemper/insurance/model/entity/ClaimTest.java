package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Claim entity: constructors, defaults and lifecycle callbacks.
 *
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class ClaimTest {

    @Test
    public void defaultConstructor_StatusDefaultsToOpen() {
        assertEquals(Claim.ClaimStatus.OPEN, new Claim().getStatus());
    }

    @Test
    public void allArgsConstructor_PopulatesFieldsAndDefaultsReportedDateToToday() {
        Policy policy = new Policy();
        policy.setId(3L);

        Claim claim = new Claim("CL-000003", policy, "Sam Lee",
            LocalDate.of(2024, 6, 1), "Fender damage in parking lot.");

        assertEquals("CL-000003", claim.getClaimNumber());
        assertEquals(policy, claim.getPolicy());
        assertEquals("Sam Lee", claim.getClaimantName());
        assertEquals(LocalDate.of(2024, 6, 1), claim.getDateOfLoss());
        assertEquals("Fender damage in parking lot.", claim.getDescription());
        assertEquals(LocalDate.now(), claim.getReportedDate());
    }

    @Test
    public void onCreate_SetsTimestampsAndDefaultsReportedDate() {
        Claim claim = new Claim();
        claim.setReportedDate(null);

        claim.onCreate();

        assertNotNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
        assertEquals(LocalDate.now(), claim.getReportedDate());
    }

    @Test
    public void onCreate_PreservesExplicitReportedDate() {
        Claim claim = new Claim();
        claim.setReportedDate(LocalDate.of(2024, 1, 15));

        claim.onCreate();

        assertEquals(LocalDate.of(2024, 1, 15), claim.getReportedDate());
    }

    @Test
    public void onUpdate_RefreshesUpdatedTimestamp() {
        Claim claim = new Claim();
        claim.setUpdatedAt(LocalDateTime.of(2020, 1, 1, 0, 0));

        claim.onUpdate();

        assertTrue(claim.getUpdatedAt().isAfter(LocalDateTime.of(2020, 1, 1, 0, 0)));
    }

    @Test
    public void toString_ContainsIdentifyingFields() {
        Claim claim = new Claim();
        claim.setId(12L);
        claim.setClaimNumber("CL-000012");
        claim.setStatus(Claim.ClaimStatus.IN_REVIEW);

        String printed = claim.toString();

        assertTrue(printed.contains("12"));
        assertTrue(printed.contains("CL-000012"));
        assertTrue(printed.contains("IN_REVIEW"));
    }

    @Test
    public void claimStatus_ExposesFullLifecycle() {
        assertEquals(5, Claim.ClaimStatus.values().length);
        assertEquals(Claim.ClaimStatus.SETTLED, Claim.ClaimStatus.valueOf("SETTLED"));
    }
}
