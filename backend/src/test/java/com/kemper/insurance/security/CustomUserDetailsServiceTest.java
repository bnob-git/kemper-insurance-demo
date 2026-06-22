package com.kemper.insurance.security;

import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CustomUserDetailsService.
 */
@RunWith(MockitoJUnitRunner.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private User activeUser;
    private User inactiveUser;

    @Before
    public void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setEmail("agent@kemper.com");
        activeUser.setPasswordHash("$2a$10$hashedPassword");
        activeUser.setFirstName("John");
        activeUser.setLastName("Doe");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
        activeUser.setCreatedAt(LocalDateTime.now());
        activeUser.setUpdatedAt(LocalDateTime.now());

        inactiveUser = new User();
        inactiveUser.setId(2L);
        inactiveUser.setEmail("disabled@kemper.com");
        inactiveUser.setPasswordHash("$2a$10$hashedPassword");
        inactiveUser.setFirstName("Jane");
        inactiveUser.setLastName("Smith");
        inactiveUser.setRole(User.Role.CUSTOMER);
        inactiveUser.setActive(false);
        inactiveUser.setCreatedAt(LocalDateTime.now());
        inactiveUser.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // loadUserByUsername - success
    // --------------------------------------------------------

    @Test
    public void loadUserByUsername_WithActiveUser_ReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getUsername());
        assertEquals("$2a$10$hashedPassword", result.getPassword());
        assertTrue(result.isEnabled());
        assertTrue(result.isAccountNonLocked());
        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")));
    }

    @Test
    public void loadUserByUsername_WithAdminRole_HasRoleAdmin() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    public void loadUserByUsername_WithCustomerRole_HasRoleCustomer() {
        activeUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }

    // --------------------------------------------------------
    // loadUserByUsername - not found
    // --------------------------------------------------------

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WithNonExistentUser_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        userDetailsService.loadUserByUsername("unknown@kemper.com");
    }

    // --------------------------------------------------------
    // loadUserByUsername - disabled user
    // --------------------------------------------------------

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WithInactiveUser_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("disabled@kemper.com"))
            .thenReturn(Optional.of(inactiveUser));

        userDetailsService.loadUserByUsername("disabled@kemper.com");
    }
}
