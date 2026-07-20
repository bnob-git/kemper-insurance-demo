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
 * LEGACY: JUnit 4 + Mockito.
 */
@RunWith(MockitoJUnitRunner.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    private User activeUser;

    @Before
    public void setUp() {
        activeUser = new User();
        activeUser.setId(3L);
        activeUser.setEmail("agent@kemper.com");
        activeUser.setPasswordHash("$2a$10$hashed");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
    }

    @Test
    public void loadUserByUsername_WhenActive_ReturnsUserDetailsWithRoleAuthority() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = service.loadUserByUsername("agent@kemper.com");

        assertEquals("agent@kemper.com", details.getUsername());
        assertEquals("$2a$10$hashed", details.getPassword());
        assertTrue(details.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")));
        assertTrue(details.isEnabled());
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenNotFound_Throws() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com"))
            .thenReturn(Optional.empty());
        service.loadUserByUsername("ghost@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenDisabled_Throws() {
        activeUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));
        service.loadUserByUsername("agent@kemper.com");
    }

    @Test
    public void loadUserByUsername_MapsAdminRoleToAdminAuthority() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = service.loadUserByUsername("agent@kemper.com");

        assertTrue(details.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }
}
