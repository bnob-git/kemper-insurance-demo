package com.kemper.insurance.controller;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import com.kemper.insurance.model.dto.ClaimDTO;
import com.kemper.insurance.service.ClaimService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST controller for Claim management endpoints.
 *
 * LEGACY patterns:
 *   - Field @Autowired
 *   - Log4j 1.x
 *   - javax.validation
 *   - @PreAuthorize with string-based ROLE_ expressions
 *
 * Migration:
 *   - Constructor injection
 *   - SLF4J
 *   - jakarta.validation
 *   - @EnableMethodSecurity (replaces @EnableGlobalMethodSecurity in Spring Security 6.x)
 */
@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    // LEGACY: Log4j 1.x
    private static final Logger logger = LoggerFactory.getLogger(ClaimController.class);

    // LEGACY: Field injection
    @Autowired
    private ClaimService claimService;

    // --------------------------------------------------------
    // GET /api/claims
    // --------------------------------------------------------

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<ApiResponseDTO<List<ClaimDTO>>> getAllClaims(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adjuster) {

        List<ClaimDTO> claims;
        if (adjuster != null && !adjuster.isBlank()) {
            claims = claimService.getOpenClaimsForAdjuster(adjuster);
        } else {
            claims = claimService.getAllClaims();
        }
        return ResponseEntity.ok(ApiResponseDTO.success(claims));
    }

    // --------------------------------------------------------
    // GET /api/claims/{id}
    // --------------------------------------------------------

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<ClaimDTO>> getClaimById(@PathVariable Long id) {
        ClaimDTO claim = claimService.getClaimById(id);
        return ResponseEntity.ok(ApiResponseDTO.success(claim));
    }

    // --------------------------------------------------------
    // POST /api/claims
    // --------------------------------------------------------

    /**
     * File a new claim against a policy.
     * Customers may file claims; agents and admins can file on behalf of customers.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<ClaimDTO>> createClaim(
            @Valid @RequestBody ClaimDTO claimDTO) {
        logger.info("Create claim request for policy ID: " + claimDTO.getPolicyId());
        ClaimDTO created = claimService.createClaim(claimDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(ApiResponseDTO.success("Claim filed successfully", created));
    }

    // --------------------------------------------------------
    // PUT /api/claims/{id}
    // --------------------------------------------------------

    /**
     * Update a claim — status transitions, adjuster assignment, settled amounts.
     * Only agents and admins may update claims.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<ApiResponseDTO<ClaimDTO>> updateClaim(
            @PathVariable Long id,
            @RequestBody ClaimDTO claimDTO) {
        logger.info("Update claim request for ID: " + id);
        ClaimDTO updated = claimService.updateClaim(id, claimDTO);
        return ResponseEntity.ok(ApiResponseDTO.success("Claim updated", updated));
    }
}
