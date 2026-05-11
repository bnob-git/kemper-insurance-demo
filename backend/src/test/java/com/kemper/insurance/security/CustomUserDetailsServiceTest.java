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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CustomUserDetailsService}.
 *
 * LEGACY: JUnit 4 + Mockito @InjectMocks.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User activeUser;

    @Before
    public void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setEmail("user@kemper.com");
        activeUser.setPasswordHash("$2a$10$hashedpassword");
        activeUser.setFirstName("Sample");
        activeUser.setLastName("User");
        activeUser.setRole(User.Role.AGENT);
        activeUser.setActive(true);
    }

    // --------------------------------------------------------
    // loadUserByUsername
    // --------------------------------------------------------

    @Test
    public void loadUserByUsername_WhenUserExistsAndActive_ReturnsUserDetails() {
        when(userRepository.findByEmailIgnoreCase("user@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = customUserDetailsService.loadUserByUsername("user@kemper.com");

        assertNotNull(details);
        assertEquals("user@kemper.com", details.getUsername());
        assertEquals("$2a$10$hashedpassword", details.getPassword());
        assertTrue(details.isEnabled());
        assertFalse(details.isAccountNonLocked() == false); // not locked
        assertEquals(1, details.getAuthorities().size());
        assertEquals("ROLE_AGENT", details.getAuthorities().iterator().next().getAuthority());

        verify(userRepository).findByEmailIgnoreCase("user@kemper.com");
    }

    @Test
    public void loadUserByUsername_MapsAdminRoleToRoleAdmin() {
        activeUser.setRole(User.Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = customUserDetailsService.loadUserByUsername("admin@kemper.com");

        assertEquals("ROLE_ADMIN", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void loadUserByUsername_MapsCustomerRoleToRoleCustomer() {
        activeUser.setRole(User.Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("customer@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        UserDetails details = customUserDetailsService.loadUserByUsername("customer@kemper.com");

        assertEquals("ROLE_CUSTOMER", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenUserNotFound_ThrowsUsernameNotFound() {
        when(userRepository.findByEmailIgnoreCase("missing@kemper.com"))
            .thenReturn(Optional.empty());

        customUserDetailsService.loadUserByUsername("missing@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenUserDisabled_ThrowsUsernameNotFound() {
        activeUser.setActive(false);
        when(userRepository.findByEmailIgnoreCase("disabled@kemper.com"))
            .thenReturn(Optional.of(activeUser));

        customUserDetailsService.loadUserByUsername("disabled@kemper.com");
    }
}
