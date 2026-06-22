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
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for DashboardController.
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
    public void getDashboardSummary_ReturnsAllStats() throws Exception {
        // Policy stats
        when(policyRepository.count()).thenReturn(50L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE))
            .thenReturn(Collections.nCopies(30, new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING))
            .thenReturn(Collections.nCopies(5, new Policy()));
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED))
            .thenReturn(Collections.nCopies(10, new Policy()));
        when(policyRepository.findExpiringBetween(any(), any()))
            .thenReturn(Collections.nCopies(3, new Policy()));

        // Claim stats
        when(claimRepository.count()).thenReturn(25L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN))
            .thenReturn(Collections.nCopies(8, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW))
            .thenReturn(Collections.nCopies(4, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED))
            .thenReturn(Collections.nCopies(10, new Claim()));
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED))
            .thenReturn(Collections.nCopies(3, new Claim()));
        when(claimRepository.sumOpenEstimatedAmounts())
            .thenReturn(new BigDecimal("125000.00"));

        // User stats
        when(userRepository.count()).thenReturn(100L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT))
            .thenReturn(Collections.nCopies(10, new User()));
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER))
            .thenReturn(Collections.nCopies(85, new User()));

        // Coverage type breakdown
        List<Object[]> coverageRows = Arrays.asList(
            new Object[]{Policy.CoverageType.AUTO, 20L},
            new Object[]{Policy.CoverageType.HOME, 15L}
        );
        when(policyRepository.countByCoverageType()).thenReturn(coverageRows);

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(50)))
               .andExpect(jsonPath("$.data.policies.active", is(30)))
               .andExpect(jsonPath("$.data.policies.pending", is(5)))
               .andExpect(jsonPath("$.data.policies.expired", is(10)))
               .andExpect(jsonPath("$.data.policies.expiringSoon30Days", is(3)))
               .andExpect(jsonPath("$.data.claims.total", is(25)))
               .andExpect(jsonPath("$.data.claims.open", is(8)))
               .andExpect(jsonPath("$.data.claims.inReview", is(4)))
               .andExpect(jsonPath("$.data.claims.settled", is(10)))
               .andExpect(jsonPath("$.data.claims.denied", is(3)))
               .andExpect(jsonPath("$.data.users.total", is(100)))
               .andExpect(jsonPath("$.data.users.agents", is(10)))
               .andExpect(jsonPath("$.data.users.customers", is(85)));
    }

    @Test
    public void getDashboardSummary_WithEmptyData_ReturnsZeroStats() throws Exception {
        when(policyRepository.count()).thenReturn(0L);
        when(policyRepository.findByStatus(any(Policy.PolicyStatus.class)))
            .thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(), any()))
            .thenReturn(Collections.emptyList());

        when(claimRepository.count()).thenReturn(0L);
        when(claimRepository.findByStatus(any(Claim.ClaimStatus.class)))
            .thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts())
            .thenReturn(BigDecimal.ZERO);

        when(userRepository.count()).thenReturn(0L);
        when(userRepository.findByRoleAndActiveTrue(any(User.Role.class)))
            .thenReturn(Collections.emptyList());

        when(policyRepository.countByCoverageType()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dashboard/summary"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policies.total", is(0)))
               .andExpect(jsonPath("$.data.claims.total", is(0)))
               .andExpect(jsonPath("$.data.users.total", is(0)));
    }
}
