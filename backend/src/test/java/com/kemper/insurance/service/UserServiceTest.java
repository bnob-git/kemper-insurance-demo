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
import static org.mockito.Mockito.times;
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
        testUser.setEmail("jane.doe@email.com");
        testUser.setPasswordHash("$2a$10$hashed");
        testUser.setFirstName("Jane");
        testUser.setLastName("Doe");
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
        assertEquals("jane.doe@email.com", result.get(0).getEmail());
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
        assertEquals("jane.doe@email.com", result.getEmail());
        assertEquals("Jane", result.getFirstName());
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
        when(userRepository.findByEmailIgnoreCase("jane.doe@email.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("jane.doe@email.com");

        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findByEmailIgnoreCase("nope@email.com"))
            .thenReturn(Optional.empty());

        userService.getUserByEmail("nope@email.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_ValidInput_CreatesAndReturnsDTO() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.user@email.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new.user@email.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L);
            u.setCreatedAt(LocalDateTime.now());
            u.setUpdatedAt(LocalDateTime.now());
            return u;
        });

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("new.user@email.com", result.getEmail());
        verify(userRepository).save(any(User.class));
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateEmail_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("jane.doe@email.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("Jane");
        dto.setLastName("Doe");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("jane.doe@email.com")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_NullPassword_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword(null);
        dto.setFirstName("Test");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WeakPassword_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("short");
        dto.setFirstName("Test");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateAgentCode_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.agent@email.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("Test");
        dto.setLastName("Agent");
        dto.setRole(User.Role.AGENT);
        dto.setAgentCode("AG-1042");

        when(userRepository.existsByEmailIgnoreCase("new.agent@email.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_ValidInput_UpdatesAndReturnsDTO() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Updated");
        dto.setLastName("Name");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        assertEquals("Updated", testUser.getFirstName());
        assertEquals("Name", testUser.getLastName());
        verify(userRepository).save(any(User.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_UserNotFound_ThrowsResourceNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        userService.updateUser(999L, new UserDTO());
    }

    @Test
    public void updateUser_WithPasswordChange_EncodesNewPassword() {
        UserDTO dto = new UserDTO();
        dto.setPassword("NewStrong1");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewStrong1")).thenReturn("$2a$10$newEncoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(1L, dto);

        verify(passwordEncoder).encode("NewStrong1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WithWeakPassword_ThrowsIllegalArgument() {
        UserDTO dto = new UserDTO();
        dto.setPassword("weak");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUser(1L, dto);
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_WhenExists_SetsInactive() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.deactivateUser(1L);

        assertFalse(testUser.isActive());
        verify(userRepository).save(testUser);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        userService.deactivateUser(999L);
    }
}
