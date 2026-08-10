package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import org.junit.Before;
import org.junit.Test;

import javax.validation.Validation;
import javax.validation.Validator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ClaimDTO mapping and bean validation constraints.
 */
public class ClaimDTOTest {

    private static final Validator VALIDATOR =
        Validation.buildDefaultValidatorFactory().getValidator();

    private Claim claim;

    @Before
    public void setUp() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");

        claim = new Claim();
        claim.setId(2L);
        claim.setClaimNumber("CL-000001");
        claim.setPolicy(policy);
        claim.setClaimantName("Sarah Johnson");
        claim.setDateOfLoss(LocalDate.of(2023, 9, 14));
        claim.setReportedDate(LocalDate.of(2023, 9, 15));
        claim.setDescription("Rear-end collision on Oak St.");
        claim.setIncidentType("Collision - Rear End");
        claim.setEstimatedAmount(new BigDecimal("4800.00"));
        claim.setStatus(Claim.ClaimStatus.OPEN);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setCreatedAt(LocalDateTime.now());
        claim.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_CopiesClaimAndPolicyIdentifiers() {
        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Long.valueOf(2L), dto.getId());
        assertEquals("CL-000001", dto.getClaimNumber());
        assertEquals(Long.valueOf(1L), dto.getPolicyId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals("Sarah Johnson", dto.getClaimantName());
        assertEquals(Claim.ClaimStatus.OPEN, dto.getStatus());
        assertEquals("Mike Chen", dto.getAssignedAdjuster());
        assertEquals(new BigDecimal("4800.00"), dto.getEstimatedAmount());
    }

    @Test
    public void fromEntity_WithUnsettledClaim_LeavesSettlementFieldsNull() {
        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertNull(dto.getSettledAmount());
        assertNull(dto.getDenialReason());
    }

    @Test
    public void fromEntity_WithSettledClaim_CopiesSettlementFields() {
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setSettledAmount(new BigDecimal("4300.00"));

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals(new BigDecimal("4300.00"), dto.getSettledAmount());
    }

    @Test(expected = NullPointerException.class)
    public void fromEntity_WithoutPolicy_Throws() {
        claim.setPolicy(null);

        ClaimDTO.fromEntity(claim);
    }

    // --------------------------------------------------------
    // Bean validation
    // --------------------------------------------------------

    @Test
    public void validation_WithCompleteDTO_ProducesNoViolations() {
        assertTrue(VALIDATOR.validate(validDto()).isEmpty());
    }

    @Test
    public void validation_WithNegativeEstimatedAmount_ProducesViolation() {
        ClaimDTO dto = validDto();
        dto.setEstimatedAmount(new BigDecimal("-0.01"));

        assertTrue(hasViolationOn(dto, "estimatedAmount"));
    }

    @Test
    public void validation_WithMissingPolicyId_ProducesViolation() {
        ClaimDTO dto = validDto();
        dto.setPolicyId(null);

        assertTrue(hasViolationOn(dto, "policyId"));
    }

    @Test
    public void validation_WithBlankClaimantName_ProducesViolation() {
        ClaimDTO dto = validDto();
        dto.setClaimantName("  ");

        assertTrue(hasViolationOn(dto, "claimantName"));
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private ClaimDTO validDto() {
        ClaimDTO dto = new ClaimDTO();
        dto.setPolicyId(1L);
        dto.setClaimantName("Sarah Johnson");
        dto.setDateOfLoss(LocalDate.of(2024, 1, 10));
        dto.setDescription("Hail damage to vehicle.");
        dto.setIncidentType("Weather - Hail");
        dto.setEstimatedAmount(new BigDecimal("3200.00"));
        return dto;
    }

    private boolean hasViolationOn(ClaimDTO dto, String property) {
        return VALIDATOR.validate(dto).stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }
}
