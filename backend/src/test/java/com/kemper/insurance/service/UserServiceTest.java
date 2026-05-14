package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @Before
    public void setUp() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("admin@kemper.com");
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("agent@kemper.com");
        testUser.setPasswordHash("hashedPassword");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setAgentCode("AG-1042");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    public void getAllUsers_returnsMappedDTOList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));

        List<UserDTO> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("agent@kemper.com", result.get(0).getEmail());
    }

    @Test
    public void getAllUsers_emptyList() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        List<UserDTO> result = userService.getAllUsers();
        assertTrue(result.isEmpty());
    }

    @Test
    public void getUserById_found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.getUserById(99L);
    }

    @Test
    public void getUserByEmail_found() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("agent@kemper.com");

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_notFound() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com")).thenReturn(Optional.empty());
        userService.getUserByEmail("unknown@kemper.com");
    }

    @Test
    public void createUser_success() {
        UserDTO dto = new UserDTO();
        dto.setEmail("newuser@kemper.com");
        dto.setPassword("ValidPass1");
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("newuser@kemper.com")).thenReturn(false);
        when(passwordEncoder.encode("ValidPass1")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L);
            return u;
        });
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("newuser@kemper.com", result.getEmail());
        verify(userRepository).save(any(User.class));
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_duplicateEmail() {
        UserDTO dto = new UserDTO();
        dto.setEmail("existing@kemper.com");
        dto.setPassword("ValidPass1");
        dto.setFirstName("Dup");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("existing@kemper.com")).thenReturn(true);
        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_nullPassword() {
        UserDTO dto = new UserDTO();
        dto.setEmail("user@kemper.com");
        dto.setPassword(null);
        dto.setFirstName("No");
        dto.setLastName("Pass");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("user@kemper.com")).thenReturn(false);
        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_weakPassword() {
        UserDTO dto = new UserDTO();
        dto.setEmail("user@kemper.com");
        dto.setPassword("weak");
        dto.setFirstName("Weak");
        dto.setLastName("Pass");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("user@kemper.com")).thenReturn(false);
        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_duplicateAgentCode() {
        UserDTO dto = new UserDTO();
        dto.setEmail("user@kemper.com");
        dto.setPassword("ValidPass1");
        dto.setFirstName("Agent");
        dto.setLastName("Dup");
        dto.setRole(User.Role.AGENT);
        dto.setAgentCode("AG-1042");

        when(userRepository.existsByEmailIgnoreCase("user@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);
        userService.createUser(dto);
    }

    @Test
    public void updateUser_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        UserDTO dto = new UserDTO();
        dto.setFirstName("Updated");
        dto.setLastName("Name");

        UserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void updateUser_withPasswordChange() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewValidPass1")).thenReturn("newHash");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        UserDTO dto = new UserDTO();
        dto.setPassword("NewValidPass1");

        UserDTO result = userService.updateUser(1L, dto);
        assertNotNull(result);
        verify(passwordEncoder).encode("NewValidPass1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_weakPasswordChange() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO dto = new UserDTO();
        dto.setPassword("weak");

        userService.updateUser(1L, dto);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.updateUser(99L, new UserDTO());
    }

    @Test
    public void deactivateUser_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        userService.deactivateUser(1L);

        assertFalse(testUser.isActive());
        verify(userRepository).save(testUser);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.deactivateUser(99L);
    }
}
