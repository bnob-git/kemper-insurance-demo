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
import static org.hamcrest.Matchers.nullValue;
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
 * The controller aggregates repository results inline, so every repository call is
 * stubbed and the assembled summary map is asserted through the JSON response.
 *
 * LEGACY: JUnit 4 + standalone MockMvc; controller talks to repositories directly and
 * returns a raw Map. Migration: extract a DashboardService returning a typed DTO, then
 * test the service directly.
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

    private List<Policy> policies(int count) {
        Policy[] result = new Policy[count];
        for (int i = 0; i < count; i++) {
            result[i] = new Policy();
        }
        return Arrays.asList(result);
    }

    private List<Claim> claims(int count) {
        Claim[] result = new Claim[count];
        for (int i = 0; i < count; i++) {
            result[i] = new Claim();
        }
        return Arrays.asList(result);
    }

    private List<User> users(int count) {
        User[] result = new User[count];
        for (int i = 0; i < count; i++) {
            result[i] = new User();
        }
        return Arrays.asList(result);
    }

    private void stubFullDashboard() {
        when(policyRepository.count()).thenReturn(12L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE)).thenReturn(policies(7));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(policies(3));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(policies(2));
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(policies(4));
        when(policyRepository.countByCoverageType()).thenReturn(Arrays.asList(
            new Object[]{Policy.CoverageType.AUTO, 8L},
            new Object[]{Policy.CoverageType.HOME, 4L}
        ));

        when(claimRepository.count()).thenReturn(9L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(claims(3));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(claims(2));
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(claims(3));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(claims(1));
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("15750.00"));

        when(userRepository.count()).thenReturn(20L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT)).thenReturn(users(5));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER)).thenReturn(users(14));
    }

    // --------------------------------------------------------
    // GET /api/dashboard/summary
    // --------------------------------------------------------

    @Test
    public void getDashboardSummary_ReturnsPolicyStats() throws Exception {
        stubFullDashboard();

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(12)))
               .andExpect(jsonPath("$.data.policies.active", is(7)))
               .andExpect(jsonPath("$.data.policies.pending", is(3)))
               .andExpect(jsonPath("$.data.policies.expired", is(2)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(4)));
    }

    @Test
    public void getDashboardSummary_ReturnsClaimStats() throws Exception {
        stubFullDashboard();

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.claims.total", is(9)))
               .andExpect(jsonPath("$.data.claims.open", is(3)))
               .andExpect(jsonPath("$.data.claims.inReview", is(2)))
               .andExpect(jsonPath("$.data.claims.settled", is(3)))
               .andExpect(jsonPath("$.data.claims.denied", is(1)))
               .andExpect(jsonPath("$.data.claims.openExposure", is(15750.00)));
    }

    @Test
    public void getDashboardSummary_ReturnsUserStats() throws Exception {
        stubFullDashboard();

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.users.total", is(20)))
               .andExpect(jsonPath("$.data.users.agents", is(5)))
               .andExpect(jsonPath("$.data.users.customers", is(14)));
    }

    @Test
    public void getDashboardSummary_ReturnsCoverageTypeBreakdown() throws Exception {
        stubFullDashboard();

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(8)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.HOME", is(4)));
    }

    @Test
    public void getDashboardSummary_QueriesExpiryWindowStartingToday() throws Exception {
        stubFullDashboard();

        mockMvc.perform(get("/api/dashboard/summary")).andExpect(status().isOk());

        verify(policyRepository, times(1))
            .findExpiringBetween(LocalDate.now(), LocalDate.now().plusDays(30));
    }

    @Test
    public void getDashboardSummary_WithNoData_ReturnsZeroedCounts() throws Exception {
        when(policyRepository.count()).thenReturn(0L);
        when(policyRepository.findByStatus(any(Policy.PolicyStatus.class)))
            .thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.emptyList());
        when(policyRepository.countByCoverageType()).thenReturn(Collections.emptyList());
        when(claimRepository.count()).thenReturn(0L);
        when(claimRepository.findByStatus(any(Claim.ClaimStatus.class)))
            .thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(null);
        when(userRepository.count()).thenReturn(0L);
        when(userRepository.findByRoleAndActiveTrue(any(User.Role.class)))
            .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(0)))
               .andExpect(jsonPath("$.data.claims.total", is(0)))
               .andExpect(jsonPath("$.data.users.total", is(0)))
               .andExpect(jsonPath("$.data.claims.openExposure", is(nullValue())))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown").isEmpty());
    }
}
