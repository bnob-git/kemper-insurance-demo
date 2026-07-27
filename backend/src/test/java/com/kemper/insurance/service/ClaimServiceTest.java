package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.ClaimDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.ClaimRepository;
import com.kemper.insurance.repository.PolicyRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ClaimService.
 *
 * LEGACY: JUnit 4 patterns — see PolicyServiceTest for full migration notes.
 */
@RunWith(MockitoJUnitRunner.class)
public class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private ClaimService claimService;

    private User testUser;
    private Policy testPolicy;
    private Claim testClaim;

    // LEGACY: @Before
    @Before
    public void setUp() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("j.martinez@kemper.com");
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        testUser = new User();
        testUser.setId(3L);
        testUser.setEmail("sarah.johnson@email.com");
        testUser.setFirstName("Sarah");
        testUser.setLastName("Johnson");
        testUser.setRole(User.Role.CUSTOMER);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        testPolicy = new Policy();
        testPolicy.setId(1L);
        testPolicy.setPolicyNumber("KP-000001");
        testPolicy.setPolicyHolder(testUser);
        testPolicy.setCoverageType(Policy.CoverageType.AUTO);
        testPolicy.setEffectiveDate(LocalDate.of(2023, 7, 1));
        testPolicy.setExpirationDate(LocalDate.of(2024, 7, 1));
        testPolicy.setPremium(new BigDecimal("142.50"));
        testPolicy.setDeductible(new BigDecimal("500.00"));
        testPolicy.setStatus(Policy.PolicyStatus.ACTIVE);
        testPolicy.setCreatedAt(LocalDateTime.now());
        testPolicy.setUpdatedAt(LocalDateTime.now());

        testClaim = new Claim();
        testClaim.setId(1L);
        testClaim.setClaimNumber("CL-000001");
        testClaim.setPolicy(testPolicy);
        testClaim.setClaimantName("Sarah Johnson");
        testClaim.setDateOfLoss(LocalDate.of(2023, 9, 14));
        testClaim.setReportedDate(LocalDate.of(2023, 9, 15));
        testClaim.setDescription("Rear-end collision on Oak St.");
        testClaim.setIncidentType("Collision - Rear End");
        testClaim.setEstimatedAmount(new BigDecimal("4800.00"));
        testClaim.setStatus(Claim.ClaimStatus.OPEN);
        testClaim.setAssignedAdjuster("Mike Chen");
        testClaim.setCreatedAt(LocalDateTime.now());
        testClaim.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // getAllClaims
    // --------------------------------------------------------

    @Test
    public void getAllClaims_ReturnsMappedDTOList() {
        when(claimRepository.findAll()).thenReturn(Arrays.asList(testClaim));

        List<ClaimDTO> result = claimService.getAllClaims();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CL-000001", result.get(0).getClaimNumber());
        verify(claimRepository, times(1)).findAll();
    }

    @Test
    public void getAllClaims_WhenEmpty_ReturnsEmptyList() {
        when(claimRepository.findAll()).thenReturn(Collections.emptyList());

        List<ClaimDTO> result = claimService.getAllClaims();

        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------------
    // getClaimById
    // --------------------------------------------------------

    @Test
    public void getClaimById_WhenExists_ReturnsClaimDTO() {
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));

        ClaimDTO result = claimService.getClaimById(1L);

        assertNotNull(result);
        assertEquals("CL-000001", result.getClaimNumber());
        assertEquals("KP-000001", result.getPolicyNumber());
        assertEquals("Sarah Johnson", result.getClaimantName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getClaimById_WhenNotExists_ThrowsException() {
        when(claimRepository.findById(99L)).thenReturn(Optional.empty());
        claimService.getClaimById(99L);
    }

    // --------------------------------------------------------
    // createClaim
    // --------------------------------------------------------

    @Test
    public void createClaim_AgainstActivePolicy_SavesAndReturnsClaim() {
        ClaimDTO request = new ClaimDTO();
        request.setPolicyId(1L);
        request.setClaimantName("Sarah Johnson");
        request.setDateOfLoss(LocalDate.of(2024, 1, 10));  // Within policy coverage
        request.setDescription("Hail damage to vehicle.");
        request.setIncidentType("Weather - Hail");
        request.setEstimatedAmount(new BigDecimal("3200.00"));

        Claim savedClaim = new Claim();
        savedClaim.setId(6L);
        savedClaim.setClaimNumber("CL-000006");
        savedClaim.setPolicy(testPolicy);
        savedClaim.setClaimantName(request.getClaimantName());
        savedClaim.setDateOfLoss(request.getDateOfLoss());
        savedClaim.setReportedDate(LocalDate.now());
        savedClaim.setDescription(request.getDescription());
        savedClaim.setStatus(Claim.ClaimStatus.OPEN);
        savedClaim.setCreatedAt(LocalDateTime.now());
        savedClaim.setUpdatedAt(LocalDateTime.now());

        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(claimRepository.findMaxClaimSequence()).thenReturn(5);
        when(claimRepository.save(any(Claim.class))).thenReturn(savedClaim);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        ClaimDTO result = claimService.createClaim(request);

        assertNotNull(result);
        assertEquals("CL-000006", result.getClaimNumber());
        assertEquals(Claim.ClaimStatus.OPEN, result.getStatus());
        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createClaim_AgainstCancelledPolicy_ThrowsException() {
        testPolicy.setStatus(Policy.PolicyStatus.CANCELLED);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));

        ClaimDTO request = new ClaimDTO();
        request.setPolicyId(1L);
        request.setClaimantName("Sarah Johnson");
        request.setDateOfLoss(LocalDate.of(2023, 9, 14));
        request.setDescription("Test claim");

        claimService.createClaim(request); // Should throw
    }

    @Test(expected = IllegalArgumentException.class)
    public void createClaim_DateOfLossBeforeEffectiveDate_ThrowsException() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));

        ClaimDTO request = new ClaimDTO();
        request.setPolicyId(1L);
        request.setClaimantName("Sarah Johnson");
        request.setDateOfLoss(LocalDate.of(2022, 1, 1));  // Before policy started 2023-07-01
        request.setDescription("Test claim outside coverage period");

        claimService.createClaim(request); // Should throw
    }

    // --------------------------------------------------------
    // updateClaim - status transitions
    // --------------------------------------------------------

    @Test
    public void updateClaim_ValidTransition_OpenToInReview_Succeeds() {
        testClaim.setStatus(Claim.ClaimStatus.OPEN);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));
        when(claimRepository.save(any(Claim.class))).thenReturn(testClaim);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.IN_REVIEW);
        updateRequest.setAssignedAdjuster("Patricia Williams");

        ClaimDTO result = claimService.updateClaim(1L, updateRequest);

        assertNotNull(result);
        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateClaim_InvalidTransition_OpenToSettled_ThrowsException() {
        testClaim.setStatus(Claim.ClaimStatus.OPEN);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.SETTLED); // Invalid: can't jump OPEN -> SETTLED

        claimService.updateClaim(1L, updateRequest); // Should throw
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateClaim_InvalidTransition_DeniedToApproved_ThrowsException() {
        testClaim.setStatus(Claim.ClaimStatus.DENIED);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.APPROVED); // Can't reverse DENIED -> APPROVED

        claimService.updateClaim(1L, updateRequest); // Should throw
    }

    @Test
    public void updateClaim_ValidTransition_InReviewToApproved_Succeeds() {
        testClaim.setStatus(Claim.ClaimStatus.IN_REVIEW);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(i -> i.getArgument(0));

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.APPROVED);
        updateRequest.setEstimatedAmount(new BigDecimal("4200.00"));

        ClaimDTO result = claimService.updateClaim(1L, updateRequest);

        assertEquals(Claim.ClaimStatus.APPROVED, result.getStatus());
        assertEquals(new BigDecimal("4200.00"), result.getEstimatedAmount());
    }

    @Test
    public void updateClaim_ValidTransition_InReviewToDenied_RecordsDenialReason() {
        testClaim.setStatus(Claim.ClaimStatus.IN_REVIEW);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(i -> i.getArgument(0));

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.DENIED);
        updateRequest.setDenialReason("Damage predates policy inception");

        ClaimDTO result = claimService.updateClaim(1L, updateRequest);

        assertEquals(Claim.ClaimStatus.DENIED, result.getStatus());
        assertEquals("Damage predates policy inception", result.getDenialReason());
    }

    @Test
    public void updateClaim_ValidTransition_ApprovedToSettled_RecordsSettledAmount() {
        testClaim.setStatus(Claim.ClaimStatus.APPROVED);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(i -> i.getArgument(0));

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.SETTLED);
        updateRequest.setSettledAmount(new BigDecimal("3800.00"));

        ClaimDTO result = claimService.updateClaim(1L, updateRequest);

        assertEquals(Claim.ClaimStatus.SETTLED, result.getStatus());
        assertEquals(new BigDecimal("3800.00"), result.getSettledAmount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateClaim_FromTerminalSettledStatus_ThrowsException() {
        testClaim.setStatus(Claim.ClaimStatus.SETTLED);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.IN_REVIEW);

        claimService.updateClaim(1L, updateRequest);
    }

    @Test
    public void updateClaim_WithSameStatus_SkipsTransitionValidation() {
        testClaim.setStatus(Claim.ClaimStatus.SETTLED);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(i -> i.getArgument(0));

        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.SETTLED);
        updateRequest.setIncidentType("Collision");

        ClaimDTO result = claimService.updateClaim(1L, updateRequest);

        assertEquals(Claim.ClaimStatus.SETTLED, result.getStatus());
        assertEquals("Collision", result.getIncidentType());
    }

    @Test
    public void updateClaim_WithOnlyNullFields_LeavesClaimUnchanged() {
        String originalDescription = testClaim.getDescription();
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(i -> i.getArgument(0));

        ClaimDTO result = claimService.updateClaim(1L, new ClaimDTO());

        assertEquals(originalDescription, result.getDescription());
        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateClaim_WhenNotExists_ThrowsResourceNotFound() {
        when(claimRepository.findById(99L)).thenReturn(Optional.empty());

        claimService.updateClaim(99L, new ClaimDTO());
    }

    // --------------------------------------------------------
    // getClaimsByPolicy / getClaimsByStatus / getOpenClaimsForAdjuster
    // --------------------------------------------------------

    @Test
    public void getClaimsByPolicy_ReturnsMappedDTOList() {
        when(claimRepository.findByPolicyId(1L)).thenReturn(Arrays.asList(testClaim));

        List<ClaimDTO> result = claimService.getClaimsByPolicy(1L);

        assertEquals(1, result.size());
        assertEquals(testClaim.getClaimNumber(), result.get(0).getClaimNumber());
    }

    @Test
    public void getClaimsByPolicy_WhenPolicyHasNoClaims_ReturnsEmptyList() {
        when(claimRepository.findByPolicyId(99L)).thenReturn(Collections.emptyList());

        assertTrue(claimService.getClaimsByPolicy(99L).isEmpty());
    }

    @Test
    public void getClaimsByStatus_DelegatesToRepositoryWithStatus() {
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(Arrays.asList(testClaim));

        List<ClaimDTO> result = claimService.getClaimsByStatus(Claim.ClaimStatus.OPEN);

        assertEquals(1, result.size());
        verify(claimRepository, times(1)).findByStatus(Claim.ClaimStatus.OPEN);
    }

    @Test
    public void getOpenClaimsForAdjuster_QueriesOnlyActiveStatuses() {
        when(claimRepository.findByAssignedAdjusterAndStatusIn(
                eq("Patricia Williams"), anyList()))
            .thenReturn(Arrays.asList(testClaim));

        List<ClaimDTO> result = claimService.getOpenClaimsForAdjuster("Patricia Williams");

        assertEquals(1, result.size());

        ArgumentCaptor<List<Claim.ClaimStatus>> statusCaptor = ArgumentCaptor.forClass(List.class);
        verify(claimRepository).findByAssignedAdjusterAndStatusIn(
            eq("Patricia Williams"), statusCaptor.capture());
        List<Claim.ClaimStatus> statuses = statusCaptor.getValue();
        assertEquals(3, statuses.size());
        assertTrue(statuses.contains(Claim.ClaimStatus.OPEN));
        assertTrue(statuses.contains(Claim.ClaimStatus.IN_REVIEW));
        assertTrue(statuses.contains(Claim.ClaimStatus.APPROVED));
        assertTrue(!statuses.contains(Claim.ClaimStatus.SETTLED));
    }

    @Test
    public void getOpenClaimsForAdjuster_WhenNoAssignments_ReturnsEmptyList() {
        when(claimRepository.findByAssignedAdjusterAndStatusIn(eq("Unassigned"), anyList()))
            .thenReturn(Collections.emptyList());

        assertTrue(claimService.getOpenClaimsForAdjuster("Unassigned").isEmpty());
    }
}
