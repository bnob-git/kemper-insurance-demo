package com.kemper.insurance.controller;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import com.kemper.insurance.model.dto.ClaimDTO;
import com.kemper.insurance.model.dto.PolicyDTO;
import com.kemper.insurance.service.ClaimService;
import com.kemper.insurance.service.PolicyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
 * REST controller for Policy management endpoints.
 *
 * LEGACY patterns:
 *   - Field @Autowired (not constructor injection)
 *   - Log4j 1.x Logger
 *   - javax.validation
 *   - Verbose ResponseEntity wrapping
 *   - @PreAuthorize with ROLE_ prefix strings
 *
 * Migration:
 *   - Constructor injection
 *   - SLF4J
 *   - jakarta.validation
 *   - Spring Boot 3.x method security with @EnableMethodSecurity
 *   - Consider Spring HATEOAS for hypermedia-driven responses
 */
@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    // LEGACY: Log4j 1.x
    private static final Logger logger = LoggerFactory.getLogger(PolicyController.class);

    // LEGACY: Field injection
    @Autowired
    private PolicyService policyService;

    @Autowired
    private ClaimService claimService;

    // --------------------------------------------------------
    // GET /api/policies
    // --------------------------------------------------------

    /**
     * List all policies.
     * Agents and admins can see all; customers see only their own (handled by service).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<PolicyDTO>>> getAllPolicies(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long holderId) {

        List<PolicyDTO> policies;
        if (holderId != null) {
            policies = policyService.getPoliciesByHolder(holderId);
        } else {
            policies = policyService.getAllPolicies();
        }
        return ResponseEntity.ok(ApiResponseDTO.success(policies));
    }

    // --------------------------------------------------------
    // GET /api/policies/{id}
    // --------------------------------------------------------

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<PolicyDTO>> getPolicyById(@PathVariable Long id) {
        PolicyDTO policy = policyService.getPolicyById(id);
        return ResponseEntity.ok(ApiResponseDTO.success(policy));
    }

    // --------------------------------------------------------
    // POST /api/policies
    // --------------------------------------------------------

    /**
     * Create a new policy.
     * Only agents and admins may create policies.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<ApiResponseDTO<PolicyDTO>> createPolicy(
            @Valid @RequestBody PolicyDTO policyDTO) {
        logger.info("Create policy request: coverageType=" + policyDTO.getCoverageType());
        PolicyDTO created = policyService.createPolicy(policyDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(ApiResponseDTO.success("Policy created", created));
    }

    // --------------------------------------------------------
    // PUT /api/policies/{id}
    // --------------------------------------------------------

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<ApiResponseDTO<PolicyDTO>> updatePolicy(
            @PathVariable Long id,
            @RequestBody PolicyDTO policyDTO) {
        // LEGACY: No @Valid on PUT — partial update pattern doesn't require all fields.
        // Migration: Consider using a dedicated UpdatePolicyDTO with only updatable fields,
        // or implement PATCH semantics with JSON Merge Patch (RFC 7396).
        logger.info("Update policy request for ID: " + id);
        PolicyDTO updated = policyService.updatePolicy(id, policyDTO);
        return ResponseEntity.ok(ApiResponseDTO.success("Policy updated", updated));
    }

    // --------------------------------------------------------
    // DELETE /api/policies/{id}
    // --------------------------------------------------------

    /**
     * Cancel/delete a policy. Admin only.
     * LEGACY: DELETE actually sets status to CANCELLED (no hard delete for audit trail).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<Void>> deletePolicy(@PathVariable Long id) {
        logger.info("Delete (cancel) policy request for ID: " + id);
        policyService.deletePolicy(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Policy cancelled", null));
    }

    // --------------------------------------------------------
    // GET /api/policies/{id}/claims
    // --------------------------------------------------------

    /**
     * Get all claims associated with a specific policy.
     */
    @GetMapping("/{id}/claims")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<ClaimDTO>>> getClaimsForPolicy(@PathVariable Long id) {
        // Verify policy exists (throws 404 if not)
        policyService.getPolicyById(id);
        List<ClaimDTO> claims = claimService.getClaimsByPolicy(id);
        return ResponseEntity.ok(ApiResponseDTO.success(claims));
    }
}
