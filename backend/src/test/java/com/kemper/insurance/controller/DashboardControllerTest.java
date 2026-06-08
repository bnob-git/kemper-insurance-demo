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
            Collections.nCopies(5, new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(
            Collections.nCopies(2, new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(
            Collections.nCopies(1, new Policy()));
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.nCopies(3, new Policy()));

        when(claimRepository.count()).thenReturn(8L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(
            Collections.nCopies(3, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(
            Collections.nCopies(2, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(
            Collections.nCopies(1, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(
            Collections.nCopies(1, new Claim()));
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("25000.00"));

        when(userRepository.count()).thenReturn(20L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT)).thenReturn(
            Collections.nCopies(4, new User()));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER)).thenReturn(
            Collections.nCopies(12, new User()));

        List<Object[]> coverageRows = Arrays.asList(
            new Object[]{"AUTO", 6L},
            new Object[]{"HOME", 4L}
        );
        when(policyRepository.countByCoverageType()).thenReturn(coverageRows);

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(10)))
               .andExpect(jsonPath("$.data.policies.active", is(5)))
               .andExpect(jsonPath("$.data.policies.pending", is(2)))
               .andExpect(jsonPath("$.data.policies.expired", is(1)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(3)))
               .andExpect(jsonPath("$.data.claims.total", is(8)))
               .andExpect(jsonPath("$.data.claims.open", is(3)))
               .andExpect(jsonPath("$.data.claims.inReview", is(2)))
               .andExpect(jsonPath("$.data.users.total", is(20)))
               .andExpect(jsonPath("$.data.users.agents", is(4)))
               .andExpect(jsonPath("$.data.users.customers", is(12)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.AUTO", is(6)))
               .andExpect(jsonPath("$.data.coverageTypeBreakdown.HOME", is(4)));
    }

    @Test
    public void getDashboardSummary_EmptyData_ReturnsZeros() throws Exception {
        when(policyRepository.count()).thenReturn(0L);
        when(policyRepository.findByStatus(any())).thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Collections.emptyList());

        when(claimRepository.count()).thenReturn(0L);
        when(claimRepository.findByStatus(any())).thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(BigDecimal.ZERO);

        when(userRepository.count()).thenReturn(0L);
        when(userRepository.findByRoleAndActiveTrue(any())).thenReturn(Collections.emptyList());

        when(policyRepository.countByCoverageType()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(0)))
               .andExpect(jsonPath("$.data.claims.total", is(0)))
               .andExpect(jsonPath("$.data.users.total", is(0)));
    }
}
