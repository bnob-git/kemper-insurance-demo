package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Unit tests for ClaimDTO mapping.
 *
 * LEGACY: manual entity-to-DTO mapping — Migration: MapStruct.
 */
public class ClaimDTOTest {

    private Claim claim;

    @Before
    public void setUp() {
        User holder = new User("holder@kemper.com", "hash", "Alice", "Nguyen", User.Role.CUSTOMER);
        holder.setId(5L);

        Policy policy = new Policy("KP-000123", holder, Policy.CoverageType.AUTO,
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
            new BigDecimal("900.00"), new BigDecimal("250.00"));
        policy.setId(9L);

        claim = new Claim("CL-000042", policy, "Alice Nguyen",
            LocalDate.of(2024, 4, 1), "Windshield cracked by debris.");
        claim.setId(42L);
        claim.setReportedDate(LocalDate.of(2024, 4, 2));
        claim.setIncidentType("Glass");
        claim.setEstimatedAmount(new BigDecimal("750.00"));
        claim.setSettledAmount(new BigDecimal("700.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setDenialReason(null);
        claim.setCreatedAt(LocalDateTime.of(2024, 4, 2, 9, 0));
        claim.setUpdatedAt(LocalDateTime.of(2024, 4, 10, 9, 0));
    }

    @Test
    public void fromEntity_MapsAllFieldsIncludingPolicyReference() {
        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Long.valueOf(42L), dto.getId());
        assertEquals("CL-000042", dto.getClaimNumber());
        assertEquals(Long.valueOf(9L), dto.getPolicyId());
        assertEquals("KP-000123", dto.getPolicyNumber());
        assertEquals("Alice Nguyen", dto.getClaimantName());
        assertEquals(LocalDate.of(2024, 4, 1), dto.getDateOfLoss());
        assertEquals(LocalDate.of(2024, 4, 2), dto.getReportedDate());
        assertEquals("Windshield cracked by debris.", dto.getDescription());
        assertEquals("Glass", dto.getIncidentType());
        assertEquals(new BigDecimal("750.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("700.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals("Mike Chen", dto.getAssignedAdjuster());
        assertEquals(LocalDateTime.of(2024, 4, 2, 9, 0), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024, 4, 10, 9, 0), dto.getUpdatedAt());
    }

    @Test
    public void fromEntity_WithUnsettledClaim_MapsNullAmountsAndReason() {
        claim.setSettledAmount(null);
        claim.setEstimatedAmount(null);
        claim.setStatus(Claim.ClaimStatus.OPEN);

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertNull(dto.getSettledAmount());
        assertNull(dto.getEstimatedAmount());
        assertNull(dto.getDenialReason());
        assertEquals(Claim.ClaimStatus.OPEN, dto.getStatus());
    }

    @Test
    public void fromEntity_WithDeniedClaim_MapsDenialReason() {
        claim.setStatus(Claim.ClaimStatus.DENIED);
        claim.setDenialReason("Damage predates policy inception");

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Claim.ClaimStatus.DENIED, dto.getStatus());
        assertEquals("Damage predates policy inception", dto.getDenialReason());
    }

    @Test
    public void setters_MutateAllFields() {
        ClaimDTO dto = new ClaimDTO();
        dto.setId(1L);
        dto.setClaimNumber("CL-000001");
        dto.setPolicyId(2L);
        dto.setPolicyNumber("KP-000002");
        dto.setClaimantName("Sam Lee");
        dto.setDateOfLoss(LocalDate.of(2024, 5, 5));
        dto.setReportedDate(LocalDate.of(2024, 5, 6));
        dto.setDescription("Hail damage");
        dto.setIncidentType("Weather");
        dto.setEstimatedAmount(new BigDecimal("1.00"));
        dto.setSettledAmount(new BigDecimal("2.00"));
        dto.setStatus(Claim.ClaimStatus.IN_REVIEW);
        dto.setAssignedAdjuster("Pat Williams");
        dto.setDenialReason("n/a");

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("CL-000001", dto.getClaimNumber());
        assertEquals(Long.valueOf(2L), dto.getPolicyId());
        assertEquals("KP-000002", dto.getPolicyNumber());
        assertEquals("Sam Lee", dto.getClaimantName());
        assertEquals(LocalDate.of(2024, 5, 5), dto.getDateOfLoss());
        assertEquals(LocalDate.of(2024, 5, 6), dto.getReportedDate());
        assertEquals("Hail damage", dto.getDescription());
        assertEquals("Weather", dto.getIncidentType());
        assertEquals(new BigDecimal("1.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("2.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.IN_REVIEW, dto.getStatus());
        assertEquals("Pat Williams", dto.getAssignedAdjuster());
        assertEquals("n/a", dto.getDenialReason());
    }
}
