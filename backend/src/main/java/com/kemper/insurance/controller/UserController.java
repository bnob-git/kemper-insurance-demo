package com.kemper.insurance.controller;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST controller for User management endpoints.
 *
 * LEGACY patterns:
 *   - Field @Autowired
 *   - Log4j 1.x
 *   - javax.validation
 *   - Role-based security via @PreAuthorize strings
 *
 * Migration: constructor injection, SLF4J, jakarta.validation,
 * @EnableMethodSecurity (Spring Security 6.x).
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    // LEGACY: Log4j 1.x
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    // LEGACY: Field injection
    @Autowired
    private UserService userService;

    // --------------------------------------------------------
    // GET /api/users
    // --------------------------------------------------------

    /**
     * List all users. Admin only.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<UserDTO>>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponseDTO.success(users));
    }

    // --------------------------------------------------------
    // GET /api/users/{id}
    // --------------------------------------------------------

    /**
     * Get a specific user by ID. Admin and agents can look up any user;
     * customers can only look up themselves (LEGACY: not enforced here — see migration note).
     *
     * LEGACY: No ownership check — any authenticated agent/admin can view any user.
     * Migration: Add ownership check or use Spring Security's @PostAuthorize
     * with custom expression to verify the requesting user owns the resource.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getUserById(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponseDTO.success(user));
    }

    // --------------------------------------------------------
    // POST /api/users
    // --------------------------------------------------------

    /**
     * Create a new user account. Admin only.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<UserDTO>> createUser(
            @Valid @RequestBody UserDTO userDTO) {
        logger.info("Create user request: " + userDTO.getEmail());
        UserDTO created = userService.createUser(userDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(ApiResponseDTO.success("User created", created));
    }
}
