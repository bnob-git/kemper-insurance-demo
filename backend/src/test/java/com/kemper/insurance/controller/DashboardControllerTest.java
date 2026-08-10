package com.kemper.insurance.controller;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.ClaimRepository;
import com.kemper.insurance.repository.PolicyRepository;
import com.kemper.insurance.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for DashboardController.
 *
 * LEGACY: JUnit 4 + standalone MockMvc — see PolicyControllerTest for migration notes.
 * The controller talks to repositories directly, so repositories are mocked here.
 */
@RunWith(MockitoJUnitRunner.class)
public class DashboardControllerTest {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DashboardController dashboardController;

    private MockMvc mockMvc;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController).build();
    }

    // --------------------------------------------------------
    // GET /api/dashboard/summary
    // --------------------------------------------------------

    @Test
    public void getDashboardSummary_AggregatesPolicyClaimAndUserStats() throws Exception {
        stubPopulatedRepositories();

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(12)))
               .andExpect(jsonPath("$.data.policies.active", is(2)))
               .andExpect(jsonPath("$.data.policies.pending", is(1)))
               .andExpect(jsonPath("$.data.policies.expired", is(0)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(1)))
               .andExpect(jsonPath("$.data.claims.total", is(5)))
               .andExpect(jsonPath("$.data.claims.open", is(2)))
               .andExpect(jsonPath("$.data.claims.inReview", is(1)))
               .andExpect(jsonPath("$.data.claims.settled", is(1)))
               .andExpect(jsonPath("$.data.claims.denied", is(0)))
               .andExpect(jsonPath("$.data.claims.openExposure", is(15000.00)))
               .andExpect(jsonPath("$.data.users.total", is(8)))
               .andExpect(jsonPath("$.data.users.agents", is(2)))
               .andExpect(jsonPath("$.data.users.customers", is(3)));
    }

    @Test
    public void getDashboardSummary_MapsCoverageTypeBreakdown() throws Exception {
        stubPopulatedRepositories();

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(7)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.HOME", is(5)));
    }

    @Test
    public void getDashboardSummary_WithNoData_ReturnsZeroedStats() throws Exception {
        when(policyRepository.count()).thenReturn(0L);
        when(policyRepository.findByStatus(any(Policy.PolicyStatus.class)))
            .thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.emptyList());
        when(policyRepository.countByCoverageType()).thenReturn(Collections.emptyList());
        when(claimRepository.count()).thenReturn(0L);
        when(claimRepository.findByStatus(any(Claim.ClaimStatus.class)))
            .thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(BigDecimal.ZERO);
        when(userRepository.count()).thenReturn(0L);
        when(userRepository.findByRoleAndActiveTrue(any(User.Role.class)))
            .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.policies.total", is(0)))
               .andExpect(jsonPath("$.data.claims.total", is(0)))
               .andExpect(jsonPath("$.data.claims.openExposure", is(0)))
               .andExpect(jsonPath("$.data.users.total", is(0)));
    }

    @Test
    public void getDashboardSummary_QueriesEachPolicyStatusExactlyOnce() throws Exception {
        stubPopulatedRepositories();

        mockMvc.perform(get("/api/dashboard/summary")).andExpect(status().isOk());

        verify(policyRepository, times(1)).findByStatus(Policy.PolicyStatus.ACTIVE);
        verify(policyRepository, times(1)).findByStatus(Policy.PolicyStatus.PENDING);
        verify(policyRepository, times(1)).findByStatus(Policy.PolicyStatus.EXPIRED);
        verify(claimRepository, times(1)).findByStatus(Claim.ClaimStatus.OPEN);
        verify(claimRepository, times(1)).findByStatus(Claim.ClaimStatus.IN_REVIEW);
        verify(claimRepository, times(1)).findByStatus(Claim.ClaimStatus.SETTLED);
        verify(claimRepository, times(1)).findByStatus(Claim.ClaimStatus.DENIED);
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private void stubPopulatedRepositories() {
        Policy policy = new Policy();
        Claim claim = new Claim();
        User user = new User();

        when(policyRepository.count()).thenReturn(12L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE))
            .thenReturn(Arrays.asList(policy, policy));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING))
            .thenReturn(Collections.singletonList(policy));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED))
            .thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.singletonList(policy));

        List<Object[]> coverageRows = Arrays.asList(
            new Object[]{Policy.CoverageType.AUTO, 7L},
            new Object[]{Policy.CoverageType.HOME, 5L});
        when(policyRepository.countByCoverageType()).thenReturn(coverageRows);

        when(claimRepository.count()).thenReturn(5L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN))
            .thenReturn(Arrays.asList(claim, claim));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW))
            .thenReturn(Collections.singletonList(claim));
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED))
            .thenReturn(Collections.singletonList(claim));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED))
            .thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("15000.00"));

        when(userRepository.count()).thenReturn(8L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT))
            .thenReturn(Arrays.asList(user, user));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER))
            .thenReturn(Arrays.asList(user, user, user));
    }
}
