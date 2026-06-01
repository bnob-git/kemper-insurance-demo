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
    private CustomUserDetailsService customUserDetailsService;

    private User activeUser;
    private User inactiveUser;

    @Before
    public void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setEmail("active@kemper.com");
        activeUser.setPasswordHash("$2a$10$hashed");
        activeUser.setFirstName("Active");
        activeUser.setLastName("User");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
        activeUser.setCreatedAt(LocalDateTime.now());
        activeUser.setUpdatedAt(LocalDateTime.now());

        inactiveUser = new User();
        inactiveUser.setId(2L);
        inactiveUser.setEmail("inactive@kemper.com");
        inactiveUser.setPasswordHash("$2a$10$hashed");
        inactiveUser.setFirstName("Inactive");
        inactiveUser.setLastName("User");
        inactiveUser.setRole(User.Role.CUSTOMER);
        inactiveUser.setActive(false);
        inactiveUser.setCreatedAt(LocalDateTime.now());
        inactiveUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    public void loadUserByUsername_ActiveUser_ReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("active@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("active@kemper.com");

        assertNotNull(userDetails);
        assertEquals("active@kemper.com", userDetails.getUsername());
        assertEquals("$2a$10$hashed", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")));
    }

    @Test
    public void loadUserByUsername_AdminUser_HasAdminRole() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("active@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("active@kemper.com");

        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    public void loadUserByUsername_CustomerUser_HasCustomerRole() {
        activeUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("active@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("active@kemper.com");

        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_UserNotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("nonexistent@kemper.com"))
            .thenReturn(Optional.empty());

        customUserDetailsService.loadUserByUsername("nonexistent@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_InactiveUser_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("inactive@kemper.com"))
            .thenReturn(Optional.of(inactiveUser));

        customUserDetailsService.loadUserByUsername("inactive@kemper.com");
    }
}
