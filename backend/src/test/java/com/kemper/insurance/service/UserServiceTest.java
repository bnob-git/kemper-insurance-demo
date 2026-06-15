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

@RunWith(MockitoJUnitRunner.Silent.class)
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
        testUser.setEmail("sarah@email.com");
        testUser.setPasswordHash("$2a$10$hashed");
        testUser.setFirstName("Sarah");
        testUser.setLastName("Johnson");
        testUser.setRole(User.Role.CUSTOMER);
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
        assertEquals("sarah@email.com", result.get(0).getEmail());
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
    public void getUserById_WhenExists_ReturnsDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("sarah@email.com", result.getEmail());
        assertEquals("Sarah", result.getFirstName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        userService.getUserById(999L);
    }

    // --------------------------------------------------------
    // getUserByEmail
    // --------------------------------------------------------

    @Test
    public void getUserByEmail_WhenExists_ReturnsDTO() {
        when(userRepository.findByEmailIgnoreCase("sarah@email.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("sarah@email.com");

        assertNotNull(result);
        assertEquals("Sarah", result.getFirstName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findByEmailIgnoreCase("unknown@email.com"))
            .thenReturn(Optional.empty());

        userService.getUserByEmail("unknown@email.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_ValidInput_CreatesAndReturnsDTO() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1")).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(2L);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("new@email.com", result.getEmail());
        verify(userRepository).save(any(User.class));
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateEmail_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("sarah@email.com");
        dto.setPassword("StrongPass1");

        when(userRepository.existsByEmailIgnoreCase("sarah@email.com")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_NullPassword_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword(null);

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WeakPassword_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("weak");

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateAgentCode_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.AGENT);
        dto.setAgentCode("AG-1001");

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1001")).thenReturn(true);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_ValidUpdate_ReturnsUpdatedDTO() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("UpdatedFirst");
        dto.setLastName("UpdatedLast");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        verify(userRepository).save(any(User.class));
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_NonExistentId_ThrowsResourceNotFound() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Updated");

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        userService.updateUser(999L, dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WithWeakPassword_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setPassword("short");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUser(1L, dto);
    }

    @Test
    public void updateUser_WithValidPassword_EncodesAndSaves() {
        UserDTO dto = new UserDTO();
        dto.setPassword("NewStrong1");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewStrong1")).thenReturn("$2a$newencoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(1L, dto);

        verify(passwordEncoder).encode("NewStrong1");
        verify(userRepository).save(any(User.class));
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_ExistingUser_DeactivatesAndSaves() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.deactivateUser(1L);

        assertFalse(testUser.isActive());
        verify(userRepository).save(testUser);
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_NonExistentId_ThrowsResourceNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        userService.deactivateUser(999L);
    }
}
