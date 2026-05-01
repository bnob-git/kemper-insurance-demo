package com.kemper.insurance.repository;

import com.kemper.insurance.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for User entities.
 *
 * LEGACY NOTE: Spring Data JPA 2.7.x (javax.persistence namespace).
 * Migration: Spring Data JPA 3.x (jakarta.persistence) with Spring Boot 3.x.
 *
 * LEGACY NOTE: Repository scanning configured manually in DatabaseConfig.java
 * via @EnableJpaRepositories(basePackages = "com.kemper.insurance.repository").
 * Migration: Spring Boot auto-configures @EnableJpaRepositories.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email address (case-insensitive lookup).
     * Used by CustomUserDetailsService for authentication.
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Find user by their agent code.
     */
    Optional<User> findByAgentCode(String agentCode);

    /**
     * Find all users by role.
     */
    List<User> findByRole(User.Role role);

    /**
     * Find all active users with a given role.
     */
    List<User> findByRoleAndActiveTrue(User.Role role);

    /**
     * Check if an email is already in use.
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Check if an agent code is already in use.
     */
    boolean existsByAgentCode(String agentCode);

    /**
     * Find all active users (not soft-deleted).
     */
    List<User> findByActiveTrue();

    /**
     * LEGACY: JPQL query written manually — Spring Boot + QueryDSL or Specifications
     * would be more idiomatic for complex queries.
     */
    @Query("SELECT u FROM User u WHERE u.active = true AND u.role <> 'ADMIN' ORDER BY u.lastName, u.firstName")
    List<User> findAllNonAdminActiveUsers();

    /**
     * LEGACY: Native query for updating lastLogin — avoids loading the full entity.
     * Migration: Spring Data's @Modifying is still valid in Boot 3.x,
     * but consider using auditing or a dedicated audit service.
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLogin = :loginTime WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);
}
