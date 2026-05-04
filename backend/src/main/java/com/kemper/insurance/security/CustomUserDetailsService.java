package com.kemper.insurance.security;

import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;

/**
 * Spring Security UserDetailsService implementation.
 * Loads user credentials from the database for authentication.
 *
 * LEGACY: Log4j 1.x Logger used directly.
 * Migration: SLF4J facade.
 *
 * LEGACY: Field @Autowired — anti-pattern.
 * Migration: Constructor injection.
 *
 * LEGACY: Single role per user mapped to a single GrantedAuthority.
 * Migration: Spring Boot 3.x apps typically use authorities directly
 * and avoid the "ROLE_" prefix ceremony by configuring hasAuthority() instead of hasRole().
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    // LEGACY: Log4j 1.x — Migration: SLF4J
    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    // LEGACY: Field injection — Migration: constructor injection
    @Autowired
    private UserRepository userRepository;

    /**
     * Load a user by their email address (used as the Spring Security "username").
     *
     * LEGACY: @Transactional here because the User entity may have lazy-loaded
     * relationships needed downstream. Spring Boot with open-session-in-view
     * (spring.jpa.open-in-view=true, which is the default) would handle this
     * automatically, though that default is itself controversial.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> {
                logger.warn("User not found with email: " + email);
                return new UsernameNotFoundException("User not found with email: " + email);
            });

        if (!user.isActive()) {
            logger.warn("Attempt to authenticate disabled user: " + email);
            throw new UsernameNotFoundException("User account is disabled: " + email);
        }

        logger.debug("Successfully loaded user: " + email + " with role: " + user.getRole());
        return buildUserDetails(user);
    }

    /**
     * Build Spring Security UserDetails from our domain User entity.
     *
     * LEGACY: Using Spring Security's built-in User class as UserDetails implementation.
     * This is still valid; some codebases create a custom UserDetails implementation
     * to carry additional fields like userId or role enum.
     */
    private UserDetails buildUserDetails(User user) {
        Collection<GrantedAuthority> authorities = mapRoleToAuthority(user.getRole());

        return org.springframework.security.core.userdetails.User.builder()
            .username(user.getEmail())
            .password(user.getPasswordHash())
            .authorities(authorities)
            .accountExpired(false)
            .accountLocked(!user.isActive())
            .credentialsExpired(false)
            .disabled(!user.isActive())
            .build();
    }

    /**
     * LEGACY: Manual role → authority mapping.
     * Spring Security expects "ROLE_" prefix for hasRole() checks.
     * Migration: Consider using hasAuthority("ADMIN") directly and dropping the prefix.
     */
    private Collection<GrantedAuthority> mapRoleToAuthority(User.Role role) {
        // LEGACY: Single role, single authority — no group/hierarchy support
        return Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_" + role.name())
        );
    }
}
