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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

    @Test
    public void getDashboardSummary_ReturnsAggregatedStats() throws Exception {
        when(policyRepository.count()).thenReturn(10L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE)).thenReturn(
            Arrays.asList(new Policy(), new Policy(), new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(
            Arrays.asList(new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(
            Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Arrays.asList(new Policy()));

        when(claimRepository.count()).thenReturn(5L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(
            Arrays.asList(new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(
            Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(
            Arrays.asList(new Claim(), new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(
            Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("15000.00"));

        when(userRepository.count()).thenReturn(8L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT)).thenReturn(
            Arrays.asList(new User()));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER)).thenReturn(
            Arrays.asList(new User(), new User()));

        List<Object[]> coverageRows = new ArrayList<>();
        coverageRows.add(new Object[]{"AUTO", 5L});
        coverageRows.add(new Object[]{"HOME", 3L});
        when(policyRepository.countByCoverageType()).thenReturn(coverageRows);

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(10)))
               .andExpect(jsonPath("$.data.policies.active", is(3)))
               .andExpect(jsonPath("$.data.policies.pending", is(1)))
               .andExpect(jsonPath("$.data.policies.expired", is(0)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(1)))
               .andExpect(jsonPath("$.data.claims.total", is(5)))
               .andExpect(jsonPath("$.data.claims.open", is(1)))
               .andExpect(jsonPath("$.data.claims.settled", is(2)))
               .andExpect(jsonPath("$.data.users.total", is(8)))
               .andExpect(jsonPath("$.data.users.agents", is(1)))
               .andExpect(jsonPath("$.data.users.customers", is(2)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(5)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.HOME", is(3)));
    }

    @Test
    public void getDashboardSummary_WhenEmpty_ReturnsZeroCounts() throws Exception {
        when(policyRepository.count()).thenReturn(0L);
        when(policyRepository.findByStatus(any(Policy.PolicyStatus.class))).thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.emptyList());

        when(claimRepository.count()).thenReturn(0L);
        when(claimRepository.findByStatus(any(Claim.ClaimStatus.class))).thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(BigDecimal.ZERO);

        when(userRepository.count()).thenReturn(0L);
        when(userRepository.findByRoleAndActiveTrue(any(User.Role.class))).thenReturn(Collections.emptyList());

        when(policyRepository.countByCoverageType()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(0)))
               .andExpect(jsonPath("$.data.claims.total", is(0)))
               .andExpect(jsonPath("$.data.users.total", is(0)));
    }
}
