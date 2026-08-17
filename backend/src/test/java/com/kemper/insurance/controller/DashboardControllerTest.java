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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for DashboardController aggregation logic.
 *
 * LEGACY: Aggregation lives in the controller and repositories are injected
 * directly, so this test mocks repositories rather than a service.
 * Migration: extract a DashboardService and unit test it directly.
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

    private void stubPolicies(int active, int pending, int expired, int expiringSoon, long total) {
        when(policyRepository.count()).thenReturn(total);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE)).thenReturn(policies(active));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(policies(pending));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(policies(expired));
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(policies(expiringSoon));
        when(policyRepository.countByCoverageType()).thenReturn(Collections.<Object[]>emptyList());
    }

    private void stubClaims(int open, int inReview, int settled, int denied, long total,
                            BigDecimal exposure) {
        when(claimRepository.count()).thenReturn(total);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(claims(open));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(claims(inReview));
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(claims(settled));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(claims(denied));
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(exposure);
    }

    private void stubUsers(long total, int agents, int customers) {
        when(userRepository.count()).thenReturn(total);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT))
            .thenReturn(usersOf(agents));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER))
            .thenReturn(usersOf(customers));
    }

    private List<User> usersOf(int count) {
        User[] result = new User[count];
        for (int i = 0; i < count; i++) {
            result[i] = new User();
        }
        return Arrays.asList(result);
    }

    // --------------------------------------------------------
    // GET /api/dashboard/summary
    // --------------------------------------------------------

    @Test
    public void testSummaryAggregatesPolicyStats() throws Exception {
        stubPolicies(5, 2, 1, 3, 10L);
        stubClaims(4, 1, 2, 1, 8L, new BigDecimal("15000.50"));
        stubUsers(12L, 3, 7);

        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.data.policies.total", is(10)))
            .andExpect(jsonPath("$.data.policies.active", is(5)))
            .andExpect(jsonPath("$.data.policies.pending", is(2)))
            .andExpect(jsonPath("$.data.policies.expired", is(1)))
            .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(3)));
    }

    @Test
    public void testSummaryAggregatesClaimStats() throws Exception {
        stubPolicies(0, 0, 0, 0, 0L);
        stubClaims(4, 1, 2, 1, 8L, new BigDecimal("15000.50"));
        stubUsers(0L, 0, 0);

        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.claims.total", is(8)))
            .andExpect(jsonPath("$.data.claims.open", is(4)))
            .andExpect(jsonPath("$.data.claims.inReview", is(1)))
            .andExpect(jsonPath("$.data.claims.settled", is(2)))
            .andExpect(jsonPath("$.data.claims.denied", is(1)))
            .andExpect(jsonPath("$.data.claims.openExposure", is(15000.50)));
    }

    @Test
    public void testSummaryAggregatesUserStats() throws Exception {
        stubPolicies(0, 0, 0, 0, 0L);
        stubClaims(0, 0, 0, 0, 0L, BigDecimal.ZERO);
        stubUsers(12L, 3, 7);

        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.users.total", is(12)))
            .andExpect(jsonPath("$.data.users.agents", is(3)))
            .andExpect(jsonPath("$.data.users.customers", is(7)));
    }

    @Test
    public void testSummaryMapsCoverageTypeBreakdown() throws Exception {
        stubPolicies(0, 0, 0, 0, 0L);
        stubClaims(0, 0, 0, 0, 0L, BigDecimal.ZERO);
        stubUsers(0L, 0, 0);
        List<Object[]> rows = Arrays.asList(
            new Object[]{Policy.CoverageType.AUTO, 4L},
            new Object[]{Policy.CoverageType.HOME, 2}
        );
        when(policyRepository.countByCoverageType()).thenReturn(rows);

        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(4)))
            .andExpect(jsonPath("$.data.coverageTypeBreakdown.HOME", is(2)));
    }

    @Test
    public void testSummaryWithNoDataReturnsZeroes() throws Exception {
        stubPolicies(0, 0, 0, 0, 0L);
        stubClaims(0, 0, 0, 0, 0L, BigDecimal.ZERO);
        stubUsers(0L, 0, 0);

        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.policies.total", is(0)))
            .andExpect(jsonPath("$.data.claims.total", is(0)))
            .andExpect(jsonPath("$.data.users.total", is(0)))
            .andExpect(jsonPath("$.data.coverageTypeBreakdown").isEmpty());
    }

    @Test
    public void testSummaryHandlesNullOpenExposure() throws Exception {
        stubPolicies(0, 0, 0, 0, 0L);
        stubClaims(0, 0, 0, 0, 0L, null);
        stubUsers(0L, 0, 0);

        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.claims.openExposure").doesNotExist());
    }
}
