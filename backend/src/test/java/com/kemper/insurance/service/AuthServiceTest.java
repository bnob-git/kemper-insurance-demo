package com.kemper.insurance.service;

import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.security.JwtTokenProvider;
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
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthService.
 *
 * LEGACY: JUnit 4 + manual SecurityContext setup.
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
    private Authentication authentication;

    @Before
    public void setUp() {
        testUser = new User("agent@kemper.com", "$2a$10$hash", "Dana", "Reed", User.Role.AGENT);
        testUser.setId(1L);
        testUser.setActive(true);

        authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token-value");
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenAndUserPayload() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));

        Map<String, Object> result = authService.login(new LoginRequestDTO("agent@kemper.com", "secret123"));

        assertEquals("jwt-token-value", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        UserDTO userPayload = (UserDTO) result.get("user");
        assertNotNull(userPayload);
        assertEquals("agent@kemper.com", userPayload.getEmail());
        assertNull(userPayload.getPassword());
    }

    @Test
    public void login_PopulatesSecurityContextAndPassesCredentialsToAuthenticationManager() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));

        authService.login(new LoginRequestDTO("agent@kemper.com", "secret123"));

        assertEquals(authentication, SecurityContextHolder.getContext().getAuthentication());

        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(captor.capture());
        UsernamePasswordAuthenticationToken token = (UsernamePasswordAuthenticationToken) captor.getValue();
        assertEquals("agent@kemper.com", token.getPrincipal());
        assertEquals("secret123", token.getCredentials());
    }

    @Test
    public void login_UpdatesLastLoginAndWritesLoginAuditLog() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));

        authService.login(new LoginRequestDTO("agent@kemper.com", "secret123"));

        verify(userRepository).updateLastLogin(eq(1L), any(LocalDateTime.class));

        ArgumentCaptor<AuditLog> logCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(logCaptor.capture());
        AuditLog log = logCaptor.getValue();
        assertEquals("LOGIN", log.getAction());
        assertEquals("User", log.getEntityType());
        assertEquals(Long.valueOf(1L), log.getEntityId());
        assertEquals("agent@kemper.com", log.getPerformedBy());
    }

    @Test
    public void login_WhenUserRowMissing_ReturnsTokenWithoutUserAndSkipsAudit() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        Map<String, Object> result = authService.login(new LoginRequestDTO("ghost@kemper.com", "secret123"));

        assertEquals("jwt-token-value", result.get("token"));
        assertFalse(result.containsKey("user"));
        verify(auditLogRepository, never()).save(any(AuditLog.class));
        verify(userRepository).updateLastLogin(eq(null), any(LocalDateTime.class));
    }

    @Test(expected = BadCredentialsException.class)
    public void login_WhenAuthenticationFails_PropagatesException() {
        when(authenticationManager.authenticate(any(Authentication.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        authService.login(new LoginRequestDTO("agent@kemper.com", "wrong"));
    }

    @Test
    public void login_WhenAuthenticationFails_DoesNotIssueTokenOrAudit() {
        when(authenticationManager.authenticate(any(Authentication.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        try {
            authService.login(new LoginRequestDTO("agent@kemper.com", "wrong"));
        } catch (BadCredentialsException expected) {
            // expected
        }

        verify(jwtTokenProvider, never()).generateToken(any(Authentication.class));
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_ClearsSecurityContextAndWritesLogoutAuditLog() {
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));

        authService.logout("agent@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        ArgumentCaptor<AuditLog> logCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(logCaptor.capture());
        assertEquals("LOGOUT", logCaptor.getValue().getAction());
    }

    @Test
    public void logout_WhenUserUnknown_SkipsAuditLog() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        authService.logout("ghost@kemper.com");

        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsProfile() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("agent@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
        assertTrue(result.isActive());
    }

    @Test
    public void getCurrentUser_WhenNoAuthentication_ReturnsNull() {
        SecurityContextHolder.clearContext();
        assertNull(authService.getCurrentUser());
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsNull() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(false);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        assertNull(authService.getCurrentUser());
    }

    @Test
    public void getCurrentUser_WhenUserRowMissing_ReturnsNull() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("ghost@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        assertNull(authService.getCurrentUser());
    }
}
