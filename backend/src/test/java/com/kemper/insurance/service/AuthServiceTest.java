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
 * LEGACY: JUnit 4 + MockitoJUnitRunner.Silent (shared @Before stubs). See
 * PolicyServiceTest for full migration notes.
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
        // Other test classes seed a *mocked* SecurityContext via
        // SecurityContextHolder.setContext(mock); clear it so getContext()
        // returns a fresh real context that honours setAuthentication().
        SecurityContextHolder.clearContext();

        testUser = new User();
        testUser.setId(3L);
        testUser.setEmail("sarah.johnson@email.com");
        testUser.setFirstName("Sarah");
        testUser.setLastName("Johnson");
        testUser.setRole(User.Role.CUSTOMER);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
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
        LoginRequestDTO request = new LoginRequestDTO("sarah.johnson@email.com", "password1");

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token-value");
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(testUser));

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("jwt-token-value", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        assertNotNull(result.get("user"));
        assertTrue(result.get("user") instanceof UserDTO);
        assertEquals("sarah.johnson@email.com", ((UserDTO) result.get("user")).getEmail());

        // Last-login timestamp updated and a LOGIN audit entry written
        verify(userRepository, times(1)).updateLastLogin(eq(3L), any(LocalDateTime.class));

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(auditCaptor.capture());
        assertEquals("LOGIN", auditCaptor.getValue().getAction());
        assertEquals("sarah.johnson@email.com", auditCaptor.getValue().getPerformedBy());
    }

    @Test
    public void login_WhenUserLookupReturnsEmpty_OmitsUserAndAuditLog() {
        LoginRequestDTO request = new LoginRequestDTO("ghost@email.com", "password1");

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token-value");
        when(userRepository.findByEmailIgnoreCase("ghost@email.com"))
            .thenReturn(Optional.empty());

        Map<String, Object> result = authService.login(request);

        assertEquals("jwt-token-value", result.get("token"));
        assertNull(result.get("user"));
        // No user found → no audit entry
        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_WhenUserExists_ClearsContextAndWritesAudit() {
        // Seed a populated SecurityContext to prove it gets cleared
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("sarah.johnson@email.com", null));
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(testUser));

        authService.logout("sarah.johnson@email.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(auditCaptor.capture());
        assertEquals("LOGOUT", auditCaptor.getValue().getAction());
    }

    @Test
    public void logout_WhenUserMissing_ClearsContextButNoAudit() {
        when(userRepository.findByEmailIgnoreCase("ghost@email.com"))
            .thenReturn(Optional.empty());

        authService.logout("ghost@email.com");

        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUserDTO() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("sarah.johnson@email.com");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("sarah.johnson@email.com", result.getEmail());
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
}
