package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link PolicyDTO} — focuses on the manual {@code fromEntity} mapping.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class PolicyDTOTest {

    private User holder() {
        User user = new User();
        user.setId(3L);
        user.setEmail("sarah.johnson@email.com");
        user.setFirstName("Sarah");
        user.setLastName("Johnson");
        return user;
    }

    private Policy basePolicy() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(holder());
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setEffectiveDate(LocalDate.of(2023, 7, 1));
        policy.setExpirationDate(LocalDate.of(2024, 7, 1));
        policy.setPremium(new BigDecimal("142.50"));
        policy.setDeductible(new BigDecimal("500.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        return policy;
    }

    @Test
    public void fromEntity_MapsHolderDetailsAndFields() {
        Policy policy = basePolicy();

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
    public void fromEntity_WithNullClaims_ClaimCountIsZero() {
        Policy policy = basePolicy();
        policy.setClaims(null);

        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_WithClaims_ClaimCountMatchesSize() {
        Policy policy = basePolicy();
        policy.setClaims(Arrays.asList(new Claim(), new Claim()));

        assertEquals(2, PolicyDTO.fromEntity(policy).getClaimCount());
    }
}
