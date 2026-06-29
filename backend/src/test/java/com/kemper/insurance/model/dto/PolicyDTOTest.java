package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class PolicyDTOTest {

    @Test
    public void fromEntity_MapsAllFieldsCorrectly() {
        User user = new User();
        user.setId(1L);
        user.setEmail("holder@test.com");
        user.setFirstName("Jane");
        user.setLastName("Doe");

        Claim claim1 = new Claim();
        claim1.setId(1L);
        Claim claim2 = new Claim();
        claim2.setId(2L);

        Policy policy = new Policy();
        policy.setId(10L);
        policy.setPolicyNumber("KP-000010");
        policy.setPolicyHolder(user);
        policy.setCoverageType(Policy.CoverageType.HOME);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2025, 1, 1));
        policy.setPremium(new BigDecimal("250.00"));
        policy.setDeductible(new BigDecimal("1000.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("500000.00"));
        policy.setNotes("Premium policy");
        LocalDateTime now = LocalDateTime.now();
        policy.setCreatedAt(now);
        policy.setUpdatedAt(now);
        policy.setClaims(Arrays.asList(claim1, claim2));

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(Long.valueOf(10L), dto.getId());
        assertEquals("KP-000010", dto.getPolicyNumber());
        assertEquals(Long.valueOf(1L), dto.getPolicyHolderId());
        assertEquals("Jane Doe", dto.getPolicyHolderName());
        assertEquals("holder@test.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.HOME, dto.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), dto.getEffectiveDate());
        assertEquals(LocalDate.of(2025, 1, 1), dto.getExpirationDate());
        assertEquals(new BigDecimal("250.00"), dto.getPremium());
        assertEquals(new BigDecimal("1000.00"), dto.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("500000.00"), dto.getCoverageAmount());
        assertEquals("Premium policy", dto.getNotes());
        assertEquals(2, dto.getClaimCount());
    }

    @Test
    public void fromEntity_WithNullClaims_ReturnsZeroClaimCount() {
        User user = new User();
        user.setId(1L);
        user.setEmail("holder@test.com");
        user.setFirstName("Jane");
        user.setLastName("Doe");

        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(user);
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2025, 1, 1));
        policy.setPremium(new BigDecimal("100.00"));
        policy.setDeductible(new BigDecimal("500.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setClaims(null);
        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(0, dto.getClaimCount());
    }

    @Test
    public void settersAndGetters_WorkCorrectly() {
        PolicyDTO dto = new PolicyDTO();
        dto.setId(1L);
        dto.setPolicyNumber("KP-000001");
        dto.setPolicyHolderId(2L);
        dto.setPolicyHolderName("Test User");
        dto.setPolicyHolderEmail("test@test.com");
        dto.setCoverageType(Policy.CoverageType.LIFE);
        dto.setEffectiveDate(LocalDate.of(2024, 1, 1));
        dto.setExpirationDate(LocalDate.of(2025, 1, 1));
        dto.setPremium(new BigDecimal("300.00"));
        dto.setDeductible(new BigDecimal("750.00"));
        dto.setStatus(Policy.PolicyStatus.PENDING);
        dto.setCoverageAmount(new BigDecimal("100000.00"));
        dto.setNotes("notes");
        dto.setClaimCount(3);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals(Long.valueOf(2L), dto.getPolicyHolderId());
        assertEquals("Test User", dto.getPolicyHolderName());
        assertEquals("test@test.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.LIFE, dto.getCoverageType());
        assertEquals(new BigDecimal("300.00"), dto.getPremium());
        assertEquals(Policy.PolicyStatus.PENDING, dto.getStatus());
        assertEquals(3, dto.getClaimCount());
    }
}
