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

import static org.junit.Assert.*;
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
        activeUser.setPasswordHash("encoded-hash");
        activeUser.setFirstName("John");
        activeUser.setLastName("Doe");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
        activeUser.setCreatedAt(LocalDateTime.now());
        activeUser.setUpdatedAt(LocalDateTime.now());

        inactiveUser = new User();
        inactiveUser.setId(2L);
        inactiveUser.setEmail("disabled@kemper.com");
        inactiveUser.setPasswordHash("encoded-hash");
        inactiveUser.setFirstName("Disabled");
        inactiveUser.setLastName("User");
        inactiveUser.setRole(User.Role.CUSTOMER);
        inactiveUser.setActive(false);
        inactiveUser.setCreatedAt(LocalDateTime.now());
        inactiveUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    public void loadUserByUsername_ActiveUser_ReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getUsername());
        assertEquals("encoded-hash", result.getPassword());
        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")));
        assertTrue(result.isEnabled());
        assertTrue(result.isAccountNonLocked());
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_UserNotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("nobody@kemper.com"))
            .thenReturn(Optional.empty());

        userDetailsService.loadUserByUsername("nobody@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_InactiveUser_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("disabled@kemper.com"))
            .thenReturn(Optional.of(inactiveUser));

        userDetailsService.loadUserByUsername("disabled@kemper.com");
    }

    @Test
    public void loadUserByUsername_AdminRole_HasRoleAdmin() {
        User admin = new User();
        admin.setId(3L);
        admin.setEmail("admin@kemper.com");
        admin.setPasswordHash("hash");
        admin.setFirstName("Admin");
        admin.setLastName("Admin");
        admin.setRole(User.Role.ADMIN);
        admin.setActive(true);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUpdatedAt(LocalDateTime.now());

        when(userRepository.findByEmailIgnoreCase("admin@kemper.com"))
            .thenReturn(Optional.of(admin));

        UserDetails result = userDetailsService.loadUserByUsername("admin@kemper.com");

        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    public void loadUserByUsername_CustomerRole_HasRoleCustomer() {
        User customer = new User();
        customer.setId(4L);
        customer.setEmail("customer@kemper.com");
        customer.setPasswordHash("hash");
        customer.setFirstName("Cust");
        customer.setLastName("Omer");
        customer.setRole(User.Role.CUSTOMER);
        customer.setActive(true);
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());

        when(userRepository.findByEmailIgnoreCase("customer@kemper.com"))
            .thenReturn(Optional.of(customer));

        UserDetails result = userDetailsService.loadUserByUsername("customer@kemper.com");

        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }
}
