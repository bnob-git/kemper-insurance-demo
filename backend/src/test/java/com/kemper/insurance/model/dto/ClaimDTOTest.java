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
    public void fromEntity_MapsAllFieldsCorrectly() {
        User user = new User();
        user.setId(1L);
        user.setEmail("user@test.com");
        user.setFirstName("John");
        user.setLastName("Doe");

        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(user);

        Claim claim = new Claim();
        claim.setId(5L);
        claim.setClaimNumber("CL-000005");
        claim.setPolicy(policy);
        claim.setClaimantName("John Doe");
        claim.setDateOfLoss(LocalDate.of(2024, 1, 15));
        claim.setReportedDate(LocalDate.of(2024, 1, 16));
        claim.setDescription("Vehicle damage");
        claim.setIncidentType("Collision");
        claim.setEstimatedAmount(new BigDecimal("5000.00"));
        claim.setSettledAmount(new BigDecimal("4500.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setDenialReason(null);
        LocalDateTime now = LocalDateTime.now();
        claim.setCreatedAt(now);
        claim.setUpdatedAt(now);

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertEquals(Long.valueOf(5L), dto.getId());
        assertEquals("CL-000005", dto.getClaimNumber());
        assertEquals(Long.valueOf(1L), dto.getPolicyId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals("John Doe", dto.getClaimantName());
        assertEquals(LocalDate.of(2024, 1, 15), dto.getDateOfLoss());
        assertEquals(LocalDate.of(2024, 1, 16), dto.getReportedDate());
        assertEquals("Vehicle damage", dto.getDescription());
        assertEquals("Collision", dto.getIncidentType());
        assertEquals(new BigDecimal("5000.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("4500.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals("Mike Chen", dto.getAssignedAdjuster());
        assertEquals(now, dto.getCreatedAt());
    }

    @Test
    public void settersAndGetters_WorkCorrectly() {
        ClaimDTO dto = new ClaimDTO();
        dto.setId(1L);
        dto.setClaimNumber("CL-000001");
        dto.setPolicyId(2L);
        dto.setPolicyNumber("KP-000002");
        dto.setClaimantName("Test");
        dto.setDateOfLoss(LocalDate.of(2024, 6, 1));
        dto.setReportedDate(LocalDate.of(2024, 6, 2));
        dto.setDescription("Test desc");
        dto.setIncidentType("Fire");
        dto.setEstimatedAmount(new BigDecimal("1000.00"));
        dto.setSettledAmount(new BigDecimal("800.00"));
        dto.setStatus(Claim.ClaimStatus.OPEN);
        dto.setAssignedAdjuster("Adjuster");
        dto.setDenialReason("Reason");

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("CL-000001", dto.getClaimNumber());
        assertEquals(Long.valueOf(2L), dto.getPolicyId());
        assertEquals("Test", dto.getClaimantName());
        assertEquals("Fire", dto.getIncidentType());
        assertEquals("Reason", dto.getDenialReason());
    }
}
