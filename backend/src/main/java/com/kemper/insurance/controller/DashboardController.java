package com.kemper.insurance.controller;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.repository.ClaimRepository;
import com.kemper.insurance.repository.PolicyRepository;
import com.kemper.insurance.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for the dashboard summary endpoint.
 *
 * LEGACY patterns:
 *   - Field @Autowired directly to repositories from controller
 *     (anti-pattern: controllers should call services, not repositories directly)
 *   - Log4j 1.x
 *   - Raw Map<String,Object> response instead of a typed DashboardSummaryDTO
 *   - Aggregation logic inline in the controller (should be in a service)
 *
 * Migration:
 *   - Extract logic to a DashboardService
 *   - Return a typed DashboardSummaryDTO record
 *   - Constructor injection
 *   - SLF4J
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    // LEGACY: Log4j 1.x
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    // LEGACY: Field injection — AND injecting repositories directly into controller
    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * GET /api/dashboard/summary
     *
     * Returns aggregate statistics for the insurance platform dashboard.
     *
     * LEGACY: All aggregation done in the controller, returning a raw Map.
     * Migration: Delegate to a DashboardService, return a typed DTO.
     */
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<ApiResponseDTO<Map<String, Object>>> getDashboardSummary() {
        logger.info("Dashboard summary requested");

        Map<String, Object> summary = new LinkedHashMap<>();

        // ---- Policy stats ----
        long totalPolicies  = policyRepository.count();
        long activePolicies = policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE).size();
        long pendingPolicies = policyRepository.findByStatus(Policy.PolicyStatus.PENDING).size();
        long expiredPolicies = policyRepository.findByStatus(Policy.PolicyStatus.EXPIRED).size();

        Map<String, Object> policyStats = new LinkedHashMap<>();
        policyStats.put("total",     totalPolicies);
        policyStats.put("active",    activePolicies);
        policyStats.put("pending",   pendingPolicies);
        policyStats.put("expired",   expiredPolicies);

        // Policies expiring in next 30 days
        List<Policy> expiringSoon = policyRepository.findExpiringBetween(
            LocalDate.now(), LocalDate.now().plusDays(30));
        policyStats.put("expiringSoon30Days", expiringSoon.size());

        summary.put("policies", policyStats);

        // ---- Claim stats ----
        long totalClaims  = claimRepository.count();
        long openClaims   = claimRepository.findByStatus(Claim.ClaimStatus.OPEN).size();
        long inReview     = claimRepository.findByStatus(Claim.ClaimStatus.IN_REVIEW).size();
        long settledClaims = claimRepository.findByStatus(Claim.ClaimStatus.SETTLED).size();
        long deniedClaims  = claimRepository.findByStatus(Claim.ClaimStatus.DENIED).size();

        BigDecimal openExposure = claimRepository.sumOpenEstimatedAmounts();

        Map<String, Object> claimStats = new LinkedHashMap<>();
        claimStats.put("total",        totalClaims);
        claimStats.put("open",         openClaims);
        claimStats.put("inReview",     inReview);
        claimStats.put("settled",      settledClaims);
        claimStats.put("denied",       deniedClaims);
        claimStats.put("openExposure", openExposure);

        summary.put("claims", claimStats);

        // ---- User stats ----
        // LEGACY: countByRoleAndActiveTrue() does not exist — counting manually
        long totalUsers    = userRepository.count();
        long activeAgents  = userRepository.findByRoleAndActiveTrue(
            com.kemper.insurance.model.entity.User.Role.AGENT).size();
        long activeCustomers = userRepository.findByRoleAndActiveTrue(
            com.kemper.insurance.model.entity.User.Role.CUSTOMER).size();

        Map<String, Object> userStats = new LinkedHashMap<>();
        userStats.put("total",    totalUsers);
        userStats.put("agents",   activeAgents);
        userStats.put("customers", activeCustomers);

        summary.put("users", userStats);

        // ---- Coverage type breakdown ----
        // LEGACY: Object[] results from JPQL aggregation — verbose mapping
        Map<String, Long> coverageBreakdown = new HashMap<>();
        List<Object[]> coverageRows = policyRepository.countByCoverageType();
        for (Object[] row : coverageRows) {
            coverageBreakdown.put(row[0].toString(), ((Number) row[1]).longValue());
        }
        summary.put("coverageTypeBreakdown", coverageBreakdown);

        logger.debug("Dashboard summary assembled successfully");
        return ResponseEntity.ok(ApiResponseDTO.success(summary));
    }
}
