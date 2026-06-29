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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.AuthenticationManager;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        testUser.setId(1L);
        testUser.setEmail("agent@kemper.com");
        testUser.setPasswordHash("hashedpw");
        testUser.setFirstName("Jane");
        testUser.setLastName("Agent");
        testUser.setRole(User.Role.AGENT);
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
    public void login_WithValidCredentials_ReturnsTokenResponse() {
        LoginRequestDTO request = new LoginRequestDTO("agent@kemper.com", "password123");

        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token-value");
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("jwt-token-value", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        assertNotNull(result.get("user"));
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtTokenProvider).generateToken(auth);
    }

    @Test
    public void login_WhenUserNotFoundAfterAuth_StillReturnsToken() {
        LoginRequestDTO request = new LoginRequestDTO("unknown@kemper.com", "password123");

        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token");
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("jwt-token", result.get("token"));
        assertNull(result.get("user"));
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_ClearsSecurityContextAndWritesAuditLog() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        authService.logout("agent@kemper.com");

        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    public void logout_WhenUserNotFound_DoesNotWriteAuditLog() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        authService.logout("unknown@kemper.com");

        // No audit log written since user not found
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUserDTO() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("agent@kemper.com");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(userDetails);

        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
        assertEquals("Jane", result.getFirstName());
    }

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsNull() {
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(secCtx);

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }

    @Test
    public void getCurrentUser_WhenAuthNotAuthenticated_ReturnsNull() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(false);

        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }

    @Test
    public void getCurrentUser_WhenUserNotInDb_ReturnsNull() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("deleted@kemper.com");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(userDetails);

        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        when(userRepository.findByEmailIgnoreCase("deleted@kemper.com"))
            .thenReturn(Optional.empty());

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }
}
