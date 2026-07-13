package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * Unit tests for {@link PolicyDTO}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class PolicyDTOTest {

    private User buildHolder() {
        User holder = new User();
        holder.setId(3L);
        holder.setEmail("sarah.johnson@email.com");
        holder.setFirstName("Sarah");
        holder.setLastName("Johnson");
        holder.setRole(User.Role.CUSTOMER);
        return holder;
    }

    private Policy buildPolicy(User holder) {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        policy.setPolicyHolder(holder);
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2025, 1, 1));
        policy.setPremium(new BigDecimal("142.50"));
        policy.setDeductible(new BigDecimal("500.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setCoverageAmount(new BigDecimal("100000.00"));
        policy.setNotes("important notes");
        policy.setCreatedAt(LocalDateTime.of(2024, 1, 1, 0, 0));
        policy.setUpdatedAt(LocalDateTime.of(2024, 6, 1, 0, 0));
        return policy;
    }

    @Test
    public void defaultConstructor_LeavesFieldsNull() {
        PolicyDTO dto = new PolicyDTO();
        assertNull(dto.getId());
        assertNull(dto.getPolicyNumber());
        assertNull(dto.getPolicyHolderId());
        assertNull(dto.getCoverageType());
        assertNull(dto.getEffectiveDate());
        assertNull(dto.getExpirationDate());
        assertNull(dto.getPremium());
        assertNull(dto.getDeductible());
        assertNull(dto.getStatus());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 0, 0);

        PolicyDTO dto = new PolicyDTO();
        dto.setId(5L);
        dto.setPolicyNumber("KP-000005");
        dto.setPolicyHolderId(3L);
        dto.setPolicyHolderName("Sarah Johnson");
        dto.setPolicyHolderEmail("sarah@example.com");
        dto.setCoverageType(Policy.CoverageType.HOME);
        dto.setEffectiveDate(LocalDate.of(2024, 1, 1));
        dto.setExpirationDate(LocalDate.of(2025, 1, 1));
        dto.setPremium(new BigDecimal("100.00"));
        dto.setDeductible(new BigDecimal("500.00"));
        dto.setStatus(Policy.PolicyStatus.PENDING);
        dto.setCoverageAmount(new BigDecimal("50000.00"));
        dto.setNotes("some notes");
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);
        dto.setClaimCount(3);

        assertEquals(Long.valueOf(5L),        dto.getId());
        assertEquals("KP-000005",             dto.getPolicyNumber());
        assertEquals(Long.valueOf(3L),        dto.getPolicyHolderId());
        assertEquals("Sarah Johnson",         dto.getPolicyHolderName());
        assertEquals("sarah@example.com",     dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.HOME, dto.getCoverageType());
        assertEquals(LocalDate.of(2024,1,1),  dto.getEffectiveDate());
        assertEquals(LocalDate.of(2025,1,1),  dto.getExpirationDate());
        assertEquals(new BigDecimal("100.00"), dto.getPremium());
        assertEquals(new BigDecimal("500.00"), dto.getDeductible());
        assertEquals(Policy.PolicyStatus.PENDING, dto.getStatus());
        assertEquals(new BigDecimal("50000.00"), dto.getCoverageAmount());
        assertEquals("some notes",            dto.getNotes());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
        assertEquals(3, dto.getClaimCount());
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_MapsAllFieldsIncludingHolder() {
        User holder = buildHolder();
        Policy policy = buildPolicy(holder);

        PolicyDTO dto = PolicyDTO.fromEntity(policy);

        assertNotNull(dto);
        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("KP-000001", dto.getPolicyNumber());
        assertEquals(Long.valueOf(3L), dto.getPolicyHolderId());
        assertEquals("Sarah Johnson", dto.getPolicyHolderName());
        assertEquals("sarah.johnson@email.com", dto.getPolicyHolderEmail());
        assertEquals(Policy.CoverageType.AUTO, dto.getCoverageType());
        assertEquals(LocalDate.of(2024,1,1), dto.getEffectiveDate());
        assertEquals(LocalDate.of(2025,1,1), dto.getExpirationDate());
        assertEquals(new BigDecimal("142.50"), dto.getPremium());
        assertEquals(new BigDecimal("500.00"), dto.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, dto.getStatus());
        assertEquals(new BigDecimal("100000.00"), dto.getCoverageAmount());
        assertEquals("important notes", dto.getNotes());
        assertEquals(LocalDateTime.of(2024,1,1,0,0), dto.getCreatedAt());
        assertEquals(LocalDateTime.of(2024,6,1,0,0), dto.getUpdatedAt());
        // No claims set → claimCount is 0
        assertEquals(0, dto.getClaimCount());
    }

    @Test
    public void fromEntity_WhenClaimsIsNull_ReturnsZeroClaimCount() {
        Policy policy = buildPolicy(buildHolder());
        policy.setClaims(null);
        assertEquals(0, PolicyDTO.fromEntity(policy).getClaimCount());
    }

    @Test
    public void fromEntity_PopulatesClaimCountFromClaimsList() {
        Policy policy = buildPolicy(buildHolder());
        List<Claim> claims = new ArrayList<>(Arrays.asList(new Claim(), new Claim(), new Claim()));
        policy.setClaims(claims);

        assertEquals(3, PolicyDTO.fromEntity(policy).getClaimCount());
    }
}
