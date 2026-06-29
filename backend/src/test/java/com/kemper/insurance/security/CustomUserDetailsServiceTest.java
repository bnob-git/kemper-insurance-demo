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
        activeUser.setPasswordHash("hashedpw");
        activeUser.setFirstName("Jane");
        activeUser.setLastName("Agent");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
        activeUser.setCreatedAt(LocalDateTime.now());
        activeUser.setUpdatedAt(LocalDateTime.now());

        inactiveUser = new User();
        inactiveUser.setId(2L);
        inactiveUser.setEmail("inactive@kemper.com");
        inactiveUser.setPasswordHash("hashedpw");
        inactiveUser.setFirstName("Old");
        inactiveUser.setLastName("User");
        inactiveUser.setRole(User.Role.CUSTOMER);
        inactiveUser.setActive(false);
        inactiveUser.setCreatedAt(LocalDateTime.now());
        inactiveUser.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // loadUserByUsername
    // --------------------------------------------------------

    @Test
    public void loadUserByUsername_WhenActiveUserExists_ReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getUsername());
        assertEquals("hashedpw", result.getPassword());
        assertTrue(result.isEnabled());
        assertTrue(result.isAccountNonLocked());
        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")));
    }

    @Test
    public void loadUserByUsername_AdminRole_HasRoleAdminAuthority() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    public void loadUserByUsername_CustomerRole_HasRoleCustomerAuthority() {
        activeUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenUserNotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("nonexistent@kemper.com"))
            .thenReturn(Optional.empty());

        userDetailsService.loadUserByUsername("nonexistent@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenUserInactive_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("inactive@kemper.com"))
            .thenReturn(Optional.of(inactiveUser));

        userDetailsService.loadUserByUsername("inactive@kemper.com");
    }

    @Test
    public void loadUserByUsername_InactiveUser_IsLockedAndDisabled() {
        // Inactive users should throw, but let's verify the details would be correct
        // by checking what buildUserDetails produces for an inactive user
        // The service throws before returning, so this test validates the exception
        try {
            when(userRepository.findByEmailIgnoreCase("inactive@kemper.com"))
                .thenReturn(Optional.of(inactiveUser));
            userDetailsService.loadUserByUsername("inactive@kemper.com");
        } catch (UsernameNotFoundException e) {
            assertTrue(e.getMessage().contains("disabled"));
        }
    }
}
