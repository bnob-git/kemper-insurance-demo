package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ClaimDTO — entity mapping and bean validation.
 *
 * LEGACY: javax.validation + JUnit 4.
 * Migration: jakarta.validation + JUnit 5, MapStruct for the mapping.
 */
public class ClaimDTOTest {

    private static Validator validator;

    @BeforeClass
    public static void initValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private Claim buildClaim() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");

        Claim claim = new Claim();
        claim.setId(5L);
        claim.setClaimNumber("CL-000005");
        claim.setPolicy(policy);
        claim.setClaimantName("Sarah Johnson");
        claim.setDateOfLoss(LocalDate.of(2024, 2, 10));
        claim.setReportedDate(LocalDate.of(2024, 2, 12));
        claim.setDescription("Rear-ended at a traffic light");
        claim.setIncidentType("COLLISION");
        claim.setEstimatedAmount(new BigDecimal("4200.00"));
        claim.setSettledAmount(new BigDecimal("3900.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("d.chen@kemper.com");
        claim.setDenialReason(null);
        claim.setCreatedAt(LocalDateTime.of(2024, 2, 12, 9, 30));
        claim.setUpdatedAt(LocalDateTime.of(2024, 3, 1, 9, 30));
        return claim;
    }

    private ClaimDTO buildValidDTO() {
        ClaimDTO dto = new ClaimDTO();
        dto.setPolicyId(1L);
        dto.setClaimantName("Sarah Johnson");
        dto.setDateOfLoss(LocalDate.of(2024, 2, 10));
        dto.setDescription("Rear-ended at a traffic light");
        return dto;
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_CopiesAllFieldsIncludingFlattenedPolicy() {
        Claim claim = buildClaim();

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Long.valueOf(5L), dto.getId());
        assertEquals("CL-000005", dto.getClaimNumber());
        assertEquals(Long.valueOf(1L), dto.getPolicyId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals("Sarah Johnson", dto.getClaimantName());
        assertEquals(LocalDate.of(2024, 2, 10), dto.getDateOfLoss());
        assertEquals(LocalDate.of(2024, 2, 12), dto.getReportedDate());
        assertEquals("Rear-ended at a traffic light", dto.getDescription());
        assertEquals("COLLISION", dto.getIncidentType());
        assertEquals(new BigDecimal("4200.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("3900.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals("d.chen@kemper.com", dto.getAssignedAdjuster());
        assertNull(dto.getDenialReason());
        assertEquals(claim.getCreatedAt(), dto.getCreatedAt());
        assertEquals(claim.getUpdatedAt(), dto.getUpdatedAt());
    }

    @Test
    public void fromEntity_WithUnsettledClaim_LeavesSettlementFieldsNull() {
        Claim claim = buildClaim();
        claim.setSettledAmount(null);
        claim.setStatus(Claim.ClaimStatus.OPEN);
        claim.setAssignedAdjuster(null);

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertNull(dto.getSettledAmount());
        assertNull(dto.getAssignedAdjuster());
        assertEquals(Claim.ClaimStatus.OPEN, dto.getStatus());
    }

    @Test
    public void fromEntity_WithDeniedClaim_CopiesDenialReason() {
        Claim claim = buildClaim();
        claim.setStatus(Claim.ClaimStatus.DENIED);
        claim.setDenialReason("Loss not covered by policy");

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Claim.ClaimStatus.DENIED, dto.getStatus());
        assertEquals("Loss not covered by policy", dto.getDenialReason());
    }

    // --------------------------------------------------------
    // Bean validation
    // --------------------------------------------------------

    @Test
    public void validation_WithValidCreateRequest_ProducesNoViolations() {
        assertTrue(validator.validate(buildValidDTO()).isEmpty());
    }

    @Test
    public void validation_WithMissingRequiredFields_ProducesViolationPerField() {
        Set<ConstraintViolation<ClaimDTO>> violations = validator.validate(new ClaimDTO());

        assertTrue(hasViolationOn(violations, "policyId"));
        assertTrue(hasViolationOn(violations, "claimantName"));
        assertTrue(hasViolationOn(violations, "dateOfLoss"));
        assertTrue(hasViolationOn(violations, "description"));
    }

    @Test
    public void validation_WithBlankClaimantName_ProducesViolation() {
        ClaimDTO dto = buildValidDTO();
        dto.setClaimantName("   ");

        assertTrue(hasViolationOn(validator.validate(dto), "claimantName"));
    }

    @Test
    public void validation_WithOverlongClaimantName_ProducesViolation() {
        ClaimDTO dto = buildValidDTO();
        dto.setClaimantName(repeat('x', 151));

        assertTrue(hasViolationOn(validator.validate(dto), "claimantName"));
    }

    @Test
    public void validation_WithOverlongDescription_ProducesViolation() {
        ClaimDTO dto = buildValidDTO();
        dto.setDescription(repeat('y', 2001));

        assertTrue(hasViolationOn(validator.validate(dto), "description"));
    }

    @Test
    public void validation_WithNegativeEstimatedAmount_ProducesViolation() {
        ClaimDTO dto = buildValidDTO();
        dto.setEstimatedAmount(new BigDecimal("-0.01"));

        assertTrue(hasViolationOn(validator.validate(dto), "estimatedAmount"));
    }

    @Test
    public void validation_WithZeroEstimatedAmount_IsAllowed() {
        ClaimDTO dto = buildValidDTO();
        dto.setEstimatedAmount(BigDecimal.ZERO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // --------------------------------------------------------
    // setters
    // --------------------------------------------------------

    @Test
    public void setters_MutateResponseOnlyFields() {
        ClaimDTO dto = new ClaimDTO();
        dto.setId(5L);
        dto.setClaimNumber("CL-000005");
        dto.setPolicyNumber("KP-000001");
        dto.setReportedDate(LocalDate.of(2024, 2, 12));
        dto.setIncidentType("THEFT");
        dto.setSettledAmount(new BigDecimal("100.00"));
        dto.setStatus(Claim.ClaimStatus.IN_REVIEW);
        dto.setAssignedAdjuster("d.chen@kemper.com");
        dto.setDenialReason("reason");
        dto.setCreatedAt(LocalDateTime.of(2024, 2, 12, 9, 30));
        dto.setUpdatedAt(LocalDateTime.of(2024, 3, 1, 9, 30));

        assertEquals(Long.valueOf(5L), dto.getId());
        assertEquals("CL-000005", dto.getClaimNumber());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals(LocalDate.of(2024, 2, 12), dto.getReportedDate());
        assertEquals("THEFT", dto.getIncidentType());
        assertEquals(new BigDecimal("100.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.IN_REVIEW, dto.getStatus());
        assertEquals("d.chen@kemper.com", dto.getAssignedAdjuster());
        assertEquals("reason", dto.getDenialReason());
        assertEquals(LocalDateTime.of(2024, 2, 12, 9, 30), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024, 3, 1, 9, 30), dto.getUpdatedAt());
    }

    private boolean hasViolationOn(Set<ConstraintViolation<ClaimDTO>> violations, String property) {
        return violations.stream()
            .anyMatch(v -> property.equals(v.getPropertyPath().toString()));
    }

    private String repeat(char c, int times) {
        StringBuilder sb = new StringBuilder();
        IntStream.range(0, times).forEach(i -> sb.append(c));
        return sb.toString();
    }
}
