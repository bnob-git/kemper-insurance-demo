package com.kemper.insurance.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * User entity representing insurance agents, customers, and administrators.
 *
 * LEGACY NOTE: Uses javax.persistence (Java EE 8).
 * Migration target: jakarta.persistence (Jakarta EE 10, required for Spring Boot 3.x).
 *
 * LEGACY NOTE: No Lombok — verbose getters/setters written manually.
 * Migration suggestion: Add Lombok @Data / @Builder.
 */
@Entity
@Table(name = "users",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "email", name = "uk_users_email"),
           @UniqueConstraint(columnNames = "agent_code", name = "uk_users_agent_code")
       })
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, length = 150)
    @NotBlank
    @Email
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    @NotBlank
    private String passwordHash;

    @Column(name = "first_name", nullable = false, length = 80)
    @NotBlank
    @Size(max = 80)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 80)
    @NotBlank
    @Size(max = 80)
    private String lastName;

    /**
     * Internal agent code used for agent/admin roles.
     * Nullable for customer accounts.
     */
    @Column(name = "agent_code", length = 20)
    private String agentCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    // LEGACY: CreatedAt/UpdatedAt set manually rather than via @EntityListeners(AuditingEntityListener.class)
    // Migration: Enable Spring Data JPA auditing with @EnableJpaAuditing
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // LEGACY: Bidirectional relationship managed manually.
    @OneToMany(mappedBy = "policyHolder", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Policy> policies = new ArrayList<>();

    // --------------------------------------------------------
    // Lifecycle callbacks
    // --------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // --------------------------------------------------------
    // Enums
    // --------------------------------------------------------

    public enum Role {
        AGENT,
        CUSTOMER,
        ADMIN
    }

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    public User() {}

    public User(String email, String passwordHash, String firstName, String lastName, Role role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    // --------------------------------------------------------
    // LEGACY: Manual getters/setters (no Lombok)
    // --------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return firstName + " " + lastName; }

    public String getAgentCode() { return agentCode; }
    public void setAgentCode(String agentCode) { this.agentCode = agentCode; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Policy> getPolicies() { return policies; }
    public void setPolicies(List<Policy> policies) { this.policies = policies; }

    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', role=" + role + "}";
    }
}
