package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;

public class PolicyDTOTest {

    @Test
    public void fromEntity_MapsAllFields() {
        User user = new User();
        user.setId(1L);
        user.setEmail("holder@test.com");
        user.setFirstName("Sarah");
        user.setLastName("Johnson");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        Policy policy = new Policy();
        policy.setId(5L);
        policy.setPolicyNumber("KP-000005");
        policy.setPolicyHolder(user);
        policy.setCoverageType(Policy.CoverageType.HOME);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2025, 1, 1));
        policy.setPremium(new BigDecimal("250.00"));
        policy.setDeductible(new BigDecimal("1000.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("500000.00"));
        policy.setNotes("Standard home policy");
        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());
        policy.setClaims(new ArrayList<>());

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(Long.valueOf(5L), dto.getId());
        assertEquals("KP-000005", dto.getPolicyNumber());
        assertEquals(Long.valueOf(1L), dto.getPolicyHolderId());
        assertEquals("Sarah Johnson", dto.getPolicyHolderName());
        assertEquals("holder@test.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.HOME, dto.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), dto.getEffectiveDate());
        assertEquals(LocalDate.of(2025, 1, 1), dto.getExpirationDate());
        assertEquals(new BigDecimal("250.00"), dto.getPremium());
        assertEquals(new BigDecimal("1000.00"), dto.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("500000.00"), dto.getCoverageAmount());
        assertEquals("Standard home policy", dto.getNotes());
        assertEquals(0, dto.getClaimCount());
    }
}
