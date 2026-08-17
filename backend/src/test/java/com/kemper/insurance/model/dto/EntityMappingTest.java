package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the manual entity-to-DTO mapping in UserDTO, PolicyDTO and ClaimDTO.
 *
 * LEGACY: mapping is hand-written static fromEntity() code.
 * Migration: MapStruct mappers, which would move these assertions to generated code.
 */
public class EntityMappingTest {

    private User holder;
    private Policy policy;

    @Before
    public void setUp() {
        holder = new User("holder@kemper.com", "hashed", "Hank", "Holder", User.Role.CUSTOMER);
        holder.setId(3L);

        policy = new Policy("KP-000045", holder, Policy.CoverageType.AUTO,
                            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
                            new BigDecimal("120.00"), new BigDecimal("500.00"));
        policy.setId(45L);
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("50000.00"));
        policy.setNotes("multi-car discount");
        policy.setCreatedAt(LocalDateTime.of(2024, 1, 1, 8, 30));
        policy.setUpdatedAt(LocalDateTime.of(2024, 2, 1, 9, 0));
    }

    // --------------------------------------------------------
    // UserDTO
    // --------------------------------------------------------

    @Test
    public void testUserDtoMapsAllExposedFields() {
        holder.setAgentCode("AG-0099");
        holder.setLastLogin(LocalDateTime.of(2024, 5, 1, 12, 0));
        holder.setCreatedAt(LocalDateTime.of(2024, 1, 1, 0, 0));
        holder.setUpdatedAt(LocalDateTime.of(2024, 4, 1, 0, 0));

        UserDTO dto = UserDTO.fromEntity(holder);

        assertEquals(Long.valueOf(3L), dto.getId());
        assertEquals("holder@kemper.com", dto.getEmail());
        assertEquals("Hank", dto.getFirstName());
        assertEquals("Holder", dto.getLastName());
        assertEquals("Hank Holder", dto.getFullName());
        assertEquals("AG-0099", dto.getAgentCode());
        assertEquals(User.Role.CUSTOMER, dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(LocalDateTime.of(2024, 5, 1, 12, 0), dto.getLastLogin());
        assertEquals(LocalDateTime.of(2024, 1, 1, 0, 0), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024, 4, 1, 0, 0), dto.getUpdatedAt());
    }

    @Test
    public void testUserDtoNeverCopiesPasswordHash() {
        UserDTO dto = UserDTO.fromEntity(holder);

        assertNull(dto.getPassword());
    }

    @Test
    public void testUserDtoMapsInactiveAndNullAgentCode() {
        holder.setActive(false);
        holder.setAgentCode(null);

        UserDTO dto = UserDTO.fromEntity(holder);

        assertFalse(dto.isActive());
        assertNull(dto.getAgentCode());
    }

    // --------------------------------------------------------
    // PolicyDTO
    // --------------------------------------------------------

    @Test
    public void testPolicyDtoMapsFieldsAndHolderSummary() {
        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(Long.valueOf(45L), dto.getId());
        assertEquals("KP-000045", dto.getPolicyNumber());
        assertEquals(Long.valueOf(3L), dto.getPolicyHolderId());
        assertEquals("Hank Holder", dto.getPolicyHolderName());
        assertEquals("holder@kemper.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.AUTO, dto.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), dto.getEffectiveDate());
        assertEquals(LocalDate.of(2024, 12, 31), dto.getExpirationDate());
        assertEquals(new BigDecimal("120.00"), dto.getPremium());
        assertEquals(new BigDecimal("500.00"), dto.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("50000.00"), dto.getCoverageAmount());
        assertEquals("multi-car discount", dto.getNotes());
        assertEquals(LocalDateTime.of(2024, 1, 1, 8, 30), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024, 2, 1, 9, 0), dto.getUpdatedAt());
    }

    @Test
    public void testPolicyDtoClaimCountReflectsClaimList() {
        policy.setClaims(Arrays.asList(new Claim(), new Claim(), new Claim()));

        assertEquals(3, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void testPolicyDtoClaimCountZeroForEmptyList() {
        policy.setClaims(Collections.<Claim>emptyList());

        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void testPolicyDtoClaimCountZeroForNullList() {
        policy.setClaims(null);

        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    // --------------------------------------------------------
    // ClaimDTO
    // --------------------------------------------------------

    @Test
    public void testClaimDtoMapsFieldsAndPolicySummary() {
        Claim claim = new Claim("CL-000012", policy, "Hank Holder",
                                LocalDate.of(2024, 3, 1), "Rear-ended at a stop light");
        claim.setEstimatedAmount(new BigDecimal("2500.00"));
        claim.setId(12L);
        claim.setStatus(Claim.ClaimStatus.IN_REVIEW);
        claim.setIncidentType("COLLISION");
        claim.setAssignedAdjuster("Dana Adjuster");
        claim.setCreatedAt(LocalDateTime.of(2024, 3, 2, 10, 0));
        claim.setUpdatedAt(LocalDateTime.of(2024, 3, 3, 11, 0));

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Long.valueOf(12L), dto.getId());
        assertEquals("CL-000012", dto.getClaimNumber());
        assertEquals(Long.valueOf(45L), dto.getPolicyId());
        assertEquals("KP-000045", dto.getPolicyNumber());
        assertEquals("Hank Holder", dto.getClaimantName());
        assertEquals(LocalDate.of(2024, 3, 1), dto.getDateOfLoss());
        assertEquals(LocalDate.now(), dto.getReportedDate());
        assertEquals("Rear-ended at a stop light", dto.getDescription());
        assertEquals("COLLISION", dto.getIncidentType());
        assertEquals(new BigDecimal("2500.00"), dto.getEstimatedAmount());
        assertEquals(Claim.ClaimStatus.IN_REVIEW, dto.getStatus());
        assertEquals("Dana Adjuster", dto.getAssignedAdjuster());
        assertEquals(LocalDateTime.of(2024, 3, 2, 10, 0), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024, 3, 3, 11, 0), dto.getUpdatedAt());
    }

    @Test
    public void testClaimDtoMapsSettlementAndDenialFields() {
        Claim claim = new Claim("CL-000013", policy, "Hank Holder",
                                LocalDate.of(2024, 3, 1), "Hail damage");
        claim.setEstimatedAmount(new BigDecimal("900.00"));
        claim.setStatus(Claim.ClaimStatus.DENIED);
        claim.setDenialReason("Outside coverage period");
        claim.setSettledAmount(BigDecimal.ZERO);

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Claim.ClaimStatus.DENIED, dto.getStatus());
        assertEquals("Outside coverage period", dto.getDenialReason());
        assertEquals(BigDecimal.ZERO, dto.getSettledAmount());
    }

    @Test
    public void testClaimDtoLeavesOptionalFieldsNull() {
        Claim claim = new Claim("CL-000014", policy, "Hank Holder",
                                LocalDate.of(2024, 3, 1), "Windshield chip");
        claim.setEstimatedAmount(new BigDecimal("300.00"));

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertNull(dto.getSettledAmount());
        assertNull(dto.getDenialReason());
        assertNull(dto.getAssignedAdjuster());
    }
}
