package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ClaimDTOTest {

    @Test
    public void fromEntity_MapsAllFields() {
        User user = new User();
        user.setId(1L);
        user.setEmail("holder@test.com");
        user.setFirstName("John");
        user.setLastName("Holder");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        Policy policy = new Policy();
        policy.setId(10L);
        policy.setPolicyNumber("KP-000010");
        policy.setPolicyHolder(user);
        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());

        Claim claim = new Claim();
        claim.setId(5L);
        claim.setClaimNumber("CL-000005");
        claim.setPolicy(policy);
        claim.setClaimantName("John Holder");
        claim.setDateOfLoss(LocalDate.of(2024, 2, 14));
        claim.setReportedDate(LocalDate.of(2024, 2, 15));
        claim.setDescription("Water damage");
        claim.setIncidentType("Water Damage");
        claim.setEstimatedAmount(new BigDecimal("5000.00"));
        claim.setSettledAmount(new BigDecimal("4500.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setDenialReason(null);
        claim.setCreatedAt(LocalDateTime.now());
        claim.setUpdatedAt(LocalDateTime.now());

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Long.valueOf(5L), dto.getId());
        assertEquals("CL-000005", dto.getClaimNumber());
        assertEquals(Long.valueOf(10L), dto.getPolicyId());
        assertEquals("KP-000010", dto.getPolicyNumber());
        assertEquals("John Holder", dto.getClaimantName());
        assertEquals(LocalDate.of(2024, 2, 14), dto.getDateOfLoss());
        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals("Mike Chen", dto.getAssignedAdjuster());
        assertEquals(new BigDecimal("5000.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("4500.00"), dto.getSettledAmount());
    }
}
