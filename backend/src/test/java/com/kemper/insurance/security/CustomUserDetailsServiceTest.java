package com.kemper.insurance.security;

import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CustomUserDetailsService.
 *
 * LEGACY: JUnit 4 + Mockito runner; single-role → single "ROLE_x" authority mapping.
 * Migration: JUnit 5 and authority-based checks without the ROLE_ prefix.
 */
@RunWith(MockitoJUnitRunner.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User testUser;

    @Before
    public void setUp() {
        testUser = new User();
        testUser.setId(7L);
        testUser.setEmail("j.martinez@kemper.com");
        testUser.setPasswordHash("$2a$10$hash");
        testUser.setFirstName("Jose");
        testUser.setLastName("Martinez");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
    }

    // --------------------------------------------------------
    // Happy path
    // --------------------------------------------------------

    @Test
    public void loadUserByUsername_WithActiveUser_ReturnsEnabledUserDetails() {
        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com")).thenReturn(Optional.of(testUser));

        UserDetails result = customUserDetailsService.loadUserByUsername("j.martinez@kemper.com");

        assertEquals("j.martinez@kemper.com", result.getUsername());
        assertEquals("$2a$10$hash", result.getPassword());
        assertTrue(result.isEnabled());
        assertTrue(result.isAccountNonLocked());
        assertTrue(result.isAccountNonExpired());
        assertTrue(result.isCredentialsNonExpired());
    }

    @Test
    public void loadUserByUsername_MapsAgentRoleToPrefixedAuthority() {
        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com")).thenReturn(Optional.of(testUser));

        UserDetails result = customUserDetailsService.loadUserByUsername("j.martinez@kemper.com");

        assertEquals(1, result.getAuthorities().size());
        assertEquals("ROLE_AGENT", result.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void loadUserByUsername_MapsAdminRoleToPrefixedAuthority() {
        testUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com")).thenReturn(Optional.of(testUser));

        UserDetails result = customUserDetailsService.loadUserByUsername("admin@kemper.com");

        assertEquals("ROLE_ADMIN", firstAuthority(result));
    }

    @Test
    public void loadUserByUsername_MapsCustomerRoleToPrefixedAuthority() {
        testUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com")).thenReturn(Optional.of(testUser));

        UserDetails result = customUserDetailsService.loadUserByUsername("sarah.johnson@email.com");

        assertEquals("ROLE_CUSTOMER", firstAuthority(result));
    }

    @Test
    public void loadUserByUsername_LooksUpEmailCaseInsensitively() {
        when(userRepository.findByEmailIgnoreCase("J.Martinez@Kemper.com")).thenReturn(Optional.of(testUser));

        assertEquals("j.martinez@kemper.com",
            customUserDetailsService.loadUserByUsername("J.Martinez@Kemper.com").getUsername());
    }

    // --------------------------------------------------------
    // Failure paths
    // --------------------------------------------------------

    @Test
    public void loadUserByUsername_WhenUserMissing_ThrowsUsernameNotFound() {
        when(userRepository.findByEmailIgnoreCase("nobody@kemper.com")).thenReturn(Optional.empty());

        try {
            customUserDetailsService.loadUserByUsername("nobody@kemper.com");
            throw new AssertionError("Expected UsernameNotFoundException");
        } catch (UsernameNotFoundException ex) {
            assertEquals("User not found with email: nobody@kemper.com", ex.getMessage());
        }
    }

    @Test
    public void loadUserByUsername_WhenAccountDeactivated_ThrowsUsernameNotFound() {
        testUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com")).thenReturn(Optional.of(testUser));

        try {
            customUserDetailsService.loadUserByUsername("j.martinez@kemper.com");
            throw new AssertionError("Expected UsernameNotFoundException");
        } catch (UsernameNotFoundException ex) {
            assertEquals("User account is disabled: j.martinez@kemper.com", ex.getMessage());
            assertFalse("the deactivated flag is the reason for rejection", testUser.isActive());
        }
    }

    private String firstAuthority(UserDetails details) {
        GrantedAuthority authority = details.getAuthorities().iterator().next();
        return authority.getAuthority();
    }
}
