package com.kemper.insurance.service;

import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.security.JwtTokenProvider;
import com.kemper.insurance.util.Constants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthService.
 *
 * LEGACY: JUnit 4 + manual SecurityContextHolder manipulation.
 * Migration: JUnit 5 + @WithMockUser (spring-security-test).
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private LoginRequestDTO loginRequest;
    private Authentication authentication;

    @Before
    public void setUp() {
        testUser = new User("agent@kemper.com", "hashed", "Alice", "Adams", User.Role.AGENT);
        testUser.setId(7L);

        loginRequest = new LoginRequestDTO("agent@kemper.com", "Str0ngPass");

        authentication = new UsernamePasswordAuthenticationToken(
            "agent@kemper.com", "Str0ngPass", Collections.emptyList());

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn("jwt-token");
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // login
    // --------------------------------------------------------

    @Test
    public void testLoginReturnsTokenPayload() {
        Map<String, Object> response = authService.login(loginRequest);

        assertEquals("jwt-token", response.get("token"));
        assertEquals("Bearer", response.get("tokenType"));
        assertEquals(86400, response.get("expiresIn"));
        assertNotNull(response.get("user"));
        assertEquals("agent@kemper.com", ((UserDTO) response.get("user")).getEmail());
    }

    @Test
    public void testLoginPopulatesSecurityContext() {
        authService.login(loginRequest);
        assertSame(authentication, SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testLoginPassesCredentialsToAuthenticationManager() {
        authService.login(loginRequest);

        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertEquals("agent@kemper.com", captor.getValue().getPrincipal());
        assertEquals("Str0ngPass", captor.getValue().getCredentials());
    }

    @Test
    public void testLoginUpdatesLastLogin() {
        authService.login(loginRequest);
        verify(userRepository).updateLastLogin(eq(7L), any(LocalDateTime.class));
    }

    @Test
    public void testLoginWritesLoginAuditLog() {
        authService.login(loginRequest);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(Constants.ENTITY_USER, captor.getValue().getEntityType());
        assertEquals(Constants.AUDIT_ACTION_LOGIN, captor.getValue().getAction());
        assertEquals("agent@kemper.com", captor.getValue().getPerformedBy());
        assertEquals(Long.valueOf(7L), captor.getValue().getEntityId());
    }

    @Test
    public void testLoginWithUnknownUserStillReturnsTokenWithoutUserPayload() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.empty());

        Map<String, Object> response = authService.login(loginRequest);

        assertEquals("jwt-token", response.get("token"));
        assertNull(response.get("user"));
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    @Test(expected = BadCredentialsException.class)
    public void testLoginPropagatesBadCredentials() {
        when(authenticationManager.authenticate(any(Authentication.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        authService.login(loginRequest);
    }

    @Test
    public void testLoginFailureDoesNotWriteAuditLogOrToken() {
        when(authenticationManager.authenticate(any(Authentication.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        try {
            authService.login(loginRequest);
            org.junit.Assert.fail("Expected BadCredentialsException");
        } catch (BadCredentialsException expected) {
            verify(jwtTokenProvider, never()).generateToken(any(Authentication.class));
            verify(auditLogRepository, never()).save(any(AuditLog.class));
        }
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void testLogoutClearsSecurityContext() {
        SecurityContextHolder.getContext().setAuthentication(authentication);

        authService.logout("agent@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testLogoutWritesLogoutAuditLog() {
        authService.logout("agent@kemper.com");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(Constants.AUDIT_ACTION_LOGOUT, captor.getValue().getAction());
    }

    @Test
    public void testLogoutUnknownUserSkipsAuditLog() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        authService.logout("ghost@kemper.com");

        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void testGetCurrentUserReturnsProfile() {
        UserDetails principal = org.springframework.security.core.userdetails.User.builder()
            .username("agent@kemper.com")
            .password("hashed")
            .authorities(Collections.emptyList())
            .build();
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(principal, null, Collections.emptyList()));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
        assertEquals(User.Role.AGENT, result.getRole());
    }

    @Test
    public void testGetCurrentUserReturnsNullWhenNoAuthentication() {
        SecurityContextHolder.clearContext();
        assertNull(authService.getCurrentUser());
    }

    @Test
    public void testGetCurrentUserReturnsNullWhenNotAuthenticated() {
        UsernamePasswordAuthenticationToken unauthenticated =
            new UsernamePasswordAuthenticationToken("agent@kemper.com", "pwd");
        assertFalse(unauthenticated.isAuthenticated());
        SecurityContextHolder.getContext().setAuthentication(unauthenticated);

        assertNull(authService.getCurrentUser());
    }

    @Test
    public void testGetCurrentUserReturnsNullWhenUserMissingFromDatabase() {
        UserDetails principal = org.springframework.security.core.userdetails.User.builder()
            .username("ghost@kemper.com")
            .password("hashed")
            .authorities(Collections.emptyList())
            .build();
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(principal, null, Collections.emptyList()));
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        assertNull(authService.getCurrentUser());
    }
}
