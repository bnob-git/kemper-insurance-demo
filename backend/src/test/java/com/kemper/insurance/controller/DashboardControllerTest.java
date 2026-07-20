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
 * Unit tests for {@link DashboardController} using standalone MockMvc.
 *
 * LEGACY: JUnit 4 + Mockito; the controller talks to repositories directly
 * (an anti-pattern the migration notes call out), so those repositories are mocked here.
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

    private List<Policy> policies(int n) {
        return Collections.nCopies(n, new Policy());
    }

    private List<Claim> claims(int n) {
        return Collections.nCopies(n, new Claim());
    }

    private List<User> users(int n) {
        return Collections.nCopies(n, new User());
    }

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController).build();

        // Policy stats
        when(policyRepository.count()).thenReturn(12L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE)).thenReturn(policies(7));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(policies(3));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(policies(2));
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(policies(1));
        when(policyRepository.countByCoverageType()).thenReturn(Arrays.asList(
            new Object[]{Policy.CoverageType.AUTO, 5L},
            new Object[]{Policy.CoverageType.HOME, 4L}
        ));

        // Claim stats
        when(claimRepository.count()).thenReturn(6L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(claims(2));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(claims(1));
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(claims(2));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(claims(1));
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("15000.00"));

        // User stats
        when(userRepository.count()).thenReturn(9L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT)).thenReturn(users(3));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER)).thenReturn(users(5));
    }

    @Test
    public void getDashboardSummary_AggregatesAllSections() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(12)))
               .andExpect(jsonPath("$.data.policies.active", is(7)))
               .andExpect(jsonPath("$.data.policies.pending", is(3)))
               .andExpect(jsonPath("$.data.policies.expired", is(2)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(1)))
               .andExpect(jsonPath("$.data.claims.total", is(6)))
               .andExpect(jsonPath("$.data.claims.open", is(2)))
               .andExpect(jsonPath("$.data.claims.inReview", is(1)))
               .andExpect(jsonPath("$.data.claims.settled", is(2)))
               .andExpect(jsonPath("$.data.claims.denied", is(1)))
               .andExpect(jsonPath("$.data.users.total", is(9)))
               .andExpect(jsonPath("$.data.users.agents", is(3)))
               .andExpect(jsonPath("$.data.users.customers", is(5)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(5)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.HOME", is(4)));
    }
}
