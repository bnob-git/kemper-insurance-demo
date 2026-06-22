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
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthService.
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
        testUser.setId(1L);
        testUser.setEmail("agent@kemper.com");
        testUser.setPasswordHash("$2a$10$hashedpassword");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // login - success
    // --------------------------------------------------------

    @Test
    public void login_WithValidCredentials_ReturnsTokenAndUser() {
        LoginRequestDTO request = new LoginRequestDTO("agent@kemper.com", "Password1");

        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(mockAuth);
        when(jwtTokenProvider.generateToken(mockAuth)).thenReturn("jwt-token-123");
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("jwt-token-123", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        assertNotNull(result.get("user"));
        verify(userRepository).updateLastLogin(eq(1L), any(LocalDateTime.class));
    }

    // --------------------------------------------------------
    // login - bad credentials
    // --------------------------------------------------------

    @Test(expected = BadCredentialsException.class)
    public void login_WithInvalidCredentials_ThrowsBadCredentials() {
        LoginRequestDTO request = new LoginRequestDTO("agent@kemper.com", "wrongpassword");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        authService.login(request);
    }

    // --------------------------------------------------------
    // logout
    // --------------------------------------------------------

    @Test
    public void logout_ClearsSecurityContextAndWritesAuditLog() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        authService.logout("agent@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    public void logout_WithNonExistentUser_DoesNotThrow() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        authService.logout("unknown@kemper.com");
        // Should not throw
    }

    // --------------------------------------------------------
    // getCurrentUser - authenticated
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenAuthenticated_ReturnsUserDTO() {
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
            .username("agent@kemper.com")
            .password("password")
            .authorities(Collections.emptyList())
            .build();

        Authentication auth = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
        assertEquals("John", result.getFirstName());
    }

    // --------------------------------------------------------
    // getCurrentUser - not authenticated
    // --------------------------------------------------------

    @Test
    public void getCurrentUser_WhenNotAuthenticated_ReturnsNull() {
        SecurityContextHolder.clearContext();

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }

    @Test
    public void getCurrentUser_WhenAuthNull_ReturnsNull() {
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(secCtx);

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }
}
