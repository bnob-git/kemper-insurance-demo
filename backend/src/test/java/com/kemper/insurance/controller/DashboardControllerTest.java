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
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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

    @Before
    public void setUp() {
        when(policyRepository.count()).thenReturn(10L);
        when(policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE)).thenReturn(Collections.emptyList());
        when(policyRepository.findByStatus(Policy.PolicyStatus.PENDING)).thenReturn(Collections.emptyList());
        when(policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED)).thenReturn(Collections.emptyList());
        when(policyRepository.findExpiringBetween(any(), any())).thenReturn(Collections.emptyList());

        when(claimRepository.count()).thenReturn(5L);
        when(claimRepository.findByStatus(Claim.ClaimStatus.OPEN)).thenReturn(Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW)).thenReturn(Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.SETTLED)).thenReturn(Collections.emptyList());
        when(claimRepository.findByStatus(Claim.ClaimStatus.DENIED)).thenReturn(Collections.emptyList());
        when(claimRepository.sumOpenEstimatedAmounts()).thenReturn(new BigDecimal("50000.00"));

        when(userRepository.count()).thenReturn(3L);
        when(userRepository.findByRoleAndActiveTrue(User.Role.AGENT)).thenReturn(Collections.emptyList());
        when(userRepository.findByRoleAndActiveTrue(User.Role.CUSTOMER)).thenReturn(Collections.emptyList());
    }

    @Test
    public void getDashboardSummary_returnsAllStats() {
        ResponseEntity<?> response = dashboardController.getDashboardSummary();

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
    }
}
