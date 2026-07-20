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
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserService}.
 *
 * LEGACY: JUnit 4 + Mockito.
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

    private User existingUser;

    @Before
    public void setUp() {
        existingUser = new User();
        existingUser.setId(3L);
        existingUser.setEmail("sarah.johnson@email.com");
        existingUser.setPasswordHash("$2a$10$hashed");
        existingUser.setFirstName("Sarah");
        existingUser.setLastName("Johnson");
        existingUser.setRole(User.Role.CUSTOMER);
        existingUser.setActive(true);
        existingUser.setCreatedAt(LocalDateTime.now());
    }

    // --------------------------------------------------------
    // READ
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsMappedDtos() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(existingUser));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("sarah.johnson@email.com", result.get(0).getEmail());
    }

    @Test
    public void getUserById_WhenExists_ReturnsDto() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(existingUser));

        UserDTO result = userService.getUserById(3L);

        assertEquals("Sarah", result.getFirstName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenMissing_Throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.getUserById(99L);
    }

    @Test
    public void getUserByEmail_WhenExists_ReturnsDto() {
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(existingUser));

        UserDTO result = userService.getUserByEmail("sarah.johnson@email.com");

        assertEquals(Long.valueOf(3L), result.getId());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenMissing_Throws() {
        when(userRepository.findByEmailIgnoreCase("ghost@email.com"))
            .thenReturn(Optional.empty());
        userService.getUserByEmail("ghost@email.com");
    }

    // --------------------------------------------------------
    // CREATE
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidInput_EncodesPasswordAndSaves() {
        UserDTO dto = validCreateDto();

        when(userRepository.existsByEmailIgnoreCase("new.agent@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1050")).thenReturn(false);
        when(passwordEncoder.encode("Str0ngPass")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("new.agent@kemper.com", saved.getEmail());
        assertEquals("ENCODED", saved.getPasswordHash());
        assertTrue(saved.isActive());
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    public void createUser_NormalisesEmailToLowerCaseTrimmed() {
        UserDTO dto = validCreateDto();
        dto.setEmail("  New.Agent@Kemper.com  ");

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.createUser(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("new.agent@kemper.com", captor.getValue().getEmail());
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateEmail_Throws() {
        UserDTO dto = validCreateDto();
        when(userRepository.existsByEmailIgnoreCase("new.agent@kemper.com")).thenReturn(true);
        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_MissingPassword_Throws() {
        UserDTO dto = validCreateDto();
        dto.setPassword("  ");
        when(userRepository.existsByEmailIgnoreCase("new.agent@kemper.com")).thenReturn(false);
        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WeakPassword_Throws() {
        UserDTO dto = validCreateDto();
        dto.setPassword("weak");   // too short, no uppercase/digit
        when(userRepository.existsByEmailIgnoreCase("new.agent@kemper.com")).thenReturn(false);
        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_DuplicateAgentCode_Throws() {
        UserDTO dto = validCreateDto();
        when(userRepository.existsByEmailIgnoreCase("new.agent@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1050")).thenReturn(true);
        userService.createUser(dto);
    }

    // --------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------

    @Test
    public void updateUser_UpdatesProvidedFieldsOnly() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = new UserDTO();
        dto.setFirstName("Sarah-Jane");
        dto.setRole(User.Role.AGENT);

        UserDTO result = userService.updateUser(3L, dto);

        assertEquals("Sarah-Jane", result.getFirstName());
        assertEquals(User.Role.AGENT, result.getRole());
        // Untouched field retains previous value
        assertEquals("Johnson", result.getLastName());
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    public void updateUser_WithNewValidPassword_ReEncodes() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("N3wStrongPass")).thenReturn("NEWHASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = new UserDTO();
        dto.setPassword("N3wStrongPass");

        userService.updateUser(3L, dto);

        assertEquals("NEWHASH", existingUser.getPasswordHash());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WithWeakPassword_Throws() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(existingUser));

        UserDTO dto = new UserDTO();
        dto.setPassword("weak");

        userService.updateUser(3L, dto);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenMissing_Throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.updateUser(99L, new UserDTO());
    }

    // --------------------------------------------------------
    // DEACTIVATE
    // --------------------------------------------------------

    @Test
    public void deactivateUser_SetsInactiveAndSaves() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.deactivateUser(3L);

        assertFalse(existingUser.isActive());
        verify(userRepository, times(1)).save(existingUser);
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenMissing_Throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.deactivateUser(99L);
    }

    @Test
    public void deactivateUser_WhenMissing_DoesNotSave() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        try {
            userService.deactivateUser(99L);
        } catch (ResourceNotFoundException expected) {
            // ignore
        }
        verify(userRepository, never()).save(any(User.class));
    }

    // --------------------------------------------------------
    // Helper
    // --------------------------------------------------------

    private UserDTO validCreateDto() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.agent@kemper.com");
        dto.setPassword("Str0ngPass");
        dto.setFirstName("New");
        dto.setLastName("Agent");
        dto.setAgentCode("AG-1050");
        dto.setRole(User.Role.AGENT);
        return dto;
    }
}
