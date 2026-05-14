package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.util.Constants;
import com.kemper.insurance.util.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for User management.
 *
 * LEGACY patterns:
 *   - Field @Autowired
 *   - Log4j 1.x
 *   - Manual DTO mapping
 *   - Manual audit log writes
 *   - Manual password validation
 */
@Service
public class UserService {

    // LEGACY: Log4j 1.x
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    // LEGACY: Field injection
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditLogRepository auditLogRepository;

    // --------------------------------------------------------
    // READ
    // --------------------------------------------------------

    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
            .map(UserDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_USER, "id", id));
        return UserDTO.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_USER, "email", email));
        return UserDTO.fromEntity(user);
    }

    // --------------------------------------------------------
    // CREATE
    // --------------------------------------------------------

    @Transactional
    public UserDTO createUser(UserDTO dto) {
        logger.info("Creating user: " + dto.getEmail());

        // Check for duplicate email
        if (userRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + dto.getEmail());
        }

        // Validate password
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required when creating a user");
        }
        List<String> passwordErrors = ValidationUtils.validatePassword(dto.getPassword());
        if (!passwordErrors.isEmpty()) {
            throw new IllegalArgumentException("Password validation failed: " + String.join(", ", passwordErrors));
        }

        // Validate agent code uniqueness if provided
        if (dto.getAgentCode() != null && !dto.getAgentCode().isBlank()) {
            if (userRepository.existsByAgentCode(dto.getAgentCode())) {
                throw new IllegalArgumentException("Agent code already in use: " + dto.getAgentCode());
            }
        }

        User user = new User();
        user.setEmail(dto.getEmail().toLowerCase().trim());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setAgentCode(dto.getAgentCode());
        user.setRole(dto.getRole());
        user.setActive(true);

        User saved = userRepository.save(user);

        writeAuditLog(Constants.ENTITY_USER, saved.getId(),
            Constants.AUDIT_ACTION_CREATE,
            "User created: " + saved.getEmail() + " role=" + saved.getRole());

        logger.info("Created user: " + saved.getEmail());
        return UserDTO.fromEntity(saved);
    }

    // --------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------

    @Transactional
    public UserDTO updateUser(Long id, UserDTO dto) {
        logger.info("Updating user ID: " + id);

        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_USER, "id", id));

        // Update fields if provided
        if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null)  user.setLastName(dto.getLastName());
        if (dto.getAgentCode() != null) user.setAgentCode(dto.getAgentCode());
        if (dto.getRole() != null)      user.setRole(dto.getRole());

        // Password change
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            List<String> passwordErrors = ValidationUtils.validatePassword(dto.getPassword());
            if (!passwordErrors.isEmpty()) {
                throw new IllegalArgumentException(
                    "Password validation failed: " + String.join(", ", passwordErrors));
            }
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }

        User updated = userRepository.save(user);

        writeAuditLog(Constants.ENTITY_USER, updated.getId(),
            Constants.AUDIT_ACTION_UPDATE,
            "User updated: " + updated.getEmail());

        return UserDTO.fromEntity(updated);
    }

    /**
     * Deactivate (soft-delete) a user account.
     */
    @Transactional
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_USER, "id", id));
        user.setActive(false);
        userRepository.save(user);

        writeAuditLog(Constants.ENTITY_USER, id,
            Constants.AUDIT_ACTION_UPDATE,
            "User deactivated: " + user.getEmail());
    }

    // --------------------------------------------------------
    // Private helpers
    // --------------------------------------------------------

    private void writeAuditLog(String entityType, Long entityId, String action, String details) {
        try {
            String performedBy = getCurrentUserEmail();
            AuditLog log = new AuditLog(entityType, entityId, action, performedBy, details);
            auditLogRepository.save(log);
        } catch (Exception e) {
            logger.error("Failed to write audit log: " + e.getMessage());
        }
    }

    private String getCurrentUserEmail() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) return auth.getName();
        } catch (Exception ignored) {}
        return "system";
    }
}
