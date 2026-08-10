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
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthService.
 *
 * LEGACY: JUnit 4 — see PolicyServiceTest for JUnit 5 migration notes.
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
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("j.martinez@kemper.com");
        testUser.setFirstName("Jose");
        testUser.setLastName("Martinez");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());

        loginRequest = new LoginRequestDTO("j.martinez@kemper.com", "Str0ngPass");

        authentication = new UsernamePasswordAuthenticationToken(
            testUser.getEmail(), testUser.getPasswordHash(), Collections.emptyList());
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenPayload() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByEmailIgnoreCase(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        Map<String, Object> result = authService.login(loginRequest);

        assertEquals("jwt-token", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        assertNotNull(result.get("user"));
        assertEquals(testUser.getEmail(), ((UserDTO) result.get("user")).getEmail());
    }

    @Test
    public void login_WithValidCredentials_PopulatesSecurityContext() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByEmailIgnoreCase(testUser.getEmail())).thenReturn(Optional.of(testUser));

        authService.login(loginRequest);

        assertEquals(authentication, SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void login_WithValidCredentials_UpdatesLastLoginAndWritesAuditLog() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByEmailIgnoreCase(testUser.getEmail())).thenReturn(Optional.of(testUser));

        authService.login(loginRequest);

        verify(userRepository, times(1)).updateLastLogin(eq(1L), any(LocalDateTime.class));

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());
        assertEquals("LOGIN", captor.getValue().getAction());
        assertEquals("User", captor.getValue().getEntityType());
        assertEquals(testUser.getEmail(), captor.getValue().getPerformedBy());
    }

    @Test
    public void login_WhenUserRowMissing_SkipsAuditAndOmitsUserFromResponse() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByEmailIgnoreCase(testUser.getEmail())).thenReturn(Optional.empty());

        Map<String, Object> result = authService.login(loginRequest);

        assertEquals("jwt-token", result.get("token"));
        assertFalse(result.containsKey("user"));
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    @Test(expected = BadCredentialsException.class)
    public void login_WithBadCredentials_PropagatesException() {
        when(authenticationManager.authenticate(any(Authentication.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        authService.login(loginRequest);
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_WhenUserExists_ClearsContextAndWritesAuditLog() {
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userRepository.findByEmailIgnoreCase(testUser.getEmail())).thenReturn(Optional.of(testUser));

        authService.logout(testUser.getEmail());

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());
        assertEquals("LOGOUT", captor.getValue().getAction());
    }

    @Test
    public void logout_WhenUserNotFound_StillClearsContextWithoutAudit() {
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        authService.logout("ghost@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUserDTO() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn(testUser.getEmail());

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findByEmailIgnoreCase(testUser.getEmail())).thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getEmail());
        assertEquals(User.Role.AGENT, result.getRole());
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
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertNull(authService.getCurrentUser());
    }

    @Test
    public void getCurrentUser_WhenUserRowMissing_ReturnsNull() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("ghost@kemper.com");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        assertNull(authService.getCurrentUser());
    }
}
