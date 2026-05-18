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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(MockitoJUnitRunner.class)
public class DashboardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DashboardController dashboardController;

    @Before
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController).build();
    }

    @Test
    public void getDashboardSummary_ReturnsAggregatedStats() throws Exception {
        when(policyRepository.count()).thenReturn(10L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE)).thenReturn(Collections.nCopies(5, new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(Collections.nCopies(2, new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(Collections.nCopies(1, new Policy()));
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.nCopies(3, new Policy()));

        when(claimRepository.count()).thenReturn(8L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(Collections.nCopies(3, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(Collections.nCopies(2, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(Collections.nCopies(1, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(Collections.nCopies(1, new Claim()));
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("50000.00"));

        when(userRepository.count()).thenReturn(20L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT)).thenReturn(Collections.nCopies(5, new User()));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER)).thenReturn(Collections.nCopies(12, new User()));

        Object[] coverageRow = new Object[]{Policy.CoverageType.AUTO, 5L};
        when(policyRepository.countByCoverageType()).thenReturn(Collections.singletonList(coverageRow));

        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.policies.total").value(10))
            .andExpect(jsonPath("$.data.policies.active").value(5))
            .andExpect(jsonPath("$.data.policies.pending").value(2))
            .andExpect(jsonPath("$.data.policies.expired").value(1))
            .andExpect(jsonPath("$.data.policies.expiringSoon30Days").value(3))
            .andExpect(jsonPath("$.data.claims.total").value(8))
            .andExpect(jsonPath("$.data.claims.open").value(3))
            .andExpect(jsonPath("$.data.claims.inReview").value(2))
            .andExpect(jsonPath("$.data.claims.settled").value(1))
            .andExpect(jsonPath("$.data.claims.denied").value(1))
            .andExpect(jsonPath("$.data.claims.openExposure").value(50000.00))
            .andExpect(jsonPath("$.data.users.total").value(20))
            .andExpect(jsonPath("$.data.users.agents").value(5))
            .andExpect(jsonPath("$.data.users.customers").value(12));
    }
}
