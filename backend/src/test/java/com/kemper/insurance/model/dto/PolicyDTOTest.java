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
 * Unit tests for {@link PolicyDTO}, focusing on the manual entity mapping.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class PolicyDTOTest {

    private User holder() {
        User user = new User();
        user.setId(3L);
        user.setEmail("sarah.johnson@email.com");
        user.setFirstName("Sarah");
        user.setLastName("Johnson");
        user.setRole(User.Role.CUSTOMER);
        return user;
    }

    @Test
    public void fromEntity_MapsFieldsAndDerivesHolderDetails() {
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
        policy.setCoverageAmount(new BigDecimal("25000.00"));
        policy.setNotes("multi-car discount");
        policy.setClaims(Arrays.asList(new Claim(), new Claim()));

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals(Long.valueOf(3L), dto.getPolicyHolderId());
        assertEquals("Sarah Johnson", dto.getPolicyHolderName());
        assertEquals("sarah.johnson@email.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.AUTO, dto.getCoverageType());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("142.50"), dto.getPremium());
        assertEquals("multi-car discount", dto.getNotes());
        assertEquals(2, dto.getClaimCount());
    }

    @Test
    public void fromEntity_WhenClaimsNull_ClaimCountIsZero() {
        Policy policy = new Policy();
        policy.setId(2L);
        policy.setPolicyNumber("KP-000002");
        policy.setPolicyHolder(holder());
        policy.setCoverageType(Policy.CoverageType.HOME);
        policy.setEffectiveDate(LocalDate.of(2023, 1, 1));
        policy.setExpirationDate(LocalDate.of(2024, 1, 1));
        policy.setPremium(new BigDecimal("200.00"));
        policy.setDeductible(new BigDecimal("1000.00"));
        policy.setStatus(Policy.PolicyStatus.PENDING);
        policy.setClaims(null);

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertEquals(0, dto.getClaimCount());
    }
}
