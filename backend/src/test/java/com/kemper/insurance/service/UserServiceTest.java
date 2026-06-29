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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        testUser.setEmail("john.doe@email.com");
        testUser.setPasswordHash("hashedpassword");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setAgentCode("AG-1001");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // getAllUsers
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsMappedDTOList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));

        List<UserDTO> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("john.doe@email.com", result.get(0).getEmail());
        assertEquals("John", result.get(0).getFirstName());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    public void getAllUsers_WhenEmpty_ReturnsEmptyList() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        List<UserDTO> result = userService.getAllUsers();

        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------------
    // getUserById
    // --------------------------------------------------------

    @Test
    public void getUserById_WhenExists_ReturnsUserDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("john.doe@email.com", result.getEmail());
        assertEquals(User.Role.AGENT, result.getRole());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenNotExists_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.getUserById(99L);
    }

    // --------------------------------------------------------
    // getUserByEmail
    // --------------------------------------------------------

    @Test
    public void getUserByEmail_WhenExists_ReturnsUserDTO() {
        when(userRepository.findByEmailIgnoreCase("john.doe@email.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("john.doe@email.com");

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenNotExists_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("unknown@email.com"))
            .thenReturn(Optional.empty());
        userService.getUserByEmail("unknown@email.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidData_SavesAndReturnsUser() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.user@email.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new.user@email.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1")).thenReturn("encodedpass");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("new.user@email.com", result.getEmail());
        assertTrue(result.isActive());
        verify(passwordEncoder).encode("StrongPass1");
        verify(userRepository).save(any(User.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateEmail_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("existing@email.com");
        dto.setPassword("StrongPass1");

        when(userRepository.existsByEmailIgnoreCase("existing@email.com")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithNullPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword(null);

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithBlankPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("   ");

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithWeakPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("weak");

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateAgentCode_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setAgentCode("AG-1001");
        dto.setRole(User.Role.AGENT);

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1001")).thenReturn(true);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_WithValidData_UpdatesAndReturnsUser() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Updated");
        dto.setLastName("Name");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        UserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenNotExists_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.updateUser(99L, new UserDTO());
    }

    @Test
    public void updateUser_WithPasswordChange_EncodesNewPassword() {
        UserDTO dto = new UserDTO();
        dto.setPassword("NewStrongPass1");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewStrongPass1")).thenReturn("newencodedpass");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        userService.updateUser(1L, dto);

        verify(passwordEncoder).encode("NewStrongPass1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WithWeakPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setPassword("weak");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUser(1L, dto);
    }

    @Test
    public void updateUser_WithNullFields_DoesNotOverwrite() {
        UserDTO dto = new UserDTO();
        // all fields null — nothing should change

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        userService.updateUser(1L, dto);

        assertEquals("John", testUser.getFirstName());
        assertEquals("Doe", testUser.getLastName());
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_SetsActiveToFalse() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        userService.deactivateUser(1L);

        assertFalse(testUser.isActive());
        verify(userRepository).save(testUser);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenNotExists_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.deactivateUser(99L);
    }
}
