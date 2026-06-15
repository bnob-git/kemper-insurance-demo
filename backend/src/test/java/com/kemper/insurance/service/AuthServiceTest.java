package com.kemper.insurance.service;

import com.kemper.insurance.model.dto.LoginRequestDTO;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.security.JwtTokenProvider;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        testUser.setEmail("agent@kemper.com");
        testUser.setPasswordHash("$2a$10$hashed");
        testUser.setFirstName("Jane");
        testUser.setLastName("Doe");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // login
    // --------------------------------------------------------

    @Test
    public void login_Success_ReturnsTokenAndUserData() {
        LoginRequestDTO request = new LoginRequestDTO("agent@kemper.com", "Password1");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token-123");
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("jwt-token-123", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        assertNotNull(result.get("user"));
        verify(auditLogRepository).save(any(AuditLog.class));
        verify(userRepository).updateLastLogin(eq(1L), any(LocalDateTime.class));
    }

    @Test(expected = BadCredentialsException.class)
    public void login_BadCredentials_ThrowsException() {
        LoginRequestDTO request = new LoginRequestDTO("agent@kemper.com", "wrong");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        authService.login(request);
    }

    @Test
    public void login_UserNotFoundInRepo_ReturnsTokenWithoutUser() {
        LoginRequestDTO request = new LoginRequestDTO("unknown@kemper.com", "Password1");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token-456");
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("jwt-token-456", result.get("token"));
        assertNull(result.get("user"));
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_WithExistingUser_ClearsContextAndWritesAuditLog() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        authService.logout("agent@kemper.com");

        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    public void logout_WithUnknownUser_ClearsContextWithoutAuditLog() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com"))
            .thenReturn(Optional.empty());

        authService.logout("ghost@kemper.com");

        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    // --------------------------------------------------------
    // getCurrentUser
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_Authenticated_ReturnsUserDTO() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("agent@kemper.com");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(userDetails);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
        assertEquals("Jane", result.getFirstName());
    }

    @Test
    public void getCurrentUser_NotAuthenticated_ReturnsNull() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(false);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }

    @Test
    public void getCurrentUser_NullAuthentication_ReturnsNull() {
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(ctx);

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }

    @Test
    public void getCurrentUser_UserNotFoundInRepo_ReturnsNull() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("gone@kemper.com");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(userDetails);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        when(userRepository.findByEmailIgnoreCase("gone@kemper.com"))
            .thenReturn(Optional.empty());

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }
}
