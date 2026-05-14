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

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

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
        activeUser.setId(1L);
        activeUser.setEmail("agent@kemper.com");
        activeUser.setPasswordHash("hashed");
        activeUser.setFirstName("John");
        activeUser.setLastName("Doe");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
    }

    @Test
    public void loadUserByUsername_success() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = service.loadUserByUsername("agent@kemper.com");

        assertEquals("agent@kemper.com", details.getUsername());
        assertEquals("hashed", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")));
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_notFound() {
        when(userRepository.findByEmailIgnoreCase("missing@kemper.com")).thenReturn(Optional.empty());
        service.loadUserByUsername("missing@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_disabledUser() {
        activeUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));
        service.loadUserByUsername("agent@kemper.com");
    }

    @Test
    public void loadUserByUsername_adminRole() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = service.loadUserByUsername("agent@kemper.com");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    public void loadUserByUsername_customerRole() {
        activeUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(activeUser));

        UserDetails details = service.loadUserByUsername("agent@kemper.com");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }
}
