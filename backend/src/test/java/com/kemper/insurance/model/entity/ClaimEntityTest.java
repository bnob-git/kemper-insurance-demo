package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ClaimEntityTest {

    @Test
    public void defaultConstructor_SetsDefaultStatus() {
        Claim claim = new Claim();

        assertEquals(Claim.ClaimStatus.OPEN, claim.getStatus());
    }

    @Test
    public void parameterizedConstructor_SetsFields() {
        User user = new User();
        user.setId(1L);
        user.setFirstName("Jane");
        user.setLastName("Doe");

        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyHolder(user);

        Claim claim = new Claim("CL-000001", policy, "Jane Doe",
            LocalDate.of(2024, 3, 15), "Vehicle collision");

        assertEquals("CL-000001", claim.getClaimNumber());
        assertEquals(policy, claim.getPolicy());
        assertEquals("Jane Doe", claim.getClaimantName());
        assertEquals(LocalDate.of(2024, 3, 15), claim.getDateOfLoss());
        assertNotNull(claim.getReportedDate());
        assertEquals("Vehicle collision", claim.getDescription());
    }

    @Test
    public void onCreate_SetsTimestamps() {
        Claim claim = new Claim();
        claim.onCreate();

        assertNotNull(claim.getCreatedAt());
        assertNotNull(claim.getUpdatedAt());
    }

    @Test
    public void onCreate_SetsReportedDateIfNull() {
        Claim claim = new Claim();
        claim.onCreate();

        assertNotNull(claim.getReportedDate());
    }

    @Test
    public void onCreate_DoesNotOverrideExistingReportedDate() {
        Claim claim = new Claim();
        LocalDate existing = LocalDate.of(2024, 1, 1);
        claim.setReportedDate(existing);

        claim.onCreate();

        assertEquals(existing, claim.getReportedDate());
    }

    @Test
    public void onUpdate_SetsUpdatedAt() {
        Claim claim = new Claim();
        claim.onUpdate();

        assertNotNull(claim.getUpdatedAt());
    }

    @Test
    public void settersAndGetters_WorkCorrectly() {
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setClaimNumber("CL-000001");
        claim.setClaimantName("Test Person");
        claim.setDateOfLoss(LocalDate.of(2024, 6, 1));
        claim.setReportedDate(LocalDate.of(2024, 6, 2));
        claim.setDescription("Test description");
        claim.setIncidentType("Fire");
        claim.setEstimatedAmount(new BigDecimal("10000.00"));
        claim.setSettledAmount(new BigDecimal("8000.00"));
        claim.setStatus(Claim.ClaimStatus.IN_REVIEW);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setDenialReason("None");

        assertEquals(Long.valueOf(1L), claim.getId());
        assertEquals("CL-000001", claim.getClaimNumber());
        assertEquals("Test Person", claim.getClaimantName());
        assertEquals(LocalDate.of(2024, 6, 1), claim.getDateOfLoss());
        assertEquals("Test description", claim.getDescription());
        assertEquals("Fire", claim.getIncidentType());
        assertEquals(new BigDecimal("10000.00"), claim.getEstimatedAmount());
        assertEquals(new BigDecimal("8000.00"), claim.getSettledAmount());
        assertEquals(Claim.ClaimStatus.IN_REVIEW, claim.getStatus());
        assertEquals("Mike Chen", claim.getAssignedAdjuster());
        assertEquals("None", claim.getDenialReason());
    }

    @Test
    public void claimStatusEnum_HasExpectedValues() {
        assertEquals(5, Claim.ClaimStatus.values().length);
        assertNotNull(Claim.ClaimStatus.valueOf("OPEN"));
        assertNotNull(Claim.ClaimStatus.valueOf("IN_REVIEW"));
        assertNotNull(Claim.ClaimStatus.valueOf("APPROVED"));
        assertNotNull(Claim.ClaimStatus.valueOf("DENIED"));
        assertNotNull(Claim.ClaimStatus.valueOf("SETTLED"));
    }

    @Test
    public void toString_ContainsKeyFields() {
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setClaimNumber("CL-000001");
        claim.setStatus(Claim.ClaimStatus.OPEN);

        String result = claim.toString();

        assertTrue(result.contains("CL-000001"));
        assertTrue(result.contains("OPEN"));
    }
}
