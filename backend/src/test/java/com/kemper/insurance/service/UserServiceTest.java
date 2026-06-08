package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.util.Constants;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
        testUser.setEmail("john.doe@kemper.com");
        testUser.setPasswordHash("encoded");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setAgentCode("AG-1042");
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
    public void getUserById_Exists_ReturnsDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.getUserById(99L);
    }

    // --------------------------------------------------------
    // getUserByEmail
    // --------------------------------------------------------

    @Test
    public void getUserByEmail_Exists_ReturnsDTO() {
        when(userRepository.findByEmailIgnoreCase("john.doe@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("john.doe@kemper.com");

        assertNotNull(result);
        assertEquals("Doe", result.getLastName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_NotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("nobody@kemper.com"))
            .thenReturn(Optional.empty());

        userService.getUserByEmail("nobody@kemper.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_Valid_ReturnsCreatedDTO() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.user@kemper.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new.user@kemper.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1")).thenReturn("encoded-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L);
            u.setCreatedAt(LocalDateTime.now());
            u.setUpdatedAt(LocalDateTime.now());
            return u;
        });

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("new.user@kemper.com", result.getEmail());
        verify(passwordEncoder).encode("StrongPass1");
        verify(userRepository).save(any(User.class));
        verify(auditLogRepository).save(any());
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateEmail_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("john.doe@kemper.com");
        dto.setPassword("StrongPass1");

        when(userRepository.existsByEmailIgnoreCase("john.doe@kemper.com")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_NullPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("test@kemper.com");
        dto.setPassword(null);

        when(userRepository.existsByEmailIgnoreCase("test@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_BlankPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("test@kemper.com");
        dto.setPassword("   ");

        when(userRepository.existsByEmailIgnoreCase("test@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WeakPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("test@kemper.com");
        dto.setPassword("short");

        when(userRepository.existsByEmailIgnoreCase("test@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateAgentCode_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("A");
        dto.setLastName("B");
        dto.setRole(User.Role.AGENT);
        dto.setAgentCode("AG-1042");

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_ValidUpdate_ReturnsUpdatedDTO() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Jane");
        dto.setLastName("Smith");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
        assertEquals("Smith", result.getLastName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_NotFound_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Test");

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.updateUser(99L, dto);
    }

    @Test
    public void updateUser_PasswordChange_EncodesNewPassword() {
        UserDTO dto = new UserDTO();
        dto.setPassword("NewStrong1");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewStrong1")).thenReturn("new-encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.updateUser(1L, dto);

        verify(passwordEncoder).encode("NewStrong1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WeakNewPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setPassword("weak");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUser(1L, dto);
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_Exists_SetsInactive() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.deactivateUser(1L);

        assertFalse(testUser.isActive());
        verify(userRepository).save(testUser);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.deactivateUser(99L);
    }
}
