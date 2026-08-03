package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for PolicyDTO — entity mapping and bean validation.
 *
 * LEGACY: javax.validation + JUnit 4.
 * Migration: jakarta.validation + JUnit 5, MapStruct for the mapping.
 */
public class PolicyDTOTest {

    private static Validator validator;

    @BeforeClass
    public static void initValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private User buildHolder() {
        User user = new User();
        user.setId(3L);
        user.setEmail("sarah.johnson@email.com");
        user.setFirstName("Sarah");
        user.setLastName("Johnson");
        user.setRole(User.Role.CUSTOMER);
        return user;
    }

    private Policy buildPolicy() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(buildHolder());
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setEffectiveDate(LocalDate.of(2023, 7, 1));
        policy.setExpirationDate(LocalDate.of(2024, 7, 1));
        policy.setPremium(new BigDecimal("142.50"));
        policy.setDeductible(new BigDecimal("500.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("100000.00"));
        policy.setNotes("Multi-car discount applied");
        policy.setCreatedAt(LocalDateTime.of(2023, 6, 1, 10, 0));
        policy.setUpdatedAt(LocalDateTime.of(2023, 6, 2, 10, 0));
        return policy;
    }

    private PolicyDTO buildValidDTO() {
        PolicyDTO dto = new PolicyDTO();
        dto.setPolicyHolderId(3L);
        dto.setCoverageType(Policy.CoverageType.HOME);
        dto.setEffectiveDate(LocalDate.of(2024, 1, 1));
        dto.setExpirationDate(LocalDate.of(2025, 1, 1));
        dto.setPremium(new BigDecimal("215.00"));
        dto.setDeductible(new BigDecimal("1500.00"));
        return dto;
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_CopiesAllFieldsIncludingFlattenedHolder() {
        Policy policy = buildPolicy();

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals(Long.valueOf(3L), dto.getPolicyHolderId());
        assertEquals("Sarah Johnson", dto.getPolicyHolderName());
        assertEquals("sarah.johnson@email.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.AUTO, dto.getCoverageType());
        assertEquals(LocalDate.of(2023, 7, 1), dto.getEffectiveDate());
        assertEquals(LocalDate.of(2024, 7, 1), dto.getExpirationDate());
        assertEquals(new BigDecimal("142.50"), dto.getPremium());
        assertEquals(new BigDecimal("500.00"), dto.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("100000.00"), dto.getCoverageAmount());
        assertEquals("Multi-car discount applied", dto.getNotes());
        assertEquals(policy.getCreatedAt(), dto.getCreatedAt());
        assertEquals(policy.getUpdatedAt(), dto.getUpdatedAt());
    }

    @Test
    public void fromEntity_WithNoClaims_SetsClaimCountToZero() {
        Policy policy = buildPolicy();
        policy.setClaims(Collections.emptyList());

        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithClaims_SetsClaimCount() {
        Policy policy = buildPolicy();
        policy.setClaims(Arrays.asList(new Claim(), new Claim(), new Claim()));

        assertEquals(3, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithNullClaimCollection_SetsClaimCountToZero() {
        Policy policy = buildPolicy();
        policy.setClaims(null);

        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithNullOptionalFields_LeavesThemNull() {
        Policy policy = buildPolicy();
        policy.setCoverageAmount(null);
        policy.setNotes(null);

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertNull(dto.getCoverageAmount());
        assertNull(dto.getNotes());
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
        PolicyDTO dto = new PolicyDTO();

        Set<ConstraintViolation<PolicyDTO>> violations = validator.validate(dto);

        assertTrue(hasViolationOn(violations, "policyHolderId"));
        assertTrue(hasViolationOn(violations, "coverageType"));
        assertTrue(hasViolationOn(violations, "effectiveDate"));
        assertTrue(hasViolationOn(violations, "expirationDate"));
        assertTrue(hasViolationOn(violations, "premium"));
        assertTrue(hasViolationOn(violations, "deductible"));
    }

    @Test
    public void validation_WithZeroPremium_ProducesViolation() {
        PolicyDTO dto = buildValidDTO();
        dto.setPremium(BigDecimal.ZERO);

        assertTrue(hasViolationOn(validator.validate(dto), "premium"));
    }

    @Test
    public void validation_WithNegativeDeductible_ProducesViolation() {
        PolicyDTO dto = buildValidDTO();
        dto.setDeductible(new BigDecimal("-1.00"));

        assertTrue(hasViolationOn(validator.validate(dto), "deductible"));
    }

    @Test
    public void validation_WithZeroDeductible_IsAllowed() {
        PolicyDTO dto = buildValidDTO();
        dto.setDeductible(BigDecimal.ZERO);

        assertTrue(validator.validate(dto).isEmpty());
    }

    // --------------------------------------------------------
    // setters
    // --------------------------------------------------------

    @Test
    public void setters_MutateResponseOnlyFields() {
        PolicyDTO dto = new PolicyDTO();
        dto.setId(9L);
        dto.setPolicyNumber("KP-000009");
        dto.setPolicyHolderName("Sarah Johnson");
        dto.setPolicyHolderEmail("sarah.johnson@email.com");
        dto.setStatus(Policy.PolicyStatus.PENDING);
        dto.setCoverageAmount(new BigDecimal("450000.00"));
        dto.setNotes("note");
        dto.setClaimCount(2);
        dto.setCreatedAt(LocalDateTime.of(2024, 1, 1, 0, 0));
        dto.setUpdatedAt(LocalDateTime.of(2024, 1, 2, 0, 0));

        assertEquals(Long.valueOf(9L), dto.getId());
        assertEquals("KP-000009", dto.getPolicyNumber());
        assertEquals("Sarah Johnson", dto.getPolicyHolderName());
        assertEquals("sarah.johnson@email.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.PolicyStatus.PENDING, dto.getStatus());
        assertEquals(new BigDecimal("450000.00"), dto.getCoverageAmount());
        assertEquals("note", dto.getNotes());
        assertEquals(2, dto.getClaimCount());
        assertEquals(LocalDateTime.of(2024, 1, 1, 0, 0), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024, 1, 2, 0, 0), dto.getUpdatedAt());
    }

    private boolean hasViolationOn(Set<ConstraintViolation<PolicyDTO>> violations, String property) {
        return violations.stream()
            .anyMatch(v -> property.equals(v.getPropertyPath().toString()));
    }
}
