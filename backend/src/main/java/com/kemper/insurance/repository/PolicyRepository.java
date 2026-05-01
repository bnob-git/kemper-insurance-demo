package com.kemper.insurance.repository;

import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Policy entities.
 *
 * LEGACY NOTE: Spring Data JPA 2.7.x / Spring Framework 5.3.x.
 * Migration: Upgrade to Spring Data JPA 3.x with Spring Boot 3.x.
 *
 * LEGACY NOTE: Complex filtering done via @Query JPQL here.
 * Migration suggestion: Spring Boot 3.x apps often use Spring Data Specifications
 * or QueryDSL for dynamic queries.
 */
@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    /**
     * Find a policy by its human-readable policy number (e.g., "KP-001234").
     */
    Optional<Policy> findByPolicyNumber(String policyNumber);

    /**
     * Find all policies owned by a specific user.
     */
    List<Policy> findByPolicyHolder(User policyHolder);

    /**
     * Find all policies for a user by user ID.
     */
    List<Policy> findByPolicyHolderId(Long policyHolderId);

    /**
     * Find policies by status.
     */
    List<Policy> findByStatus(Policy.PolicyStatus status);

    /**
     * Find policies by coverage type.
     */
    List<Policy> findByCoverageType(Policy.CoverageType coverageType);

    /**
     * Find policies by status with pagination — used in list endpoints.
     */
    Page<Policy> findByStatus(Policy.PolicyStatus status, Pageable pageable);

    /**
     * Count policies grouped by status for the dashboard summary.
     * LEGACY: Returns Object[] array — verbose to consume.
     * Migration: Consider using a DTO projection with Spring Data.
     */
    @Query("SELECT p.status, COUNT(p) FROM Policy p GROUP BY p.status")
    List<Object[]> countByStatus();

    /**
     * Count policies grouped by coverage type for the dashboard.
     */
    @Query("SELECT p.coverageType, COUNT(p) FROM Policy p GROUP BY p.coverageType")
    List<Object[]> countByCoverageType();

    /**
     * Find policies expiring within the next N days.
     * LEGACY: Named params via @Param — still valid, but Boot 3 + Spring Data 3
     * also supports interface-based projections.
     */
    @Query("SELECT p FROM Policy p WHERE p.expirationDate BETWEEN :today AND :endDate AND p.status = 'ACTIVE'")
    List<Policy> findExpiringBetween(@Param("today") LocalDate today,
                                     @Param("endDate") LocalDate endDate);

    /**
     * Check if a policy number already exists.
     */
    boolean existsByPolicyNumber(String policyNumber);

    /**
     * LEGACY: Native SQL query for finding the highest numbered policy.
     * Used by PolicyService to generate the next policy number.
     * Migration: Replace with a database sequence or UUID.
     */
    @Query(value = "SELECT MAX(CAST(SUBSTRING(policy_number, 4) AS INT)) FROM policies", nativeQuery = true)
    Integer findMaxPolicySequence();
}
