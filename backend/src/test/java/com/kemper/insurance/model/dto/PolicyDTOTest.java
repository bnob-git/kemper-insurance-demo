package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Unit tests for PolicyDTO mapping.
 *
 * LEGACY: manual entity-to-DTO mapping — Migration: MapStruct.
 */
public class PolicyDTOTest {

    private User holder;
    private Policy policy;

    @Before
    public void setUp() {
        holder = new User("holder@kemper.com", "hash", "Alice", "Nguyen", User.Role.CUSTOMER);
        holder.setId(5L);

        policy = new Policy("KP-000123", holder, Policy.CoverageType.HOME,
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
            new BigDecimal("1200.00"), new BigDecimal("500.00"));
        policy.setId(9L);
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("250000.00"));
        policy.setNotes("Renewal pending");
        policy.setCreatedAt(LocalDateTime.of(2024, 1, 1, 10, 0));
        policy.setUpdatedAt(LocalDateTime.of(2024, 1, 2, 10, 0));
    }

    @Test
    public void fromEntity_MapsAllFieldsIncludingHolderDetails() {
        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(Long.valueOf(9L), dto.getId());
        assertEquals("KP-000123", dto.getPolicyNumber());
        assertEquals(Long.valueOf(5L), dto.getPolicyHolderId());
        assertEquals("Alice Nguyen", dto.getPolicyHolderName());
        assertEquals("holder@kemper.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.HOME, dto.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), dto.getEffectiveDate());
        assertEquals(LocalDate.of(2024, 12, 31), dto.getExpirationDate());
        assertEquals(new BigDecimal("1200.00"), dto.getPremium());
        assertEquals(new BigDecimal("500.00"), dto.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("250000.00"), dto.getCoverageAmount());
        assertEquals("Renewal pending", dto.getNotes());
        assertEquals(LocalDateTime.of(2024, 1, 1, 10, 0), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024, 1, 2, 10, 0), dto.getUpdatedAt());
    }

    @Test
    public void fromEntity_WithClaims_SetsClaimCount() {
        policy.setClaims(Arrays.asList(new Claim(), new Claim(), new Claim()));

        assertEquals(3, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithNoClaims_SetsClaimCountToZero() {
        policy.setClaims(new ArrayList<>());
        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithNullClaimCollection_SetsClaimCountToZero() {
        policy.setClaims(null);
        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithNullOptionalFields_MapsNulls() {
        policy.setCoverageAmount(null);
        policy.setNotes(null);

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertNull(dto.getCoverageAmount());
        assertNull(dto.getNotes());
    }

    @Test
    public void setters_MutateAllFields() {
        PolicyDTO dto = new PolicyDTO();
        dto.setId(1L);
        dto.setPolicyNumber("KP-000001");
        dto.setPolicyHolderId(2L);
        dto.setPolicyHolderName("Bob Smith");
        dto.setPolicyHolderEmail("bob@kemper.com");
        dto.setCoverageType(Policy.CoverageType.COMMERCIAL);
        dto.setStatus(Policy.PolicyStatus.PENDING);
        dto.setClaimCount(4);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals(Long.valueOf(2L), dto.getPolicyHolderId());
        assertEquals("Bob Smith", dto.getPolicyHolderName());
        assertEquals("bob@kemper.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.COMMERCIAL, dto.getCoverageType());
        assertEquals(Policy.PolicyStatus.PENDING, dto.getStatus());
        assertEquals(4, dto.getClaimCount());
    }
}
