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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private User activeUser;

    @Before
    public void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setEmail("agent@kemper.com");
        activeUser.setPasswordHash("$2a$10$hashedpassword");
        activeUser.setFirstName("Test");
        activeUser.setLastName("Agent");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
    }

    @Test
    public void loadUserByUsername_ActiveUser_ReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertNotNull(details);
        assertEquals("agent@kemper.com", details.getUsername());
        assertEquals("$2a$10$hashedpassword", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
    }

    @Test
    public void loadUserByUsername_AgentRole_HasRoleAgentAuthority() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertTrue(details.getAuthorities().stream()
            .anyMatch(a -> "ROLE_AGENT".equals(a.getAuthority())));
    }

    @Test
    public void loadUserByUsername_AdminRole_HasRoleAdminAuthority() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertTrue(details.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_UserNotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        userDetailsService.loadUserByUsername("unknown@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_InactiveUser_ThrowsException() {
        activeUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        userDetailsService.loadUserByUsername("agent@kemper.com");
    }
}
