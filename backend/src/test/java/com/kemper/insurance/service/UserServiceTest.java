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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserService}.
 *
 * LEGACY: JUnit 4 + MockitoJUnitRunner.Silent. See PolicyServiceTest for
 * migration notes.
 */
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
        testUser = new User();
        testUser.setId(3L);
        testUser.setEmail("sarah.johnson@email.com");
        testUser.setFirstName("Sarah");
        testUser.setLastName("Johnson");
        testUser.setRole(User.Role.CUSTOMER);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // getAllUsers / getUserById / getUserByEmail
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsMappedDTOList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("sarah.johnson@email.com", result.get(0).getEmail());
    }

    @Test
    public void getAllUsers_WhenEmpty_ReturnsEmptyList() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(userService.getAllUsers().isEmpty());
    }

    @Test
    public void getUserById_WhenExists_ReturnsDTO() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(3L);

        assertNotNull(result);
        assertEquals("Sarah", result.getFirstName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenMissing_Throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.getUserById(99L);
    }

    @Test
    public void getUserByEmail_WhenExists_ReturnsDTO() {
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("sarah.johnson@email.com");

        assertEquals("sarah.johnson@email.com", result.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenMissing_Throws() {
        when(userRepository.findByEmailIgnoreCase("ghost@email.com"))
            .thenReturn(Optional.empty());
        userService.getUserByEmail("ghost@email.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidInput_EncodesPasswordSavesAndAudits() {
        UserDTO dto = new UserDTO();
        dto.setEmail("New.User@Email.com");
        dto.setPassword("Str0ngPass");
        dto.setFirstName("New");
        dto.setLastName("User");
        dto.setRole(User.Role.AGENT);

        when(userRepository.existsByEmailIgnoreCase("New.User@Email.com")).thenReturn(false);
        when(passwordEncoder.encode("Str0ngPass")).thenReturn("hashed-pw");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        // Email normalised to lowercase + trimmed, password hashed, active defaulted true
        assertEquals("new.user@email.com", saved.getEmail());
        assertEquals("hashed-pw", saved.getPasswordHash());
        assertTrue(saved.isActive());

        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateEmail_Throws() {
        UserDTO dto = new UserDTO();
        dto.setEmail("dupe@email.com");
        dto.setPassword("Str0ngPass");
        when(userRepository.existsByEmailIgnoreCase("dupe@email.com")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithBlankPassword_Throws() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("   ");
        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithWeakPassword_Throws() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new@email.com");
        dto.setPassword("weak"); // too short, no uppercase, no digit
        when(userRepository.existsByEmailIgnoreCase("new@email.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test
    public void createUser_WithDuplicateAgentCode_Throws() {
        UserDTO dto = new UserDTO();
        dto.setEmail("agent@email.com");
        dto.setPassword("Str0ngPass");
        dto.setAgentCode("AG-1042");
        when(userRepository.existsByEmailIgnoreCase("agent@email.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);

        try {
            userService.createUser(dto);
            org.junit.Assert.fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Agent code already in use"));
        }
        verify(userRepository, never()).save(any(User.class));
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_UpdatesProvidedFieldsAndAudits() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Sara");
        dto.setRole(User.Role.AGENT);

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO result = userService.updateUser(3L, dto);

        assertEquals("Sara", result.getFirstName());
        assertEquals(User.Role.AGENT, result.getRole());
        // Last name untouched (null in dto)
        assertEquals("Johnson", result.getLastName());
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    public void updateUser_WithNewPassword_EncodesIt() {
        UserDTO dto = new UserDTO();
        dto.setPassword("N3wStrongPass");

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("N3wStrongPass")).thenReturn("new-hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.updateUser(3L, dto);

        verify(passwordEncoder, times(1)).encode("N3wStrongPass");
        assertEquals("new-hash", testUser.getPasswordHash());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WithWeakPassword_Throws() {
        UserDTO dto = new UserDTO();
        dto.setPassword("weak");
        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));

        userService.updateUser(3L, dto);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenMissing_Throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.updateUser(99L, new UserDTO());
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_SetsInactiveSavesAndAudits() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.deactivateUser(3L);

        assertFalse(testUser.isActive());
        verify(userRepository, times(1)).save(testUser);
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenMissing_Throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.deactivateUser(99L);
    }
}
