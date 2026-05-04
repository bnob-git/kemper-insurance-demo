package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.Claim;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Claim entity.
 *
 * LEGACY NOTE: Manual entity-to-DTO mapping in ClaimService.
 * Migration suggestion: Use MapStruct with Spring Boot 3.x.
 * LEGACY NOTE: No Lombok, no Java records — verbose POJO.
 */
public class ClaimDTO {

    private Long id;

    private String claimNumber;

    @NotNull(message = "Policy ID is required")
    private Long policyId;

    /** Populated on responses. */
    private String policyNumber;

    @NotBlank(message = "Claimant name is required")
    @Size(max = 150)
    private String claimantName;

    @NotNull(message = "Date of loss is required")
    private LocalDate dateOfLoss;

    private LocalDate reportedDate;

    @NotBlank(message = "Description is required")
    @Size(max = 2000)
    private String description;

    private String incidentType;

    @DecimalMin(value = "0.0", message = "Estimated amount cannot be negative")
    private BigDecimal estimatedAmount;

    private BigDecimal settledAmount;

    private Claim.ClaimStatus status;

    private String assignedAdjuster;

    private String denialReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    public ClaimDTO() {}

    /**
     * LEGACY: Manual entity-to-DTO mapping.
     * Migration: Replace with MapStruct @Mapper.
     */
    public static ClaimDTO fromEntity(Claim claim) {
        ClaimDTO dto = new ClaimDTO();
        dto.id               = claim.getId();
        dto.claimNumber      = claim.getClaimNumber();
        dto.policyId         = claim.getPolicy().getId();
        dto.policyNumber     = claim.getPolicy().getPolicyNumber();
        dto.claimantName     = claim.getClaimantName();
        dto.dateOfLoss       = claim.getDateOfLoss();
        dto.reportedDate     = claim.getReportedDate();
        dto.description      = claim.getDescription();
        dto.incidentType     = claim.getIncidentType();
        dto.estimatedAmount  = claim.getEstimatedAmount();
        dto.settledAmount    = claim.getSettledAmount();
        dto.status           = claim.getStatus();
        dto.assignedAdjuster = claim.getAssignedAdjuster();
        dto.denialReason     = claim.getDenialReason();
        dto.createdAt        = claim.getCreatedAt();
        dto.updatedAt        = claim.getUpdatedAt();
        return dto;
    }

    // --------------------------------------------------------
    // LEGACY: Manual getters/setters
    // --------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClaimNumber() { return claimNumber; }
    public void setClaimNumber(String claimNumber) { this.claimNumber = claimNumber; }

    public Long getPolicyId() { return policyId; }
    public void setPolicyId(Long policyId) { this.policyId = policyId; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }

    public LocalDate getDateOfLoss() { return dateOfLoss; }
    public void setDateOfLoss(LocalDate dateOfLoss) { this.dateOfLoss = dateOfLoss; }

    public LocalDate getReportedDate() { return reportedDate; }
    public void setReportedDate(LocalDate reportedDate) { this.reportedDate = reportedDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIncidentType() { return incidentType; }
    public void setIncidentType(String incidentType) { this.incidentType = incidentType; }

    public BigDecimal getEstimatedAmount() { return estimatedAmount; }
    public void setEstimatedAmount(BigDecimal estimatedAmount) { this.estimatedAmount = estimatedAmount; }

    public BigDecimal getSettledAmount() { return settledAmount; }
    public void setSettledAmount(BigDecimal settledAmount) { this.settledAmount = settledAmount; }

    public Claim.ClaimStatus getStatus() { return status; }
    public void setStatus(Claim.ClaimStatus status) { this.status = status; }

    public String getAssignedAdjuster() { return assignedAdjuster; }
    public void setAssignedAdjuster(String assignedAdjuster) { this.assignedAdjuster = assignedAdjuster; }

    public String getDenialReason() { return denialReason; }
    public void setDenialReason(String denialReason) { this.denialReason = denialReason; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
