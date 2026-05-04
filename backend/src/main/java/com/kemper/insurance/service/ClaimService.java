package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.ClaimDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.ClaimRepository;
import com.kemper.insurance.repository.PolicyRepository;
import com.kemper.insurance.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for Claim management.
 *
 * LEGACY patterns (see PolicyService Javadoc for migration notes):
 *   - Field @Autowired
 *   - Log4j 1.x
 *   - Manual DTO mapping
 *   - Manual audit log writes
 *   - Application-level claim number generation
 */
@Service
public class ClaimService {

    // LEGACY: Log4j 1.x — Migration: SLF4J
    private static final Logger logger = LoggerFactory.getLogger(ClaimService.class);

    // LEGACY: Field injection
    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    // --------------------------------------------------------
    // READ operations
    // --------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ClaimDTO> getAllClaims() {
        return claimRepository.findAll().stream()
            .map(ClaimDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClaimDTO getClaimById(Long id) {
        Claim claim = claimRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_CLAIM, "id", id));
        return ClaimDTO.fromEntity(claim);
    }

    @Transactional(readOnly = true)
    public List<ClaimDTO> getClaimsByPolicy(Long policyId) {
        return claimRepository.findByPolicyId(policyId).stream()
            .map(ClaimDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClaimDTO> getClaimsByStatus(Claim.ClaimStatus status) {
        return claimRepository.findByStatus(status).stream()
            .map(ClaimDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClaimDTO> getOpenClaimsForAdjuster(String adjuster) {
        List<Claim.ClaimStatus> activeStatuses = Arrays.asList(
            Claim.ClaimStatus.OPEN,
            Claim.ClaimStatus.IN_REVIEW,
            Claim.ClaimStatus.APPROVED
        );
        return claimRepository.findByAssignedAdjusterAndStatusIn(adjuster, activeStatuses).stream()
            .map(ClaimDTO::fromEntity)
            .collect(Collectors.toList());
    }

    // --------------------------------------------------------
    // CREATE
    // --------------------------------------------------------

    @Transactional
    public ClaimDTO createClaim(ClaimDTO dto) {
        logger.info("Creating new claim for policy ID: " + dto.getPolicyId());

        // Validate the policy exists and is active
        Policy policy = policyRepository.findById(dto.getPolicyId())
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_POLICY, "id", dto.getPolicyId()));

        if (policy.getStatus() != Policy.PolicyStatus.ACTIVE) {
            throw new IllegalArgumentException(
                "Claims can only be filed against ACTIVE policies. Policy status: " + policy.getStatus());
        }

        // Date of loss must be within the policy's coverage period
        // LEGACY: Business rule validation in service — should be in a domain validator
        LocalDate dateOfLoss = dto.getDateOfLoss();
        if (dateOfLoss.isBefore(policy.getEffectiveDate()) || dateOfLoss.isAfter(policy.getExpirationDate())) {
            throw new IllegalArgumentException(
                "Date of loss must fall within the policy coverage period ("
                + policy.getEffectiveDate() + " - " + policy.getExpirationDate() + ")");
        }

        Claim claim = new Claim();
        claim.setClaimNumber(generateClaimNumber());
        claim.setPolicy(policy);
        claim.setClaimantName(dto.getClaimantName());
        claim.setDateOfLoss(dateOfLoss);
        claim.setReportedDate(dto.getReportedDate() != null ? dto.getReportedDate() : LocalDate.now());
        claim.setDescription(dto.getDescription());
        claim.setIncidentType(dto.getIncidentType());
        claim.setEstimatedAmount(dto.getEstimatedAmount());
        claim.setStatus(Claim.ClaimStatus.OPEN);
        claim.setAssignedAdjuster(dto.getAssignedAdjuster());

        Claim saved = claimRepository.save(claim);

        writeAuditLog(Constants.ENTITY_CLAIM, saved.getId(),
            Constants.AUDIT_ACTION_CREATE,
            "Claim created: " + saved.getClaimNumber() + " for policy: " + policy.getPolicyNumber());

        logger.info("Created claim: " + saved.getClaimNumber());
        return ClaimDTO.fromEntity(saved);
    }

    // --------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------

    @Transactional
    public ClaimDTO updateClaim(Long id, ClaimDTO dto) {
        logger.info("Updating claim ID: " + id);

        Claim claim = claimRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_CLAIM, "id", id));

        // Track status change for audit
        Claim.ClaimStatus oldStatus = claim.getStatus();

        // LEGACY: Manual field-by-field partial update
        if (dto.getStatus() != null && dto.getStatus() != claim.getStatus()) {
            validateStatusTransition(claim.getStatus(), dto.getStatus());
            claim.setStatus(dto.getStatus());
        }
        if (dto.getAssignedAdjuster() != null) {
            claim.setAssignedAdjuster(dto.getAssignedAdjuster());
        }
        if (dto.getEstimatedAmount() != null) {
            claim.setEstimatedAmount(dto.getEstimatedAmount());
        }
        if (dto.getSettledAmount() != null) {
            claim.setSettledAmount(dto.getSettledAmount());
        }
        if (dto.getDenialReason() != null) {
            claim.setDenialReason(dto.getDenialReason());
        }
        if (dto.getDescription() != null) {
            claim.setDescription(dto.getDescription());
        }
        if (dto.getIncidentType() != null) {
            claim.setIncidentType(dto.getIncidentType());
        }

        Claim updated = claimRepository.save(claim);

        String details = "Claim updated: " + updated.getClaimNumber();
        if (oldStatus != updated.getStatus()) {
            details += " | Status: " + oldStatus + " -> " + updated.getStatus();
        }
        writeAuditLog(Constants.ENTITY_CLAIM, updated.getId(), Constants.AUDIT_ACTION_UPDATE, details);

        return ClaimDTO.fromEntity(updated);
    }

    // --------------------------------------------------------
    // Private helpers
    // --------------------------------------------------------

    /**
     * LEGACY: Business rule for claim status transitions encoded as if/else.
     * Hard to maintain as rules grow — consider a state machine (Spring State Machine).
     *
     * NOTE: Written with traditional if/else rather than switch expressions
     * to remain compatible with Java 11 (switch expressions require Java 14+).
     * Migration: Spring Boot 3.x requires Java 17 minimum — switch expressions
     * and records become available.
     */
    private void validateStatusTransition(Claim.ClaimStatus from, Claim.ClaimStatus to) {
        boolean valid;
        if (from == Claim.ClaimStatus.OPEN) {
            valid = to == Claim.ClaimStatus.IN_REVIEW;
        } else if (from == Claim.ClaimStatus.IN_REVIEW) {
            valid = to == Claim.ClaimStatus.APPROVED || to == Claim.ClaimStatus.DENIED;
        } else if (from == Claim.ClaimStatus.APPROVED) {
            valid = to == Claim.ClaimStatus.SETTLED;
        } else {
            valid = false;
        }
        if (!valid) {
            throw new IllegalArgumentException(
                "Invalid status transition: " + from + " -> " + to);
        }
    }

    /**
     * LEGACY: Application-level sequence generation — see PolicyService for migration notes.
     */
    private String generateClaimNumber() {
        Integer maxSeq = claimRepository.findMaxClaimSequence();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        return String.format("%s%06d", Constants.CLAIM_NUMBER_PREFIX, nextSeq);
    }

    private void writeAuditLog(String entityType, Long entityId, String action, String details) {
        try {
            String performedBy = getCurrentUserEmail();
            AuditLog log = new AuditLog(entityType, entityId, action, performedBy, details);
            auditLogRepository.save(log);
        } catch (Exception e) {
            logger.error("Failed to write audit log: " + e.getMessage());
        }
    }

    private String getCurrentUserEmail() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) return auth.getName();
        } catch (Exception ignored) {}
        return "system";
    }
}
