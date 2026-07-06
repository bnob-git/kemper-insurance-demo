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

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for {@link DashboardController}.
 *
 * LEGACY: JUnit 4 + standalone MockMvc. The controller aggregates repository
 * results directly, so the repositories are mocked here.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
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

    @Test
    public void getDashboardSummary_AggregatesAllSections() throws Exception {
        // ---- Policy stats ----
        when(policyRepository.count()).thenReturn(10L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE))
            .thenReturn(Arrays.asList(new Policy(), new Policy(), new Policy())); // 3
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING))
            .thenReturn(Collections.singletonList(new Policy())); // 1
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED))
            .thenReturn(Collections.emptyList()); // 0
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.singletonList(new Policy())); // 1
        when(policyRepository.countByCoverageType())
            .thenReturn(Collections.<Object[]>singletonList(
                new Object[]{Policy.CoverageType.AUTO, 4L}));

        // ---- Claim stats ----
        when(claimRepository.count()).thenReturn(5L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN))
            .thenReturn(Arrays.asList(new Claim(), new Claim())); // 2
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW))
            .thenReturn(Collections.singletonList(new Claim())); // 1
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED))
            .thenReturn(Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED))
            .thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("12500.00"));

        // ---- User stats ----
        when(userRepository.count()).thenReturn(8L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT))
            .thenReturn(Arrays.asList(new User(), new User())); // 2
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER))
            .thenReturn(Collections.singletonList(new User())); // 1

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(10)))
               .andExpect(jsonPath("$.data.policies.active", is(3)))
               .andExpect(jsonPath("$.data.policies.pending", is(1)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(1)))
               .andExpect(jsonPath("$.data.claims.total", is(5)))
               .andExpect(jsonPath("$.data.claims.open", is(2)))
               .andExpect(jsonPath("$.data.claims.inReview", is(1)))
               .andExpect(jsonPath("$.data.users.total", is(8)))
               .andExpect(jsonPath("$.data.users.agents", is(2)))
               .andExpect(jsonPath("$.data.users.customers", is(1)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(4)));
    }
}
