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
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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
        testUser.setEmail("admin@kemper.com");
        testUser.setPasswordHash("hash");
        testUser.setFirstName("Admin");
        testUser.setLastName("User");
        testUser.setRole(User.Role.ADMIN);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    public void login_success() {
        LoginRequestDTO request = new LoginRequestDTO("admin@kemper.com", "password");

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "admin@kemper.com", "hash", Collections.emptyList());
        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, Collections.emptyList());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtTokenProvider.generateToken(any())).thenReturn("test-jwt-token");
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com")).thenReturn(Optional.of(testUser));
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(86400, result.get("expiresIn"));
        assertNotNull(result.get("user"));
        verify(userRepository).updateLastLogin(eq(1L), any(LocalDateTime.class));
    }

    @Test
    public void login_success_userNotFoundForAudit() {
        LoginRequestDTO request = new LoginRequestDTO("admin@kemper.com", "password");

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "admin@kemper.com", "hash", Collections.emptyList());
        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, Collections.emptyList());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtTokenProvider.generateToken(any())).thenReturn("test-jwt-token");
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com")).thenReturn(Optional.empty());

        Map<String, Object> result = authService.login(request);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.get("token"));
        assertNull(result.get("user"));
    }

    @Test
    public void logout_withExistingUser() {
        when(userRepository.findByEmailIgnoreCase("admin@kemper.com")).thenReturn(Optional.of(testUser));
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        authService.logout("admin@kemper.com");

        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    public void logout_withNonExistingUser() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com")).thenReturn(Optional.empty());

        authService.logout("unknown@kemper.com");

        verify(auditLogRepository, never()).save(any(AuditLog.class));
    }

    @Test
    public void getCurrentUser_authenticated() {
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "admin@kemper.com", "hash", Collections.emptyList());
        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, Collections.emptyList());
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        when(userRepository.findByEmailIgnoreCase("admin@kemper.com")).thenReturn(Optional.of(testUser));

        UserDTO result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("admin@kemper.com", result.getEmail());
    }

    @Test
    public void getCurrentUser_notAuthenticated() {
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(secCtx);

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }

    @Test
    public void getCurrentUser_userNotFound() {
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "missing@kemper.com", "hash", Collections.emptyList());
        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, Collections.emptyList());
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        when(userRepository.findByEmailIgnoreCase("missing@kemper.com")).thenReturn(Optional.empty());

        UserDTO result = authService.getCurrentUser();

        assertNull(result);
    }
}
