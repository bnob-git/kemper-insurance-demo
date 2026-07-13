package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link Claim}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ClaimTest {

    @Test
    public void defaultConstructor_DefaultsStatusToOpen() {
        Claim claim = new Claim();
        assertNull(claim.getId());
        assertNull(claim.getClaimNumber());
        assertNull(claim.getPolicy());
        assertEquals(Claim.ClaimStatus.OPEN, claim.getStatus());
    }

    @Test
    public void allArgsConstructor_AssignsFieldsAndDefaultsReportedDateToToday() {
        Policy policy = new Policy();
        Claim claim = new Claim(
            "CL-000001",
            policy,
            "Sarah Johnson",
            LocalDate.of(2024, 1, 15),
            "Description here"
        );

        assertEquals("CL-000001",              claim.getClaimNumber());
        assertEquals(policy,                   claim.getPolicy());
        assertEquals("Sarah Johnson",          claim.getClaimantName());
        assertEquals(LocalDate.of(2024,1,15),  claim.getDateOfLoss());
        assertEquals("Description here",       claim.getDescription());
        assertNotNull(claim.getReportedDate());
        assertEquals(LocalDate.now(),          claim.getReportedDate());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LocalDateTime now = LocalDateTime.of(2024, 9, 14, 12, 0);
        Claim claim = new Claim();

        claim.setId(2L);
        claim.setClaimNumber("CL-000002");
        claim.setPolicy(new Policy());
        claim.setClaimantName("Bob");
        claim.setDateOfLoss(LocalDate.of(2024, 9, 14));
        claim.setReportedDate(LocalDate.of(2024, 9, 15));
        claim.setDescription("test");
        claim.setIncidentType("Test Type");
        claim.setEstimatedAmount(new BigDecimal("100.00"));
        claim.setSettledAmount(new BigDecimal("90.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("Adjuster");
        claim.setDenialReason("reason");
        claim.setCreatedAt(now);
        claim.setUpdatedAt(now);

        assertEquals(Long.valueOf(2L),         claim.getId());
        assertEquals("CL-000002",              claim.getClaimNumber());
        assertNotNull(claim.getPolicy());
        assertEquals("Bob",                    claim.getClaimantName());
        assertEquals(LocalDate.of(2024,9,14),  claim.getDateOfLoss());
        assertEquals(LocalDate.of(2024,9,15),  claim.getReportedDate());
        assertEquals("test",                   claim.getDescription());
        assertEquals("Test Type",              claim.getIncidentType());
        assertEquals(new BigDecimal("100.00"), claim.getEstimatedAmount());
        assertEquals(new BigDecimal("90.00"),  claim.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, claim.getStatus());
        assertEquals("Adjuster",               claim.getAssignedAdjuster());
        assertEquals("reason",                 claim.getDenialReason());
        assertEquals(now, claim.getCreatedAt());
        assertEquals(now, claim.getUpdatedAt());
    }

    @Test
    public void claimStatusEnum_HasAllExpectedValues() {
        Claim.ClaimStatus[] values = Claim.ClaimStatus.values();
        assertEquals(5, values.length);
        assertEquals(Claim.ClaimStatus.OPEN,      Claim.ClaimStatus.valueOf("OPEN"));
        assertEquals(Claim.ClaimStatus.IN_REVIEW, Claim.ClaimStatus.valueOf("IN_REVIEW"));
        assertEquals(Claim.ClaimStatus.APPROVED,  Claim.ClaimStatus.valueOf("APPROVED"));
        assertEquals(Claim.ClaimStatus.DENIED,    Claim.ClaimStatus.valueOf("DENIED"));
        assertEquals(Claim.ClaimStatus.SETTLED,   Claim.ClaimStatus.valueOf("SETTLED"));
    }

    @Test
    public void toString_IncludesIdClaimNumberAndStatus() {
        Claim claim = new Claim();
        claim.setId(7L);
        claim.setClaimNumber("CL-000007");
        claim.setStatus(Claim.ClaimStatus.IN_REVIEW);
        String s = claim.toString();
        assertTrue(s.contains("7"));
        assertTrue(s.contains("CL-000007"));
        assertTrue(s.contains("IN_REVIEW"));
    }

    @Test
    public void lifecycleCallbacks_DefaultDatesAndUpdateTimestamp() {
        Claim claim = new Claim();

        ReflectionTestUtils.invokeMethod(claim, "onCreate");
        ReflectionTestUtils.invokeMethod(claim, "onUpdate");

        assertEquals(LocalDate.now(), claim.getReportedDate());
        assertNotNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
    }
}
