package com.kemper.insurance.controller;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * REST controller for authentication endpoints.
 *
 * LEGACY patterns:
 *   - Field @Autowired (not constructor injection)
 *   - Log4j 1.x Logger
 *   - javax.validation (not jakarta.validation)
 *   - Manual ResponseEntity wrapping
 *
 * Migration:
 *   - Constructor injection
 *   - SLF4J (Logback, auto-configured by Spring Boot)
 *   - jakarta.validation
 *   - Spring Boot 3.x HttpExchange interface (optional, for declarative clients)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // LEGACY: Log4j 1.x — Migration: SLF4J
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    // LEGACY: Field injection — Migration: constructor injection
    @Autowired
    private AuthService authService;

    /**
     * POST /api/auth/login
     * Authenticate a user and return a JWT token.
     *
     * LEGACY: Returns Map<String,Object> wrapped in ApiResponseDTO.
     * Migration: Return a typed LoginResponseDTO record.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<Map<String, Object>>> login(
            @Valid @RequestBody LoginRequestDTO loginRequest) {
        logger.info("Login request received for: " + loginRequest.getEmail());
        Map<String, Object> tokenData = authService.login(loginRequest);
        return ResponseEntity.ok(ApiResponseDTO.success("Login successful", tokenData));
    }

    /**
     * POST /api/auth/logout
     * Invalidate the current session (clears SecurityContext; JWT remains valid until expiry).
     *
     * LEGACY: Stateless JWT — true logout requires a token blacklist.
     * See AuthService.logout() for migration notes.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDTO<Void>> logout(
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            authService.logout(userDetails.getUsername());
            logger.info("Logout for: " + userDetails.getUsername());
        }
        return ResponseEntity.ok(ApiResponseDTO.success("Logged out successfully", null));
    }

    /**
     * GET /api/auth/me
     * Return the currently authenticated user's profile.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getCurrentUser() {
        UserDTO currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.ok(ApiResponseDTO.error("Not authenticated"));
        }
        return ResponseEntity.ok(ApiResponseDTO.success(currentUser));
    }
}
