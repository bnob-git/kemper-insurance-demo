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
 * LEGACY: JUnit 4 — see PolicyServiceTest for JUnit 5 migration notes.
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
        activeUser = new User("agent@kemper.com", "hashed-password", "Alice", "Adams", User.Role.AGENT);
        activeUser.setId(1L);
        activeUser.setActive(true);
    }

    @Test
    public void testLoadUserByUsernameReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertEquals("agent@kemper.com", details.getUsername());
        assertEquals("hashed-password", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isCredentialsNonExpired());
    }

    @Test
    public void testLoadUserByUsernameMapsRoleToPrefixedAuthority() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertEquals(1, details.getAuthorities().size());
        assertEquals("ROLE_AGENT",
            details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void testLoadUserByUsernameMapsAdminRole() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("admin@kemper.com");

        GrantedAuthority authority = details.getAuthorities().iterator().next();
        assertEquals("ROLE_ADMIN", authority.getAuthority());
    }

    @Test
    public void testLoadUserByUsernameMapsCustomerRole() {
        activeUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("cust@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("cust@kemper.com");

        assertEquals("ROLE_CUSTOMER", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void testLoadUserByUsernameUnknownEmailThrows() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        try {
            userDetailsService.loadUserByUsername("ghost@kemper.com");
            org.junit.Assert.fail("Expected UsernameNotFoundException");
        } catch (UsernameNotFoundException ex) {
            assertTrue(ex.getMessage().contains("ghost@kemper.com"));
        }
    }

    @Test
    public void testLoadUserByUsernameInactiveUserThrows() {
        activeUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        try {
            userDetailsService.loadUserByUsername("agent@kemper.com");
            org.junit.Assert.fail("Expected UsernameNotFoundException");
        } catch (UsernameNotFoundException ex) {
            assertTrue(ex.getMessage().contains("disabled"));
        }
    }

    @Test
    public void testLookupIsDelegatedCaseInsensitivelyToRepository() {
        when(userRepository.findByEmailIgnoreCase("AGENT@KEMPER.COM")).thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("AGENT@KEMPER.COM");

        assertEquals("agent@kemper.com", details.getUsername());
        assertFalse(details.getAuthorities().isEmpty());
    }
}
