package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Before;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for PolicyDTO mapping and bean validation constraints.
 */
public class PolicyDTOTest {

    private static final Validator VALIDATOR =
        Validation.buildDefaultValidatorFactory().getValidator();

    private Policy policy;
    private User holder;

    @Before
    public void setUp() {
        holder = new User("sarah.johnson@email.com", "$2a$10$hash", "Sarah", "Johnson", User.Role.CUSTOMER);
        holder.setId(3L);

        policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(holder);
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setEffectiveDate(LocalDate.of(2023, 7, 1));
        policy.setExpirationDate(LocalDate.of(2024, 7, 1));
        policy.setPremium(new BigDecimal("142.50"));
        policy.setDeductible(new BigDecimal("500.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_CopiesPolicyAndHolderFields() {
        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals(Long.valueOf(3L), dto.getPolicyHolderId());
        assertEquals("Sarah Johnson", dto.getPolicyHolderName());
        assertEquals("sarah.johnson@email.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.AUTO, dto.getCoverageType());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("142.50"), dto.getPremium());
    }

    @Test
    public void fromEntity_WithClaims_SetsClaimCount() {
        policy.setClaims(Arrays.asList(new Claim(), new Claim(), new Claim()));

        assertEquals(3, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithNoClaims_SetsZeroClaimCount() {
        policy.setClaims(Collections.emptyList());

        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithNullClaims_SetsZeroClaimCount() {
        policy.setClaims(null);

        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    // --------------------------------------------------------
    // Bean validation
    // --------------------------------------------------------

    @Test
    public void validation_WithCompleteDTO_ProducesNoViolations() {
        assertTrue(VALIDATOR.validate(validDto()).isEmpty());
    }

    @Test
    public void validation_WithZeroPremium_ProducesViolation() {
        PolicyDTO dto = validDto();
        dto.setPremium(BigDecimal.ZERO);

        assertTrue(hasViolationOn(dto, "premium"));
    }

    @Test
    public void validation_WithNegativeDeductible_ProducesViolation() {
        PolicyDTO dto = validDto();
        dto.setDeductible(new BigDecimal("-1.00"));

        assertTrue(hasViolationOn(dto, "deductible"));
    }

    @Test
    public void validation_WithMissingRequiredFields_ProducesViolations() {
        PolicyDTO dto = new PolicyDTO();

        Set<ConstraintViolation<PolicyDTO>> violations = VALIDATOR.validate(dto);

        assertTrue(violations.size() >= 4);
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private PolicyDTO validDto() {
        PolicyDTO dto = new PolicyDTO();
        dto.setPolicyHolderId(3L);
        dto.setCoverageType(Policy.CoverageType.AUTO);
        dto.setEffectiveDate(LocalDate.of(2024, 1, 1));
        dto.setExpirationDate(LocalDate.of(2025, 1, 1));
        dto.setPremium(new BigDecimal("142.50"));
        dto.setDeductible(new BigDecimal("500.00"));
        return dto;
    }

    private boolean hasViolationOn(PolicyDTO dto, String property) {
        return VALIDATOR.validate(dto).stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }
}
