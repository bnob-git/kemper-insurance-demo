package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.PolicyDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.PolicyRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.util.Constants;
import com.kemper.insurance.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for Policy management.
 *
 * LEGACY patterns demonstrated:
 *   - Field @Autowired (not constructor injection)
 *   - Log4j 1.x Logger
 *   - Manual entity-to-DTO mapping (no MapStruct)
 *   - Manual audit log writes scattered throughout service methods
 *   - Manual sequence number generation (no DB sequence)
 *   - @Transactional on each method individually (verbose)
 *
 * Migration highlights:
 *   - Constructor injection
 *   - SLF4J + Logback (auto-configured by Spring Boot)
 *   - MapStruct for mapping
 *   - Spring Data Envers or AOP for auditing
 *   - Database sequence for policy number generation
 */
@Service
public class PolicyService {

    // LEGACY: Log4j 1.x — Migration: SLF4J
    private static final Logger logger = LoggerFactory.getLogger(PolicyService.class);

    // LEGACY: Field injection — Migration: constructor injection with final fields
    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    // --------------------------------------------------------
    // READ operations
    // --------------------------------------------------------

    @Transactional(readOnly = true)
    public List<PolicyDTO> getAllPolicies() {
        logger.debug("Fetching all policies");
        return policyRepository.findAll().stream()
            .map(PolicyDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PolicyDTO getPolicyById(Long id) {
        Policy policy = policyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_POLICY, "id", id));
        return PolicyDTO.fromEntity(policy);
    }

    @Transactional(readOnly = true)
    public PolicyDTO getPolicyByNumber(String policyNumber) {
        Policy policy = policyRepository.findByPolicyNumber(policyNumber)
            .orElseThrow(() -> new ResourceNotFoundException(
                Constants.ENTITY_POLICY, "policyNumber", policyNumber));
        return PolicyDTO.fromEntity(policy);
    }

    @Transactional(readOnly = true)
    public List<PolicyDTO> getPoliciesByHolder(Long userId) {
        return policyRepository.findByPolicyHolderId(userId).stream()
            .map(PolicyDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PolicyDTO> getPoliciesExpiringWithinDays(int days) {
        LocalDate today   = LocalDate.now();
        LocalDate endDate = today.plusDays(days);
        return policyRepository.findExpiringBetween(today, endDate).stream()
            .map(PolicyDTO::fromEntity)
            .collect(Collectors.toList());
    }

    // --------------------------------------------------------
    // CREATE
    // --------------------------------------------------------

    @Transactional
    public PolicyDTO createPolicy(PolicyDTO dto) {
        logger.info("Creating new policy for holder ID: " + dto.getPolicyHolderId());

        // Validate date range
        if (!ValidationUtils.isValidDateRange(dto.getEffectiveDate(), dto.getExpirationDate())) {
            throw new IllegalArgumentException("Effective date must be before expiration date");
        }

        // Look up the policy holder
        User policyHolder = userRepository.findById(dto.getPolicyHolderId())
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_USER, "id", dto.getPolicyHolderId()));

        // Build the entity
        Policy policy = new Policy();
        policy.setPolicyNumber(generatePolicyNumber());
        policy.setPolicyHolder(policyHolder);
        policy.setCoverageType(dto.getCoverageType());
        policy.setEffectiveDate(dto.getEffectiveDate());
        policy.setExpirationDate(dto.getExpirationDate());
        policy.setPremium(dto.getPremium());
        policy.setDeductible(dto.getDeductible());
        policy.setStatus(Policy.PolicyStatus.PENDING);
        policy.setCoverageAmount(dto.getCoverageAmount());
        policy.setNotes(dto.getNotes());

        Policy saved = policyRepository.save(policy);

        // LEGACY: Manual audit log write — duplicated pattern across all service methods
        writeAuditLog(Constants.ENTITY_POLICY, saved.getId(),
            Constants.AUDIT_ACTION_CREATE,
            "Policy created: " + saved.getPolicyNumber());

        logger.info("Created policy: " + saved.getPolicyNumber());
        return PolicyDTO.fromEntity(saved);
    }

    // --------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------

    @Transactional
    public PolicyDTO updatePolicy(Long id, PolicyDTO dto) {
        logger.info("Updating policy ID: " + id);

        Policy policy = policyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_POLICY, "id", id));

        // LEGACY: Manual field-by-field update — no merge/patch utility
        // Migration: Use a mapper library (MapStruct) to apply partial updates
        if (dto.getCoverageType() != null) {
            policy.setCoverageType(dto.getCoverageType());
        }
        if (dto.getEffectiveDate() != null) {
            policy.setEffectiveDate(dto.getEffectiveDate());
        }
        if (dto.getExpirationDate() != null) {
            policy.setExpirationDate(dto.getExpirationDate());
        }
        if (dto.getPremium() != null) {
            policy.setPremium(dto.getPremium());
        }
        if (dto.getDeductible() != null) {
            policy.setDeductible(dto.getDeductible());
        }
        if (dto.getStatus() != null) {
            String oldStatus = policy.getStatus().name();
            policy.setStatus(dto.getStatus());
            writeAuditLog(Constants.ENTITY_POLICY, policy.getId(),
                Constants.AUDIT_ACTION_STATUS_CHANGE,
                "Status changed: " + oldStatus + " -> " + dto.getStatus().name());
        }
        if (dto.getCoverageAmount() != null) {
            policy.setCoverageAmount(dto.getCoverageAmount());
        }
        if (dto.getNotes() != null) {
            policy.setNotes(dto.getNotes());
        }

        // Validate date range if both dates are set
        if (!ValidationUtils.isValidDateRange(policy.getEffectiveDate(), policy.getExpirationDate())) {
            throw new IllegalArgumentException("Effective date must be before expiration date");
        }

        Policy updated = policyRepository.save(policy);

        writeAuditLog(Constants.ENTITY_POLICY, updated.getId(),
            Constants.AUDIT_ACTION_UPDATE,
            "Policy updated: " + updated.getPolicyNumber());

        return PolicyDTO.fromEntity(updated);
    }

    // --------------------------------------------------------
    // DELETE
    // --------------------------------------------------------

    @Transactional
    public void deletePolicy(Long id) {
        logger.info("Deleting (cancelling) policy ID: " + id);

        Policy policy = policyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_POLICY, "id", id));

        // LEGACY: Hard delete — no soft delete pattern.
        // Migration: Implement soft delete with @SQLDelete and @Where annotations,
        // or a dedicated 'deleted' flag + @FilterDef.
        // For demo we cancel rather than delete
        policy.setStatus(Policy.PolicyStatus.CANCELLED);
        policyRepository.save(policy);

        writeAuditLog(Constants.ENTITY_POLICY, id,
            Constants.AUDIT_ACTION_STATUS_CHANGE,
            "Policy cancelled via DELETE endpoint");
    }

    // --------------------------------------------------------
    // Private helpers
    // --------------------------------------------------------

    /**
     * LEGACY: Application-level sequence number generation.
     * This is NOT thread-safe at high concurrency — a race condition exists
     * between findMaxPolicySequence() and the insert.
     *
     * Migration: Use a database sequence:
     *   @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "policy_seq")
     *   @SequenceGenerator(name = "policy_seq", sequenceName = "POLICY_SEQ", allocationSize = 1)
     */
    private String generatePolicyNumber() {
        Integer maxSeq = policyRepository.findMaxPolicySequence();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        return String.format("%s%06d", Constants.POLICY_NUMBER_PREFIX, nextSeq);
    }

    /**
     * LEGACY: Audit log helper repeated in every service.
     * Migration: Extract to an AuditService @Component, or use AOP @AfterReturning advice.
     */
    private void writeAuditLog(String entityType, Long entityId, String action, String details) {
        try {
            String performedBy = getCurrentUserEmail();
            AuditLog log = new AuditLog(entityType, entityId, action, performedBy, details);
            auditLogRepository.save(log);
        } catch (Exception e) {
            // LEGACY: Swallowed exception — audit failure should not break business operation
            logger.error("Failed to write audit log: " + e.getMessage());
        }
    }

    private String getCurrentUserEmail() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                return auth.getName();
            }
        } catch (Exception ignored) {}
        return "system";
    }
}
