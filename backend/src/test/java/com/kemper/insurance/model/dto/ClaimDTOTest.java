package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link ClaimDTO} — focuses on the manual {@code fromEntity} mapping.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class ClaimDTOTest {

    @Test
    public void fromEntity_MapsClaimAndPolicyReferenceFields() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");

        Claim claim = new Claim();
        claim.setId(5L);
        claim.setClaimNumber("CL-000005");
        claim.setPolicy(policy);
        claim.setClaimantName("Sarah Johnson");
        claim.setDateOfLoss(LocalDate.of(2023, 9, 14));
        claim.setReportedDate(LocalDate.of(2023, 9, 15));
        claim.setDescription("Rear-end collision");
        claim.setIncidentType("Collision");
        claim.setEstimatedAmount(new BigDecimal("4800.00"));
        claim.setSettledAmount(new BigDecimal("4200.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setDenialReason(null);

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Long.valueOf(5L), dto.getId());
        assertEquals("CL-000005", dto.getClaimNumber());
        assertEquals(Long.valueOf(1L), dto.getPolicyId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals("Sarah Johnson", dto.getClaimantName());
        assertEquals(LocalDate.of(2023, 9, 14), dto.getDateOfLoss());
        assertEquals("Collision", dto.getIncidentType());
        assertEquals(new BigDecimal("4800.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("4200.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals("Mike Chen", dto.getAssignedAdjuster());
    }
}
