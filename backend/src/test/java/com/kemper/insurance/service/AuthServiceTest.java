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
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthService.
 *
 * LEGACY: JUnit 4 + MockitoJUnitRunner.Silent; the service returns an untyped
 * Map<String, Object> login response, so assertions read keys out of the map.
 * Migration: JUnit 5 and a typed LoginResponseDTO record.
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
        testUser = new User();
        testUser.setId(7L);
        testUser.setEmail("j.martinez@kemper.com");
        testUser.setPasswordHash("$2a$10$hash");
        testUser.setFirstName("Jose");
        testUser.setLastName("Martinez");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);

        authentication = new UsernamePasswordAuthenticationToken("j.martinez@kemper.com", "Password1");
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn("jwt-token");
        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com")).thenReturn(Optional.of(testUser));
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private LoginRequestDTO loginRequest() {
        return new LoginRequestDTO("j.martinez@kemper.com", "Password1");
    }

    // --------------------------------------------------------
    // login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenEnvelope() {
        Map<String, Object> response = authService.login(loginRequest());

        assertEquals("jwt-token", response.get("token"));
        assertEquals("Bearer", response.get("tokenType"));
        assertEquals(Integer.valueOf(86400), response.get("expiresIn"));
        assertNotNull(response.get("user"));
        assertEquals("j.martinez@kemper.com", ((UserDTO) response.get("user")).getEmail());
        assertNull("password must never be echoed back", ((UserDTO) response.get("user")).getPassword());
    }

    @Test
    public void login_DelegatesToAuthenticationManagerWithSuppliedCredentials() {
        authService.login(loginRequest());

        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertEquals("j.martinez@kemper.com", captor.getValue().getPrincipal());
        assertEquals("Password1", captor.getValue().getCredentials());
    }

    @Test
    public void login_PopulatesSecurityContext() {
        authService.login(loginRequest());

        assertSame(authentication, SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void login_UpdatesLastLoginTimestamp() {
        authService.login(loginRequest());

        verify(userRepository).updateLastLogin(eq(7L), any(LocalDateTime.class));
    }

    @Test
    public void login_WritesLoginAuditEntry() {
        authService.login(loginRequest());

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        AuditLog log = captor.getValue();
        assertEquals("User", log.getEntityType());
        assertEquals(Long.valueOf(7L), log.getEntityId());
        assertEquals("LOGIN", log.getAction());
        assertEquals("j.martinez@kemper.com", log.getPerformedBy());
        assertEquals("Successful login", log.getDetails());
    }

    @Test
    public void login_WhenUserRowMissing_StillReturnsTokenWithoutUserPayload() {
        when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());

        Map<String, Object> response = authService.login(loginRequest());

        assertEquals("jwt-token", response.get("token"));
        assertFalse(response.containsKey("user"));
        verify(auditLogRepository, never()).save(any(AuditLog.class));
        verify(userRepository).updateLastLogin(eq(null), any(LocalDateTime.class));
    }

    @Test(expected = BadCredentialsException.class)
    public void login_WithBadCredentials_PropagatesExceptionAndIssuesNoToken() {
        when(authenticationManager.authenticate(any(Authentication.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        authService.login(loginRequest());
    }

    @Test
    public void login_WithBadCredentials_DoesNotTouchRepositoriesOrTokenProvider() {
        when(authenticationManager.authenticate(any(Authentication.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        try {
            authService.login(loginRequest());
        } catch (BadCredentialsException expected) {
            // expected
        }

        verify(jwtTokenProvider, never()).generateToken(any(Authentication.class));
        verify(userRepository, never()).updateLastLogin(any(), any(LocalDateTime.class));
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_ClearsSecurityContextAndAudits() {
        SecurityContextHolder.getContext().setAuthentication(authentication);

        authService.logout("j.martinez@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals("LOGOUT", captor.getValue().getAction());
        assertEquals("User logged out", captor.getValue().getDetails());
    }

    @Test
    public void logout_WithUnknownEmail_SkipsAuditButStillClearsContext() {
        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(userRepository.findByEmailIgnoreCase("nobody@kemper.com")).thenReturn(Optional.empty());

        authService.logout("nobody@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsProfile() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("j.martinez@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.getContext().setAuthentication(auth);

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals(Long.valueOf(7L), result.getId());
        assertEquals("Jose Martinez", result.getFullName());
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
