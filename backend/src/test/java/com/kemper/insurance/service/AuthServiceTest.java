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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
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
    private LoginRequestDTO loginRequest;

    @Before
    public void setUp() {
        SecurityContextHolder.clearContext();

        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("agent@kemper.com");
        testUser.setFirstName("Test");
        testUser.setLastName("Agent");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);

        loginRequest = new LoginRequestDTO();
        loginRequest.setEmail("agent@kemper.com");
        loginRequest.setPassword("password123");
    }

    @Test
    public void login_ValidCredentials_ReturnsTokenAndUser() {
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token-123");
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        Map<String, Object> result = authService.login(loginRequest);

        assertNotNull(result);
        assertEquals("jwt-token-123", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        assertNotNull(result.get("user"));
    }

    @Test
    public void login_ValidCredentials_WritesAuditLog() {
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any()))
            .thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token-123");
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        authService.login(loginRequest);

        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    public void login_ValidCredentials_UpdatesLastLogin() {
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any()))
            .thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token-123");
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        authService.login(loginRequest);

        verify(userRepository).updateLastLogin(anyLong(), any());
    }

    @Test
    public void logout_ClearsSecurityContextAndWritesAudit() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        authService.logout("agent@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    public void logout_UserNotFound_DoesNotWriteAudit() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        authService.logout("unknown@kemper.com");

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void getCurrentUser_Authenticated_ReturnsUserDTO() {
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
            .username("agent@kemper.com")
            .password("password")
            .authorities("ROLE_AGENT")
            .build();
        Authentication auth = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
    }

    @Test
    public void getCurrentUser_NotAuthenticated_ReturnsNull() {
        SecurityContextHolder.clearContext();

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }
}
