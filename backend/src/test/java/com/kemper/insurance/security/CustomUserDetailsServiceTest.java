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
 * LEGACY: JUnit 4 + Mockito runner — Migration: JUnit 5 + MockitoExtension.
 */
@RunWith(MockitoJUnitRunner.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private User activeUser;

    @Before
    public void setUp() {
        activeUser = new User("agent@kemper.com", "$2a$10$hash", "Dana", "Reed", User.Role.AGENT);
        activeUser.setId(1L);
        activeUser.setActive(true);
    }

    @Test
    public void loadUserByUsername_WithActiveUser_ReturnsEnabledUserDetails() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertEquals("agent@kemper.com", details.getUsername());
        assertEquals("$2a$10$hash", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isCredentialsNonExpired());
    }

    @Test
    public void loadUserByUsername_MapsRoleToPrefixedAuthority() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertEquals(1, details.getAuthorities().size());
        assertEquals("ROLE_AGENT", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void loadUserByUsername_ForAdminRole_MapsRoleAdminAuthority() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("admin@kemper.com");

        GrantedAuthority authority = details.getAuthorities().iterator().next();
        assertEquals("ROLE_ADMIN", authority.getAuthority());
    }

    @Test
    public void loadUserByUsername_ForCustomerRole_MapsRoleCustomerAuthority() {
        activeUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("cust@kemper.com")).thenReturn(Optional.of(activeUser));

        assertEquals("ROLE_CUSTOMER",
            userDetailsService.loadUserByUsername("cust@kemper.com")
                              .getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void loadUserByUsername_WhenUserMissing_ThrowsUsernameNotFound() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        try {
            userDetailsService.loadUserByUsername("ghost@kemper.com");
            throw new AssertionError("Expected UsernameNotFoundException");
        } catch (UsernameNotFoundException ex) {
            assertTrue(ex.getMessage().contains("ghost@kemper.com"));
            assertFalse(ex.getMessage().contains("disabled"));
        }
    }

    @Test
    public void loadUserByUsername_WhenUserDisabled_ThrowsUsernameNotFound() {
        activeUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        try {
            userDetailsService.loadUserByUsername("agent@kemper.com");
            throw new AssertionError("Expected UsernameNotFoundException");
        } catch (UsernameNotFoundException ex) {
            assertTrue(ex.getMessage().contains("disabled"));
        }
    }
}
