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
import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

        when(policyRepository.count()).thenReturn(10L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE)).thenReturn(Collections.emptyList());
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(Collections.emptyList());
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(), any())).thenReturn(Collections.emptyList());
        when(policyRepository.countByCoverageType()).thenReturn(Collections.emptyList());

        when(claimRepository.count()).thenReturn(5L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(BigDecimal.valueOf(25000));

        when(userRepository.count()).thenReturn(8L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT)).thenReturn(Collections.emptyList());
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER)).thenReturn(Collections.emptyList());
    }

    @Test
    public void getDashboardSummary_ReturnsAggregatedStats() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(10)))
               .andExpect(jsonPath("$.data.claims.total", is(5)))
               .andExpect(jsonPath("$.data.users.total", is(8)));
    }

    @Test
    public void getDashboardSummary_IncludesClaimExposure() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.claims.openExposure", is(25000)));
    }
}
