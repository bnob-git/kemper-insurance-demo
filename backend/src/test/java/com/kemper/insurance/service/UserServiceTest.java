package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("agent@kemper.com");
        testUser.setFirstName("Test");
        testUser.setLastName("Agent");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setPasswordHash("$2a$10$hashedpw");
    }

    // --------------------------------------------------------
    // getAllUsers
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsListOfUserDTOs() {
        User user2 = new User();
        user2.setId(2L);
        user2.setEmail("admin@kemper.com");
        user2.setFirstName("Admin");
        user2.setLastName("User");
        user2.setRole(User.Role.ADMIN);
        user2.setActive(true);

        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(2, result.size());
    }

    // --------------------------------------------------------
    // getUserById
    // --------------------------------------------------------

    @Test
    public void getUserById_Found_ReturnsUserDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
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
    public void getUserByEmail_Found_ReturnsUserDTO() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("agent@kemper.com");

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_NotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase("unknown@kemper.com"))
            .thenReturn(Optional.empty());

        userService.getUserByEmail("unknown@kemper.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_ValidInput_CreatesAndReturnsUser() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword("StrongPass1");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("new@kemper.com", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateEmail_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("agent@kemper.com");
        dto.setPassword("StrongPass1");

        when(userRepository.existsByEmailIgnoreCase("agent@kemper.com")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_NullPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword(null);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WeakPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword("weak");

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateAgentCode_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@kemper.com");
        dto.setPassword("StrongPass1");
        dto.setAgentCode("AG-0001");

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-0001")).thenReturn(true);

        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_ValidInput_UpdatesAndReturnsUser() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Updated");
        dto.setLastName("Name");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.updateUser(99L, new UserDTO());
    }

    @Test
    public void updateUser_WithPasswordChange_EncodesPassword() {
        UserDTO dto = new UserDTO();
        dto.setPassword("NewStrongPass1");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("NewStrongPass1")).thenReturn("$2a$10$newencoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(1L, dto);

        verify(passwordEncoder).encode("NewStrongPass1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WeakPassword_ThrowsException() {
        UserDTO dto = new UserDTO();
        dto.setPassword("weak");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUser(1L, dto);
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_Found_SetsInactive() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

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
