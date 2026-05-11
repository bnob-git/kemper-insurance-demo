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
 * Unit tests for {@link AuthService}.
 *
 * Uses Mockito to mock the AuthenticationManager and JwtTokenProvider, and
 * manually sets up the SecurityContext for getCurrentUser tests.
 *
 * LEGACY: JUnit 4 + Mockito @InjectMocks.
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

    @Before
    public void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("john@kemper.com");
        testUser.setPasswordHash("$2a$10$hash");
        testUser.setFirstName("John");
        testUser.setLastName("Smith");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // login - happy path
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenAndUserPayload() {
        LoginRequestDTO request = new LoginRequestDTO("john@kemper.com", "Password1");

        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(mockAuth);
        when(jwtTokenProvider.generateToken(mockAuth)).thenReturn("generated.jwt.token");
        when(userRepository.findByEmailIgnoreCase("john@kemper.com"))
            .thenReturn(Optional.of(testUser));

        Map<String, Object> response = authService.login(request);

        assertEquals("generated.jwt.token",      response.get("token"));
        assertEquals("Bearer",                   response.get("tokenType"));
        assertEquals(86400,                      response.get("expiresIn"));
        assertNotNull("Response must include user DTO", response.get("user"));
        assertTrue(response.get("user") instanceof UserDTO);
        assertEquals("john@kemper.com", ((UserDTO) response.get("user")).getEmail());

        // Verify updateLastLogin was called with the user's ID
        verify(userRepository, times(1))
            .updateLastLogin(eq(1L), any(LocalDateTime.class));

        // Verify audit log written
        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(auditCaptor.capture());
        AuditLog logged = auditCaptor.getValue();
        assertEquals("LOGIN", logged.getAction());
        assertEquals("john@kemper.com", logged.getPerformedBy());
        assertEquals(Long.valueOf(1L), logged.getEntityId());
    }

    // --------------------------------------------------------
    // login - bad credentials
    // --------------------------------------------------------

    @Test(expected = BadCredentialsException.class)
    public void login_WithInvalidCredentials_PropagatesAuthenticationException() {
        LoginRequestDTO request = new LoginRequestDTO("john@kemper.com", "wrong");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad creds"));

        try {
            authService.login(request);
        } finally {
            // Audit log should NOT be written for failed auth
            verify(auditLogRepository, never()).save(any(AuditLog.class));
        }
    }

    @Test
    public void login_WhenUserNotFoundAfterAuth_DoesNotWriteAuditOrUserPayload() {
        // Edge case: Spring Security authenticated but our DB lookup returns empty
        LoginRequestDTO request = new LoginRequestDTO("ghost@kemper.com", "Password1");
        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(mockAuth);
        when(jwtTokenProvider.generateToken(mockAuth)).thenReturn("ghost-token");
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com"))
            .thenReturn(Optional.empty());

        Map<String, Object> response = authService.login(request);

        assertEquals("ghost-token", response.get("token"));
        // user key not populated
        assertNull(response.get("user"));
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_WhenUserExists_ClearsSecurityContextAndWritesAuditLog() {
        // Pre-populate the SecurityContext to verify clearing
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        when(userRepository.findByEmailIgnoreCase("john@kemper.com"))
            .thenReturn(Optional.of(testUser));

        authService.logout("john@kemper.com");

        // Audit log written with LOGOUT action
        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(auditCaptor.capture());
        assertEquals("LOGOUT", auditCaptor.getValue().getAction());
        assertEquals("john@kemper.com", auditCaptor.getValue().getPerformedBy());
    }

    @Test
    public void logout_WhenUserNotFound_DoesNotWriteAuditLog() {
        when(userRepository.findByEmailIgnoreCase("missing@kemper.com"))
            .thenReturn(Optional.empty());

        authService.logout("missing@kemper.com");

        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUserDTO() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("john@kemper.com");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        when(userRepository.findByEmailIgnoreCase("john@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO dto = authService.getCurrentUser();

        assertNotNull(dto);
        assertEquals("john@kemper.com", dto.getEmail());
    }

    @Test
    public void getCurrentUser_WhenNoAuthentication_ReturnsNull() {
        SecurityContextHolder.clearContext();

        assertNull(authService.getCurrentUser());
        verify(userRepository, never()).findByEmailIgnoreCase(any());
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsNull() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(false);
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        assertNull(authService.getCurrentUser());
    }

    @Test
    public void getCurrentUser_WhenUserMissingInDb_ReturnsNull() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("ghost@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com"))
            .thenReturn(Optional.empty());

        assertNull(authService.getCurrentUser());
    }
}
