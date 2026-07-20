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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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
 * LEGACY: JUnit 4 + Mockito — see PolicyServiceTest for migration notes.
 */
@RunWith(MockitoJUnitRunner.class)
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
        testUser.setId(3L);
        testUser.setEmail("j.martinez@kemper.com");
        testUser.setFirstName("Jose");
        testUser.setLastName("Martinez");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // login
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenAndUser() {
        LoginRequestDTO request = new LoginRequestDTO("j.martinez@kemper.com", "secret");
        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token-value");
        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com"))
            .thenReturn(Optional.of(testUser));

        Map<String, Object> response = authService.login(request);

        assertEquals("jwt-token-value", response.get("token"));
        assertEquals("Bearer", response.get("tokenType"));
        assertEquals(86400, response.get("expiresIn"));
        assertNotNull(response.get("user"));
        assertTrue(response.get("user") instanceof UserDTO);

        verify(userRepository, times(1)).updateLastLogin(eq(3L), any(LocalDateTime.class));

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());
        assertEquals("LOGIN", captor.getValue().getAction());
        assertEquals("j.martinez@kemper.com", captor.getValue().getPerformedBy());
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_WhenUserExists_WritesAuditLog() {
        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com"))
            .thenReturn(Optional.of(testUser));

        authService.logout("j.martinez@kemper.com");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());
        assertEquals("LOGOUT", captor.getValue().getAction());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void logout_WhenUserMissing_DoesNotWriteAuditLog() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com"))
            .thenReturn(Optional.empty());

        authService.logout("ghost@kemper.com");

        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsProfile() {
        UserDetails principal = org.springframework.security.core.userdetails.User
            .withUsername("j.martinez@kemper.com").password("x").authorities("ROLE_AGENT").build();
        Authentication auth = new UsernamePasswordAuthenticationToken(
            principal, null, principal.getAuthorities());
        org.springframework.security.core.context.SecurityContext context =
            SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("j.martinez@kemper.com", result.getEmail());
    }

    @Test
    public void getCurrentUser_WhenNoAuthentication_ReturnsNull() {
        SecurityContextHolder.clearContext();
        assertNull(authService.getCurrentUser());
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsNull() {
        // Two-arg constructor produces an unauthenticated token.
        Authentication auth = new UsernamePasswordAuthenticationToken("user", "pw");
        auth.setAuthenticated(false);
        org.springframework.security.core.context.SecurityContext context =
            SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        assertNull(authService.getCurrentUser());
    }
}
