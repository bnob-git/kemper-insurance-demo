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
    private User disabledUser;

    @Before
    public void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setEmail("agent@kemper.com");
        activeUser.setPasswordHash("$2a$10$hashedpassword");
        activeUser.setFirstName("Jane");
        activeUser.setLastName("Doe");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
        activeUser.setCreatedAt(LocalDateTime.now());
        activeUser.setUpdatedAt(LocalDateTime.now());

        disabledUser = new User();
        disabledUser.setId(2L);
        disabledUser.setEmail("disabled@kemper.com");
        disabledUser.setPasswordHash("$2a$10$hashedpassword");
        disabledUser.setFirstName("Disabled");
        disabledUser.setLastName("User");
        disabledUser.setRole(User.Role.CUSTOMER);
        disabledUser.setActive(false);
        disabledUser.setCreatedAt(LocalDateTime.now());
        disabledUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    public void loadUserByUsername_ActiveUser_ReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("agent@kemper.com");

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getUsername());
        assertEquals("$2a$10$hashedpassword", result.getPassword());
        assertTrue(result.isEnabled());
        assertTrue(result.isAccountNonLocked());
        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")));
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_UserNotFound_ThrowsUsernameNotFound() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        userDetailsService.loadUserByUsername("unknown@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_DisabledUser_ThrowsUsernameNotFound() {
        when(userRepository.findByEmailIgnoreCase("disabled@kemper.com"))
            .thenReturn(Optional.of(disabledUser));

        userDetailsService.loadUserByUsername("disabled@kemper.com");
    }

    @Test
    public void loadUserByUsername_AdminRole_HasRoleAdminAuthority() {
        User admin = new User();
        admin.setId(3L);
        admin.setEmail("admin@kemper.com");
        admin.setPasswordHash("$2a$10$hashedpassword");
        admin.setFirstName("Admin");
        admin.setLastName("User");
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
    public void loadUserByUsername_CustomerRole_HasRoleCustomerAuthority() {
        User customer = new User();
        customer.setId(4L);
        customer.setEmail("customer@email.com");
        customer.setPasswordHash("$2a$10$hashedpassword");
        customer.setFirstName("Customer");
        customer.setLastName("User");
        customer.setRole(User.Role.CUSTOMER);
        customer.setActive(true);
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());

        when(userRepository.findByEmailIgnoreCase("customer@email.com"))
            .thenReturn(Optional.of(customer));

        UserDetails result = userDetailsService.loadUserByUsername("customer@email.com");

        assertTrue(result.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }
}
