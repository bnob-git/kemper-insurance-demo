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

    private User testUser;

    @Before
    public void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("j.martinez@kemper.com");
        testUser.setPasswordHash("$2a$10$hashedpassword");
        testUser.setFirstName("Jose");
        testUser.setLastName("Martinez");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
    }

    @Test
    public void loadUserByUsername_WithActiveUser_ReturnsEnabledUserDetails() {
        stubLookup(testUser.getEmail());

        UserDetails details = userDetailsService.loadUserByUsername(testUser.getEmail());

        assertEquals(testUser.getEmail(), details.getUsername());
        assertEquals(testUser.getPasswordHash(), details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isCredentialsNonExpired());
    }

    @Test
    public void loadUserByUsername_MapsRoleToPrefixedAuthority() {
        stubLookup(testUser.getEmail());

        UserDetails details = userDetailsService.loadUserByUsername(testUser.getEmail());

        assertEquals(1, details.getAuthorities().size());
        GrantedAuthority authority = details.getAuthorities().iterator().next();
        assertEquals("ROLE_AGENT", authority.getAuthority());
    }

    @Test
    public void loadUserByUsername_ForAdminRole_MapsRoleAdminAuthority() {
        testUser.setRole(User.Role.ADMIN);
        stubLookup(testUser.getEmail());

        UserDetails details = userDetailsService.loadUserByUsername(testUser.getEmail());

        assertEquals("ROLE_ADMIN", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    public void loadUserByUsername_ForCustomerRole_MapsRoleCustomerAuthority() {
        testUser.setRole(User.Role.CUSTOMER);
        stubLookup(testUser.getEmail());

        UserDetails details = userDetailsService.loadUserByUsername(testUser.getEmail());

        assertEquals("ROLE_CUSTOMER", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenUserNotFound_ThrowsUsernameNotFoundException() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        userDetailsService.loadUserByUsername("ghost@kemper.com");
    }

    @Test(expected = UsernameNotFoundException.class)
    public void loadUserByUsername_WhenUserDisabled_ThrowsUsernameNotFoundException() {
        testUser.setActive(false);
        stubLookup(testUser.getEmail());

        userDetailsService.loadUserByUsername(testUser.getEmail());
    }

    @Test
    public void loadUserByUsername_LookupIsDelegatedCaseInsensitively() {
        stubLookup("J.Martinez@KEMPER.com");

        UserDetails details = userDetailsService.loadUserByUsername("J.Martinez@KEMPER.com");

        assertEquals("j.martinez@kemper.com", details.getUsername());
        assertFalse(details.getAuthorities().isEmpty());
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private void stubLookup(String email) {
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(testUser));
    }
}
