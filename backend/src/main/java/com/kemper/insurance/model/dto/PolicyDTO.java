package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Policy;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Policy entity.
 *
 * LEGACY NOTE: Manual entity-to-DTO mapping in PolicyService.
 * Migration suggestion: Use MapStruct with Spring Boot 3.x.
 * LEGACY NOTE: No Lombok, no Java records — verbose POJO.
 */
public class PolicyDTO {

    private Long id;

    private String policyNumber;

    @NotNull(message = "Policy holder ID is required")
    private Long policyHolderId;

    /** Populated on responses — not required for create requests. */
    private String policyHolderName;
    private String policyHolderEmail;

    @NotNull(message = "Coverage type is required")
    private Policy.CoverageType coverageType;

    @NotNull(message = "Effective date is required")
    private LocalDate effectiveDate;

    @NotNull(message = "Expiration date is required")
    private LocalDate expirationDate;

    @NotNull(message = "Premium is required")
    @DecimalMin(value = "0.01", message = "Premium must be greater than zero")
    private BigDecimal premium;

    @NotNull(message = "Deductible is required")
    @DecimalMin(value = "0.0", message = "Deductible cannot be negative")
    private BigDecimal deductible;

    private Policy.PolicyStatus status;

    private BigDecimal coverageAmount;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private int claimCount;

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    public PolicyDTO() {}

    /**
     * LEGACY: Manual entity-to-DTO mapping.
     * Migration: Replace with MapStruct @Mapper.
     */
    public static PolicyDTO fromEntity(Policy policy) {
        PolicyDTO dto = new PolicyDTO();
        dto.id                 = policy.getId();
        dto.policyNumber       = policy.getPolicyNumber();
        dto.policyHolderId     = policy.getPolicyHolder().getId();
        dto.policyHolderName   = policy.getPolicyHolder().getFullName();
        dto.policyHolderEmail  = policy.getPolicyHolder().getEmail();
        dto.coverageType       = policy.getCoverageType();
        dto.effectiveDate      = policy.getEffectiveDate();
        dto.expirationDate     = policy.getExpirationDate();
        dto.premium            = policy.getPremium();
        dto.deductible         = policy.getDeductible();
        dto.status             = policy.getStatus();
        dto.coverageAmount     = policy.getCoverageAmount();
        dto.notes              = policy.getNotes();
        dto.createdAt          = policy.getCreatedAt();
        dto.updatedAt          = policy.getUpdatedAt();
        dto.claimCount         = policy.getClaims() != null ? policy.getClaims().size() : 0;
        return dto;
    }

    // --------------------------------------------------------
    // LEGACY: Manual getters/setters
    // --------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public Long getPolicyHolderId() { return policyHolderId; }
    public void setPolicyHolderId(Long policyHolderId) { this.policyHolderId = policyHolderId; }

    public String getPolicyHolderName() { return policyHolderName; }
    public void setPolicyHolderName(String policyHolderName) { this.policyHolderName = policyHolderName; }

    public String getPolicyHolderEmail() { return policyHolderEmail; }
    public void setPolicyHolderEmail(String policyHolderEmail) { this.policyHolderEmail = policyHolderEmail; }

    public Policy.CoverageType getCoverageType() { return coverageType; }
    public void setCoverageType(Policy.CoverageType coverageType) { this.coverageType = coverageType; }

    public LocalDate getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDate effectiveDate) { this.effectiveDate = effectiveDate; }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    public BigDecimal getPremium() { return premium; }
    public void setPremium(BigDecimal premium) { this.premium = premium; }

    public BigDecimal getDeductible() { return deductible; }
    public void setDeductible(BigDecimal deductible) { this.deductible = deductible; }

    public Policy.PolicyStatus getStatus() { return status; }
    public void setStatus(Policy.PolicyStatus status) { this.status = status; }

    public BigDecimal getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(BigDecimal coverageAmount) { this.coverageAmount = coverageAmount; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public int getClaimCount() { return claimCount; }
    public void setClaimCount(int claimCount) { this.claimCount = claimCount; }
}
