package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.PolicyDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.PolicyRepository;
import com.kemper.insurance.repository.UserRepository;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for PolicyService.
 *
 * LEGACY: JUnit 4 (@RunWith, @Before, @Test, org.junit.Assert.*).
 *
 * Migration to JUnit 5:
 *   - @RunWith(MockitoJUnitRunner.class)    → @ExtendWith(MockitoExtension.class)
 *   - @Before                              → @BeforeEach
 *   - @Test (org.junit.Test)               → @Test (org.junit.jupiter.api.Test)
 *   - org.junit.Assert.assertEquals()      → org.junit.jupiter.api.Assertions.assertEquals()
 *   - org.junit.Assert.assertNotNull()     → org.junit.jupiter.api.Assertions.assertNotNull()
 *   - expected = X.class in @Test          → assertThrows() in JUnit 5
 *
 * LEGACY: Manual SecurityContext mock setup.
 * Migration: Use @WithMockUser (Spring Security Test) in @SpringBootTest tests.
 *
 * LEGACY: MockitoJUnitRunner.Silent used to suppress "unnecessary stubbing" warnings
 * that arise from the shared @Before stub setup across tests that don't exercise
 * all stubs. Migration: JUnit 5 + @ExtendWith(MockitoExtension.class) with
 * per-test setup is cleaner and avoids this issue.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private PolicyService policyService;

    private User testUser;
    private Policy testPolicy;
    private PolicyDTO testPolicyDTO;

    // LEGACY: @Before (JUnit 4) — Migration: @BeforeEach (JUnit 5)
    @Before
    public void setUp() {
        // Set up a mock SecurityContext (avoids NPE in getCurrentUserEmail())
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("j.martinez@kemper.com");
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        // Test user
        testUser = new User();
        testUser.setId(3L);
        testUser.setEmail("sarah.johnson@email.com");
        testUser.setFirstName("Sarah");
        testUser.setLastName("Johnson");
        testUser.setRole(User.Role.CUSTOMER);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        // Test policy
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
        testPolicy.setCoverageAmount(new BigDecimal("100000.00"));
        testPolicy.setCreatedAt(LocalDateTime.now());
        testPolicy.setUpdatedAt(LocalDateTime.now());

        // DTO representation
        testPolicyDTO = PolicyDTO.fromEntity(testPolicy);
    }

    // --------------------------------------------------------
    // getAllPolicies
    // --------------------------------------------------------

    @Test
    public void getAllPolicies_ReturnsMappedDTOList() {
        when(policyRepository.findAll()).thenReturn(Arrays.asList(testPolicy));

        List<PolicyDTO> result = policyService.getAllPolicies();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("KP-000001", result.get(0).getPolicyNumber());
        assertEquals(Policy.CoverageType.AUTO, result.get(0).getCoverageType());
        verify(policyRepository, times(1)).findAll();
    }

    @Test
    public void getAllPolicies_WhenEmpty_ReturnsEmptyList() {
        when(policyRepository.findAll()).thenReturn(Collections.emptyList());

        List<PolicyDTO> result = policyService.getAllPolicies();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------------
    // getPolicyById
    // --------------------------------------------------------

    @Test
    public void getPolicyById_WhenExists_ReturnsPolicyDTO() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));

        PolicyDTO result = policyService.getPolicyById(1L);

        assertNotNull(result);
        assertEquals(Long.valueOf(1L), result.getId());
        assertEquals("KP-000001", result.getPolicyNumber());
        assertEquals("Sarah Johnson", result.getPolicyHolderName());
    }

    // LEGACY: expected = X.class parameter on @Test
    // Migration: assertThrows(ResourceNotFoundException.class, () -> policyService.getPolicyById(99L))
    @Test(expected = ResourceNotFoundException.class)
    public void getPolicyById_WhenNotExists_ThrowsResourceNotFoundException() {
        when(policyRepository.findById(99L)).thenReturn(Optional.empty());

        policyService.getPolicyById(99L); // Should throw
    }

    // --------------------------------------------------------
    // createPolicy
    // --------------------------------------------------------

    @Test
    public void createPolicy_WithValidDTO_SavesPolicyAndReturnsDTO() {
        PolicyDTO createRequest = new PolicyDTO();
        createRequest.setPolicyHolderId(3L);
        createRequest.setCoverageType(Policy.CoverageType.HOME);
        createRequest.setEffectiveDate(LocalDate.of(2024, 3, 1));
        createRequest.setExpirationDate(LocalDate.of(2025, 3, 1));
        createRequest.setPremium(new BigDecimal("215.00"));
        createRequest.setDeductible(new BigDecimal("1500.00"));
        createRequest.setCoverageAmount(new BigDecimal("450000.00"));

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(policyRepository.findMaxPolicySequence()).thenReturn(8);  // Next will be KP-000009

        // Simulate save returning the entity back
        Policy savedPolicy = new Policy();
        savedPolicy.setId(9L);
        savedPolicy.setPolicyNumber("KP-000009");
        savedPolicy.setPolicyHolder(testUser);
        savedPolicy.setCoverageType(Policy.CoverageType.HOME);
        savedPolicy.setEffectiveDate(createRequest.getEffectiveDate());
        savedPolicy.setExpirationDate(createRequest.getExpirationDate());
        savedPolicy.setPremium(createRequest.getPremium());
        savedPolicy.setDeductible(createRequest.getDeductible());
        savedPolicy.setStatus(Policy.PolicyStatus.PENDING);
        savedPolicy.setCreatedAt(LocalDateTime.now());
        savedPolicy.setUpdatedAt(LocalDateTime.now());

        when(policyRepository.save(any(Policy.class))).thenReturn(savedPolicy);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        PolicyDTO result = policyService.createPolicy(createRequest);

        assertNotNull(result);
        assertEquals("KP-000009", result.getPolicyNumber());
        assertEquals(Policy.PolicyStatus.PENDING, result.getStatus());
        verify(policyRepository, times(1)).save(any(Policy.class));
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void createPolicy_WhenPolicyHolderNotFound_ThrowsException() {
        PolicyDTO dto = new PolicyDTO();
        dto.setPolicyHolderId(999L);
        dto.setCoverageType(Policy.CoverageType.AUTO);
        dto.setEffectiveDate(LocalDate.of(2024, 1, 1));
        dto.setExpirationDate(LocalDate.of(2025, 1, 1));
        dto.setPremium(new BigDecimal("100.00"));
        dto.setDeductible(new BigDecimal("500.00"));

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        policyService.createPolicy(dto); // Should throw
    }

    @Test(expected = IllegalArgumentException.class)
    public void createPolicy_WhenEffectiveDateAfterExpiration_ThrowsException() {
        PolicyDTO dto = new PolicyDTO();
        dto.setPolicyHolderId(3L);
        dto.setCoverageType(Policy.CoverageType.AUTO);
        dto.setEffectiveDate(LocalDate.of(2025, 1, 1));   // AFTER expiration
        dto.setExpirationDate(LocalDate.of(2024, 1, 1)); // BEFORE effective
        dto.setPremium(new BigDecimal("100.00"));
        dto.setDeductible(new BigDecimal("500.00"));

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));

        policyService.createPolicy(dto); // Should throw
    }

    // --------------------------------------------------------
    // updatePolicy
    // --------------------------------------------------------

    @Test
    public void updatePolicy_StatusChange_WritesAuditLog() {
        PolicyDTO updateRequest = new PolicyDTO();
        updateRequest.setStatus(Policy.PolicyStatus.CANCELLED);

        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        policyService.updatePolicy(1L, updateRequest);

        // Verify 2 audit log entries: one for status change + one for update
        // LEGACY: Counting exact audit log invocations — brittle. Migration: use @Spy or event-based approach.
        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(2)).save(auditCaptor.capture());

        List<AuditLog> savedLogs = auditCaptor.getAllValues();
        boolean hasStatusChange = savedLogs.stream()
            .anyMatch(log -> "STATUS_CHANGE".equals(log.getAction()));
        assertTrue("Expected STATUS_CHANGE audit entry", hasStatusChange);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updatePolicy_WhenNotExists_ThrowsException() {
        when(policyRepository.findById(99L)).thenReturn(Optional.empty());
        policyService.updatePolicy(99L, new PolicyDTO());
    }

    // --------------------------------------------------------
    // deletePolicy (soft cancel)
    // --------------------------------------------------------

    @Test
    public void deletePolicy_WhenExists_SetsStatusToCancelled() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        policyService.deletePolicy(1L);

        ArgumentCaptor<Policy> policyCaptor = ArgumentCaptor.forClass(Policy.class);
        verify(policyRepository, times(1)).save(policyCaptor.capture());
        assertEquals(Policy.PolicyStatus.CANCELLED, policyCaptor.getValue().getStatus());
    }

    @Test
    public void deletePolicy_NeverCallsRepositoryDelete() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        policyService.deletePolicy(1L);

        // LEGACY: Verifies soft-delete (status change) vs hard delete
        verify(policyRepository, never()).delete(any(Policy.class));
        verify(policyRepository, never()).deleteById(any());
    }

    @Test
    public void getPolicyByNumber_WhenExists_ReturnsPolicy() {
        when(policyRepository.findByPolicyNumber("KP-000001"))
            .thenReturn(Optional.of(testPolicy));

        PolicyDTO result = policyService.getPolicyByNumber("KP-000001");

        assertEquals(Long.valueOf(1L), result.getId());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getPolicyByNumber_WhenMissing_ThrowsException() {
        when(policyRepository.findByPolicyNumber("KP-999999")).thenReturn(Optional.empty());

        policyService.getPolicyByNumber("KP-999999");
    }

    @Test
    public void getPoliciesByHolder_ReturnsMappedPolicies() {
        when(policyRepository.findByPolicyHolderId(3L))
            .thenReturn(Collections.singletonList(testPolicy));

        List<PolicyDTO> result = policyService.getPoliciesByHolder(3L);

        assertEquals(1, result.size());
        assertEquals("KP-000001", result.get(0).getPolicyNumber());
    }

    @Test
    public void getPoliciesExpiringWithinDays_UsesRequestedWindow() {
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.singletonList(testPolicy));

        List<PolicyDTO> result = policyService.getPoliciesExpiringWithinDays(30);

        ArgumentCaptor<LocalDate> start = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> end = ArgumentCaptor.forClass(LocalDate.class);
        verify(policyRepository).findExpiringBetween(start.capture(), end.capture());
        assertEquals(LocalDate.now(), start.getValue());
        assertEquals(LocalDate.now().plusDays(30), end.getValue());
        assertEquals(1, result.size());
    }

    @Test
    public void createPolicy_WithNoExistingPolicies_GeneratesFirstNumber() {
        PolicyDTO dto = new PolicyDTO();
        dto.setPolicyHolderId(3L);
        dto.setCoverageType(Policy.CoverageType.AUTO);
        dto.setEffectiveDate(LocalDate.of(2026, 1, 1));
        dto.setExpirationDate(LocalDate.of(2027, 1, 1));
        dto.setPremium(new BigDecimal("120.00"));
        dto.setDeductible(new BigDecimal("500.00"));
        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(policyRepository.findMaxPolicySequence()).thenReturn(null);
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> {
            Policy saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        PolicyDTO result = policyService.createPolicy(dto);

        assertEquals("KP-000001", result.getPolicyNumber());
        assertEquals(Policy.PolicyStatus.PENDING, result.getStatus());
    }

    @Test
    public void createPolicy_AuditFailureDoesNotFailBusinessOperation() {
        PolicyDTO dto = new PolicyDTO();
        dto.setPolicyHolderId(3L);
        dto.setCoverageType(Policy.CoverageType.AUTO);
        dto.setEffectiveDate(LocalDate.of(2026, 1, 1));
        dto.setExpirationDate(LocalDate.of(2027, 1, 1));
        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(policyRepository.findMaxPolicySequence()).thenReturn(1);
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> {
            Policy saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });
        doThrow(new RuntimeException("audit unavailable"))
            .when(auditLogRepository).save(any(AuditLog.class));

        assertNotNull(policyService.createPolicy(dto));
    }

    @Test
    public void updatePolicy_AllMutableFields_AreApplied() {
        PolicyDTO dto = new PolicyDTO();
        dto.setCoverageType(Policy.CoverageType.COMMERCIAL);
        dto.setEffectiveDate(LocalDate.of(2024, 1, 1));
        dto.setExpirationDate(LocalDate.of(2026, 1, 1));
        dto.setPremium(new BigDecimal("999.00"));
        dto.setDeductible(new BigDecimal("2500.00"));
        dto.setCoverageAmount(new BigDecimal("750000.00"));
        dto.setNotes("Updated notes");
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PolicyDTO result = policyService.updatePolicy(1L, dto);

        assertEquals(Policy.CoverageType.COMMERCIAL, result.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), result.getEffectiveDate());
        assertEquals(LocalDate.of(2026, 1, 1), result.getExpirationDate());
        assertEquals(new BigDecimal("999.00"), result.getPremium());
        assertEquals(new BigDecimal("2500.00"), result.getDeductible());
        assertEquals(new BigDecimal("750000.00"), result.getCoverageAmount());
        assertEquals("Updated notes", result.getNotes());
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void updatePolicy_WithInvalidResultingDateRange_ThrowsException() {
        PolicyDTO dto = new PolicyDTO();
        dto.setEffectiveDate(testPolicy.getExpirationDate().plusDays(1));
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));

        policyService.updatePolicy(1L, dto);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deletePolicy_WhenMissing_ThrowsException() {
        when(policyRepository.findById(99L)).thenReturn(Optional.empty());

        policyService.deletePolicy(99L);
    }

    @Test
    public void deletePolicy_WithoutAuthenticatedUser_AuditsAsSystem() {
        SecurityContextHolder.clearContext();
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);

        policyService.deletePolicy(1L);

        ArgumentCaptor<AuditLog> auditLog = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditLog.capture());
        assertEquals("system", auditLog.getValue().getPerformedBy());
    }
}
