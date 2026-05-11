package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for {@link DashboardController}.
 *
 * Verifies that aggregate stats from policy, claim, and user repositories
 * are mapped into the expected JSON shape returned by GET /api/dashboard/summary.
 *
 * LEGACY: JUnit 4 + MockMvc standalone setup. @PreAuthorize is not evaluated.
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
    private ObjectMapper objectMapper;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    public void getDashboardSummary_AggregatesPolicyClaimAndUserStats() throws Exception {
        // ---- Policy stats ----
        when(policyRepository.count()).thenReturn(42L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE))
            .thenReturn(Arrays.asList(new Policy(), new Policy(), new Policy())); // 3
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING))
            .thenReturn(Arrays.asList(new Policy())); // 1
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED))
            .thenReturn(Collections.emptyList()); // 0
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Arrays.asList(new Policy(), new Policy())); // 2

        // ---- Claim stats ----
        when(claimRepository.count()).thenReturn(15L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN))
            .thenReturn(Arrays.asList(new Claim())); // 1
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW))
            .thenReturn(Arrays.asList(new Claim(), new Claim())); // 2
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED))
            .thenReturn(Collections.emptyList()); // 0
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED))
            .thenReturn(Collections.emptyList()); // 0
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("123456.78"));

        // ---- User stats ----
        when(userRepository.count()).thenReturn(100L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT))
            .thenReturn(Arrays.asList(new User(), new User(), new User())); // 3
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER))
            .thenReturn(Arrays.asList(new User())); // 1

        // ---- Coverage breakdown ----
        List<Object[]> coverageRows = Arrays.asList(
            new Object[]{Policy.CoverageType.AUTO, 10L},
            new Object[]{Policy.CoverageType.HOME, 5L},
            new Object[]{Policy.CoverageType.LIFE, 3L}
        );
        when(policyRepository.countByCoverageType()).thenReturn(coverageRows);

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               // Policy stats
               .andExpect(jsonPath("$.data.policies.total",                 is(42)))
               .andExpect(jsonPath("$.data.policies.active",                is(3)))
               .andExpect(jsonPath("$.data.policies.pending",               is(1)))
               .andExpect(jsonPath("$.data.policies.expired",               is(0)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days",    is(2)))
               // Claim stats
               .andExpect(jsonPath("$.data.claims.total",        is(15)))
               .andExpect(jsonPath("$.data.claims.open",         is(1)))
               .andExpect(jsonPath("$.data.claims.inReview",     is(2)))
               .andExpect(jsonPath("$.data.claims.settled",      is(0)))
               .andExpect(jsonPath("$.data.claims.denied",       is(0)))
               .andExpect(jsonPath("$.data.claims.openExposure", is(123456.78)))
               // User stats
               .andExpect(jsonPath("$.data.users.total",     is(100)))
               .andExpect(jsonPath("$.data.users.agents",    is(3)))
               .andExpect(jsonPath("$.data.users.customers", is(1)))
               // Coverage breakdown
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(10)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.HOME", is(5)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.LIFE", is(3)));

        verify(policyRepository, times(1)).count();
        verify(claimRepository, times(1)).count();
        verify(userRepository, times(1)).count();
        verify(policyRepository, times(1)).findExpiringBetween(any(LocalDate.class), any(LocalDate.class));
        verify(claimRepository, times(1)).sumOpenEstimatedAmounts();
        verify(userRepository, times(1)).findByRoleAndActiveTrue(eq(User.Role.AGENT));
        verify(userRepository, times(1)).findByRoleAndActiveTrue(eq(User.Role.CUSTOMER));
    }

    @Test
    public void getDashboardSummary_WithEmptyData_ReturnsZeroes() throws Exception {
        when(policyRepository.count()).thenReturn(0L);
        when(policyRepository.findByStatus(any())).thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.emptyList());
        when(claimRepository.count()).thenReturn(0L);
        when(claimRepository.findByStatus(any())).thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(BigDecimal.ZERO);
        when(userRepository.count()).thenReturn(0L);
        when(userRepository.findByRoleAndActiveTrue(any(User.Role.class)))
            .thenReturn(Collections.emptyList());
        when(policyRepository.countByCoverageType()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.policies.total",     is(0)))
               .andExpect(jsonPath("$.data.claims.total",       is(0)))
               .andExpect(jsonPath("$.data.users.total",        is(0)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(0)));
    }
}
