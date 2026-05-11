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
import static org.junit.Assert.assertNull;

/**
 * Unit tests for {@link ClaimDTO}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ClaimDTOTest {

    private Policy buildPolicy() {
        User holder = new User();
        holder.setId(3L);
        holder.setEmail("sarah@kemper.com");
        holder.setFirstName("Sarah");
        holder.setLastName("Johnson");

        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(holder);
        policy.setCoverageType(Policy.CoverageType.AUTO);
        return policy;
    }

    @Test
    public void defaultConstructor_LeavesFieldsNull() {
        ClaimDTO dto = new ClaimDTO();
        assertNull(dto.getId());
        assertNull(dto.getClaimNumber());
        assertNull(dto.getPolicyId());
        assertNull(dto.getClaimantName());
        assertNull(dto.getDateOfLoss());
        assertNull(dto.getStatus());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LocalDateTime now = LocalDateTime.of(2024, 9, 14, 12, 0);
        ClaimDTO dto = new ClaimDTO();
        dto.setId(1L);
        dto.setClaimNumber("CL-000001");
        dto.setPolicyId(2L);
        dto.setPolicyNumber("KP-000002");
        dto.setClaimantName("Sarah Johnson");
        dto.setDateOfLoss(LocalDate.of(2024, 9, 14));
        dto.setReportedDate(LocalDate.of(2024, 9, 15));
        dto.setDescription("Hail damage");
        dto.setIncidentType("Weather - Hail");
        dto.setEstimatedAmount(new BigDecimal("3200.00"));
        dto.setSettledAmount(new BigDecimal("3000.00"));
        dto.setStatus(Claim.ClaimStatus.SETTLED);
        dto.setAssignedAdjuster("Mike Chen");
        dto.setDenialReason("none");
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        assertEquals(Long.valueOf(1L),        dto.getId());
        assertEquals("CL-000001",             dto.getClaimNumber());
        assertEquals(Long.valueOf(2L),        dto.getPolicyId());
        assertEquals("KP-000002",             dto.getPolicyNumber());
        assertEquals("Sarah Johnson",         dto.getClaimantName());
        assertEquals(LocalDate.of(2024,9,14), dto.getDateOfLoss());
        assertEquals(LocalDate.of(2024,9,15), dto.getReportedDate());
        assertEquals("Hail damage",           dto.getDescription());
        assertEquals("Weather - Hail",        dto.getIncidentType());
        assertEquals(new BigDecimal("3200.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("3000.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals("Mike Chen",             dto.getAssignedAdjuster());
        assertEquals("none",                  dto.getDenialReason());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_MapsAllFieldsIncludingPolicy() {
        Policy policy = buildPolicy();
        Claim claim = new Claim();
        claim.setId(10L);
        claim.setClaimNumber("CL-000010");
        claim.setPolicy(policy);
        claim.setClaimantName("Sarah Johnson");
        claim.setDateOfLoss(LocalDate.of(2024, 9, 14));
        claim.setReportedDate(LocalDate.of(2024, 9, 15));
        claim.setDescription("Rear-end collision");
        claim.setIncidentType("Collision - Rear End");
        claim.setEstimatedAmount(new BigDecimal("4800.00"));
        claim.setSettledAmount(new BigDecimal("4250.00"));
        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setDenialReason("not denied");
        claim.setCreatedAt(LocalDateTime.of(2024, 9, 15, 10, 0));
        claim.setUpdatedAt(LocalDateTime.of(2024, 9, 20, 12, 0));

        ClaimDTO dto = ClaimDTO.fromEntity(claim);

        assertNotNull(dto);
        assertEquals(Long.valueOf(10L),       dto.getId());
        assertEquals("CL-000010",             dto.getClaimNumber());
        assertEquals(Long.valueOf(1L),        dto.getPolicyId());
        assertEquals("KP-000001",             dto.getPolicyNumber());
        assertEquals("Sarah Johnson",         dto.getClaimantName());
        assertEquals(LocalDate.of(2024,9,14), dto.getDateOfLoss());
        assertEquals(LocalDate.of(2024,9,15), dto.getReportedDate());
        assertEquals("Rear-end collision",    dto.getDescription());
        assertEquals("Collision - Rear End",  dto.getIncidentType());
        assertEquals(new BigDecimal("4800.00"), dto.getEstimatedAmount());
        assertEquals(new BigDecimal("4250.00"), dto.getSettledAmount());
        assertEquals(Claim.ClaimStatus.SETTLED, dto.getStatus());
        assertEquals("Mike Chen",             dto.getAssignedAdjuster());
        assertEquals("not denied",            dto.getDenialReason());
        assertEquals(LocalDateTime.of(2024,9,15,10,0), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024,9,20,12,0), dto.getUpdatedAt());
    }
}
