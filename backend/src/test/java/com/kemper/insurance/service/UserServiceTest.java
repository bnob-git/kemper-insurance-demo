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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UserService.
 */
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
        testUser.setEmail("john.doe@kemper.com");
        testUser.setPasswordHash("$2a$10$hashedpassword");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setRole(User.Role.AGENT);
        testUser.setAgentCode("AG-1042");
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
        assertEquals("john.doe@kemper.com", result.get(0).getEmail());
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
        assertEquals("john.doe@kemper.com", result.getEmail());
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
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
        when(userRepository.findByEmailIgnoreCase("john.doe@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("john.doe@kemper.com");

        assertNotNull(result);
        assertEquals("john.doe@kemper.com", result.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenNotExists_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());
        userService.getUserByEmail("unknown@kemper.com");
    }

    // --------------------------------------------------------
    // createUser - success
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidData_CreatesAndReturnsUser() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.agent@kemper.com");
        dto.setPassword("SecurePass1");
        dto.setFirstName("New");
        dto.setLastName("Agent");
        dto.setRole(User.Role.AGENT);
        dto.setAgentCode("AG-2000");

        when(userRepository.existsByEmailIgnoreCase("new.agent@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-2000")).thenReturn(false);
        when(passwordEncoder.encode("SecurePass1")).thenReturn("$2a$10$encoded");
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
        assertEquals("new.agent@kemper.com", result.getEmail());
        verify(passwordEncoder).encode("SecurePass1");
        verify(userRepository).save(any(User.class));
    }

    // --------------------------------------------------------
    // createUser - duplicate email
    // --------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateEmail_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("john.doe@kemper.com");
        dto.setPassword("SecurePass1");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setRole(User.Role.AGENT);

        when(userRepository.existsByEmailIgnoreCase("john.doe@kemper.com")).thenReturn(true);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // createUser - null password
    // --------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithNullPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword(null);
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // createUser - weak password
    // --------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithWeakPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword("weak"); // Too short, no uppercase, no digit
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // createUser - duplicate agent code
    // --------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateAgentCode_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword("SecurePass1");
        dto.setFirstName("New");
        dto.setLastName("Agent");
        dto.setRole(User.Role.AGENT);
        dto.setAgentCode("AG-1042");

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // updateUser - success
    // --------------------------------------------------------

    @Test
    public void updateUser_WithValidData_UpdatesAndReturnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        UserDTO dto = new UserDTO();
        dto.setFirstName("Jonathan");
        dto.setLastName("Updated");

        UserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenNotExists_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        UserDTO dto = new UserDTO();
        dto.setFirstName("Update");

        userService.updateUser(99L, dto);
    }

    @Test
    public void updateUser_WithPasswordChange_EncodesNewPassword() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewSecure1")).thenReturn("$2a$10$newencoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        UserDTO dto = new UserDTO();
        dto.setPassword("NewSecure1");

        userService.updateUser(1L, dto);

        verify(passwordEncoder).encode("NewSecure1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WithWeakPassword_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO dto = new UserDTO();
        dto.setPassword("bad");

        userService.updateUser(1L, dto);
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_WhenExists_SetsInactiveAndSaves() {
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
