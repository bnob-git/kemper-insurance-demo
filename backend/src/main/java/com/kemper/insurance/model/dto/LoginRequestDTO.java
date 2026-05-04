package com.kemper.insurance.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO for login requests to POST /api/auth/login.
 *
 * LEGACY NOTE: Uses javax.validation — migrate to jakarta.validation for Spring Boot 3.x.
 * LEGACY NOTE: No Lombok record — verbose POJO.
 * Migration suggestion: Use a Java record (Java 16+) in Spring Boot 3.x.
 */
public class LoginRequestDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    public LoginRequestDTO() {}

    public LoginRequestDTO(String email, String password) {
        this.email    = email;
        this.password = password;
    }

    // --------------------------------------------------------
    // LEGACY: Manual getters/setters
    // --------------------------------------------------------

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        // Never include password in toString
        return "LoginRequestDTO{email='" + email + "'}";
    }
}
