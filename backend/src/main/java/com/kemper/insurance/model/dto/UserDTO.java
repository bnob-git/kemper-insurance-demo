package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for User entity.
 * Used for API input/output — never exposes passwordHash.
 *
 * LEGACY NOTE: Manual mapping from entity in UserService.
 * Migration suggestion: Use MapStruct or ModelMapper.
 * LEGACY NOTE: No Lombok — verbose POJO.
 */
public class UserDTO {

    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email")
    private String email;

    /** Only set on create/update requests. Never returned in responses. */
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "First name is required")
    @Size(max = 80)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 80)
    private String lastName;

    private String agentCode;

    @NotNull(message = "Role is required")
    private User.Role role;

    private boolean active;

    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    public UserDTO() {}

    /**
     * LEGACY: Manual entity-to-DTO mapping.
     * Migration: Replace with MapStruct @Mapper interface.
     */
    public static UserDTO fromEntity(User user) {
        UserDTO dto = new UserDTO();
        dto.id        = user.getId();
        dto.email     = user.getEmail();
        dto.firstName = user.getFirstName();
        dto.lastName  = user.getLastName();
        dto.agentCode = user.getAgentCode();
        dto.role      = user.getRole();
        dto.active    = user.isActive();
        dto.lastLogin = user.getLastLogin();
        dto.createdAt = user.getCreatedAt();
        dto.updatedAt = user.getUpdatedAt();
        // password intentionally omitted
        return dto;
    }

    // --------------------------------------------------------
    // LEGACY: Manual getters/setters
    // --------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return firstName + " " + lastName; }

    public String getAgentCode() { return agentCode; }
    public void setAgentCode(String agentCode) { this.agentCode = agentCode; }

    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
