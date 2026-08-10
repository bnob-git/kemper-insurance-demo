package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Claim entity: defaults and lifecycle callbacks.
 */
public class ClaimTest {

    @Test
    public void defaultConstructor_StatusDefaultsToOpen() {
        assertEquals(Claim.ClaimStatus.OPEN, new Claim().getStatus());
    }

    @Test
    public void convenienceConstructor_SetsReportedDateToToday() {
        Policy policy = new Policy();

        Claim claim = new Claim("CL-000001", policy, "Sarah Johnson",
            LocalDate.of(2023, 9, 14), "Rear-end collision on Oak St.");

        assertEquals("CL-000001", claim.getClaimNumber());
        assertEquals(policy, claim.getPolicy());
        assertEquals(LocalDate.of(2023, 9, 14), claim.getDateOfLoss());
        assertEquals(LocalDate.now(), claim.getReportedDate());
    }

    @Test
    public void onCreate_SetsTimestampsAndDefaultsReportedDate() {
        Claim claim = new Claim();

        ReflectionTestUtils.invokeMethod(claim, "onCreate");

        assertNotNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
        assertEquals(LocalDate.now(), claim.getReportedDate());
    }

    @Test
    public void onCreate_WhenReportedDateSet_LeavesItUnchanged() {
        Claim claim = new Claim();
        claim.setReportedDate(LocalDate.of(2023, 9, 15));

        ReflectionTestUtils.invokeMethod(claim, "onCreate");

        assertEquals(LocalDate.of(2023, 9, 15), claim.getReportedDate());
    }

    @Test
    public void onUpdate_SetsUpdatedTimestampOnly() {
        Claim claim = new Claim();

        ReflectionTestUtils.invokeMethod(claim, "onUpdate");

        assertNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
    }

    @Test
    public void statusEnum_ContainsExpectedValues() {
        assertEquals(5, Claim.ClaimStatus.values().length);
        assertEquals(Claim.ClaimStatus.OPEN, Claim.ClaimStatus.valueOf("OPEN"));
        assertEquals(Claim.ClaimStatus.IN_REVIEW, Claim.ClaimStatus.valueOf("IN_REVIEW"));
        assertEquals(Claim.ClaimStatus.APPROVED, Claim.ClaimStatus.valueOf("APPROVED"));
        assertEquals(Claim.ClaimStatus.DENIED, Claim.ClaimStatus.valueOf("DENIED"));
        assertEquals(Claim.ClaimStatus.SETTLED, Claim.ClaimStatus.valueOf("SETTLED"));
    }

    @Test
    public void toString_IncludesClaimNumberAndStatus() {
        Claim claim = new Claim();
        claim.setId(2L);
        claim.setClaimNumber("CL-000001");
        claim.setStatus(Claim.ClaimStatus.IN_REVIEW);

        String rendered = claim.toString();

        assertTrue(rendered.contains("CL-000001"));
        assertTrue(rendered.contains("IN_REVIEW"));
    }
}
