package com.kemper.insurance.repository;

import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Claim entities.
 *
 * LEGACY NOTE: Spring Data JPA 2.7.x.
 * Migration: Spring Data JPA 3.x (Spring Boot 3.x).
 */
@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    /**
     * Find a claim by its human-readable claim number (e.g., "CL-001234").
     */
    Optional<Claim> findByClaimNumber(String claimNumber);

    /**
     * Find all claims for a specific policy.
     */
    List<Claim> findByPolicy(Policy policy);

    /**
     * Find all claims for a policy by policy ID.
     */
    List<Claim> findByPolicyId(Long policyId);

    /**
     * Find claims by status.
     */
    List<Claim> findByStatus(Claim.ClaimStatus status);

    /**
     * Find claims by status with pagination.
     */
    Page<Claim> findByStatus(Claim.ClaimStatus status, Pageable pageable);

    /**
     * Find open or in-review claims assigned to a specific adjuster.
     */
    List<Claim> findByAssignedAdjusterAndStatusIn(String adjuster, List<Claim.ClaimStatus> statuses);

    /**
     * Find claims filed within a date range.
     */
    List<Claim> findByReportedDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Count claims grouped by status — used for dashboard summary.
     * LEGACY: Returns Object[] — verbose downstream mapping.
     */
    @Query("SELECT c.status, COUNT(c) FROM Claim c GROUP BY c.status")
    List<Object[]> countByStatus();

    /**
     * Sum total settled amounts by month for reporting.
     * LEGACY: Native SQL — hard to test and database-specific.
     * Migration: Spring Data 3.x projections or Specification-based queries.
     */
    @Query(value = "SELECT MONTH(c.date_of_loss) AS month, SUM(c.settled_amount) AS total "
                 + "FROM claims c WHERE c.status = 'SETTLED' "
                 + "AND YEAR(c.date_of_loss) = :year GROUP BY MONTH(c.date_of_loss)",
           nativeQuery = true)
    List<Object[]> sumSettledByMonth(@Param("year") int year);

    /**
     * Total estimated loss across all open/in-review claims.
     */
    @Query("SELECT COALESCE(SUM(c.estimatedAmount), 0) FROM Claim c WHERE c.status IN ('OPEN', 'IN_REVIEW', 'APPROVED')")
    BigDecimal sumOpenEstimatedAmounts();

    /**
     * Check whether a claim number already exists.
     */
    boolean existsByClaimNumber(String claimNumber);

    /**
     * LEGACY: Native SQL to find the max claim sequence number.
     * Used by ClaimService to generate the next claim number.
     */
    @Query(value = "SELECT MAX(CAST(SUBSTRING(claim_number, 4) AS INT)) FROM claims", nativeQuery = true)
    Integer findMaxClaimSequence();

    /**
     * Count claims per policy — used in policy detail view.
     */
    long countByPolicy(Policy policy);
}
