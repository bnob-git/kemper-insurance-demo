package com.kemper.insurance.service;

import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.security.JwtTokenProvider;
import com.kemper.insurance.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Authentication service handling login, logout, and current-user retrieval.
 *
 * LEGACY: Log4j 1.x Logger.
 * LEGACY: Field @Autowired — anti-pattern.
 * LEGACY: Manual audit log writes in service methods.
 *
 * Migration:
 *   - Use SLF4J (provided by Logback via spring-boot-starter-logging).
 *   - Constructor injection.
 *   - Consider Spring Security events (AuthenticationSuccessEvent) for audit logging.
 */
@Service
public class AuthService {

    // LEGACY: Log4j 1.x — Migration: SLF4J
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    // LEGACY: Field injection — Migration: constructor injection
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    /**
     * Authenticate a user and return a JWT token.
     *
     * LEGACY: Returns a raw Map<String, Object> — "duck-typed" response.
     * Migration: Return a typed LoginResponseDTO record.
     */
    @Transactional
    public Map<String, Object> login(LoginRequestDTO loginRequest) {
        logger.info("Login attempt for: " + loginRequest.getEmail());

        // Authenticate via Spring Security's AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(),
                loginRequest.getPassword()
            )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate JWT
        String token = jwtTokenProvider.generateToken(authentication);

        // Update last login timestamp
        // LEGACY: Direct repository call in service — no domain event
        userRepository.updateLastLogin(
            getUserIdByEmail(loginRequest.getEmail()),
            LocalDateTime.now()
        );

        // Write audit log entry
        User user = userRepository.findByEmailIgnoreCase(loginRequest.getEmail()).orElse(null);
        if (user != null) {
            AuditLog auditLog = new AuditLog(
                Constants.ENTITY_USER,
                user.getId(),
                Constants.AUDIT_ACTION_LOGIN,
                user.getEmail(),
                "Successful login"
            );
            auditLogRepository.save(auditLog);
        }

        logger.info("Login successful for: " + loginRequest.getEmail());

        // LEGACY: Raw Map response — verbose and untyped
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", 86400);  // LEGACY: hardcoded 24h in seconds
        if (user != null) {
            response.put("user", UserDTO.fromEntity(user));
        }
        return response;
    }

    /**
     * Logout — invalidate the security context.
     *
     * LEGACY: Stateless JWT — true server-side logout requires a token blacklist.
     * This implementation simply clears the SecurityContext (no-op for stateless JWT).
     * Migration: Implement a Redis-based token blacklist, or use Spring Security OAuth2
     * token revocation if using an OAuth2 authorization server.
     */
    @Transactional
    public void logout(String email) {
        logger.info("Logout for: " + email);
        SecurityContextHolder.clearContext();

        // Audit the logout
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            AuditLog auditLog = new AuditLog(
                Constants.ENTITY_USER,
                user.getId(),
                Constants.AUDIT_ACTION_LOGOUT,
                user.getEmail(),
                "User logged out"
            );
            auditLogRepository.save(auditLog);
        });
    }

    /**
     * Get the currently authenticated user's profile.
     */
    @Transactional(readOnly = true)
    public UserDTO getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        String email = ((UserDetails) auth.getPrincipal()).getUsername();
        return userRepository.findByEmailIgnoreCase(email)
            .map(UserDTO::fromEntity)
            .orElse(null);
    }

    // --------------------------------------------------------
    // Private helpers
    // --------------------------------------------------------

    private Long getUserIdByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .map(User::getId)
            .orElse(null);
    }
}
