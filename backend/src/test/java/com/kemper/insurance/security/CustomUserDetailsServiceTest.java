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

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CustomUserDetailsService}.
 *
 * LEGACY: JUnit 4 + Mockito. Migration: JUnit 5 (Jupiter).
 */
@RunWith(MockitoJUnitRunner.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User activeUser;

    @Before
    public void setUp() {
        activeUser = new User();
        activeUser.setId(3L);
        activeUser.setEmail("sarah.johnson@email.com");
        activeUser.setPasswordHash("$2a$10$hashedpassword");
        activeUser.setRole(User.Role.CUSTOMER);
        activeUser.setActive(true);
    }

    @Test
    public void loadUserByUsername_WhenActive_ReturnsUserDetailsWithRoleAuthority() {
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = customUserDetailsService.loadUserByUsername("sarah.johnson@email.com");

        assertEquals("sarah.johnson@email.com", details.getUsername());
        assertEquals("$2a$10$hashedpassword", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }

    @Test
    public void loadUserByUsername_MapsAdminRoleWithPrefix() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com"))
            .thenReturn(Optional.of(activeUser));
        activeUser.setEmail("admin@kemper.com");

        UserDetails details = customUserDetailsService.loadUserByUsername("admin@kemper.com");

        assertTrue(details.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenMissing_ThrowsUsernameNotFound() {
        when(userRepository.findByEmailIgnoreCase("ghost@email.com"))
            .thenReturn(Optional.empty());
        customUserDetailsService.loadUserByUsername("ghost@email.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenDisabled_ThrowsUsernameNotFound() {
        activeUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(activeUser));
        customUserDetailsService.loadUserByUsername("sarah.johnson@email.com");
    }
}
