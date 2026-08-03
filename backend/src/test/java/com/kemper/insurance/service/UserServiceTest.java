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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UserService.
 *
 * LEGACY: JUnit 4 + MockitoJUnitRunner.Silent (shared @Before stubs are not used by
 * every test — see PolicyServiceTest for the same pattern).
 * Migration: JUnit 5 + @ExtendWith(MockitoExtension.class), @WithMockUser for the
 * SecurityContext setup.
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
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("admin@kemper.com");
        SecurityContext secCtx = mock(SecurityContext.class);
        when(secCtx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(secCtx);

        testUser = new User();
        testUser.setId(7L);
        testUser.setEmail("j.martinez@kemper.com");
        testUser.setPasswordHash("$2a$10$existinghash");
        testUser.setFirstName("Jose");
        testUser.setLastName("Martinez");
        testUser.setAgentCode("AG-1042");
        testUser.setRole(User.Role.AGENT);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());
    }

    private UserDTO validCreateRequest() {
        UserDTO dto = new UserDTO();
        dto.setEmail("New.Agent@Kemper.com");
        dto.setPassword("Password1");
        dto.setFirstName("New");
        dto.setLastName("Agent");
        dto.setAgentCode("AG-2000");
        dto.setRole(User.Role.AGENT);
        return dto;
    }

    // --------------------------------------------------------
    // getAllUsers
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsMappedDTOList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("j.martinez@kemper.com", result.get(0).getEmail());
        assertNull("password hash must never be mapped into the DTO", result.get(0).getPassword());
    }

    @Test
    public void getAllUsers_WhenEmpty_ReturnsEmptyList() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        assertTrue(userService.getAllUsers().isEmpty());
    }

    // --------------------------------------------------------
    // getUserById / getUserByEmail
    // --------------------------------------------------------

    @Test
    public void getUserById_WhenExists_ReturnsDTO() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(7L);

        assertEquals(Long.valueOf(7L), result.getId());
        assertEquals("Jose Martinez", result.getFullName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.getUserById(99L);
    }

    @Test
    public void getUserByEmail_WhenExists_ReturnsDTO() {
        when(userRepository.findByEmailIgnoreCase("j.martinez@kemper.com")).thenReturn(Optional.of(testUser));

        assertEquals(Long.valueOf(7L), userService.getUserByEmail("j.martinez@kemper.com").getId());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findByEmailIgnoreCase("nobody@kemper.com")).thenReturn(Optional.empty());

        userService.getUserByEmail("nobody@kemper.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidRequest_NormalisesEmailHashesPasswordAndAudits() {
        UserDTO request = validCreateRequest();
        when(userRepository.existsByEmailIgnoreCase(request.getEmail())).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-2000")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User toSave = invocation.getArgument(0);
            toSave.setId(20L);
            return toSave;
        });

        UserDTO result = userService.createUser(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertEquals("email is lower-cased and trimmed", "new.agent@kemper.com", saved.getEmail());
        assertEquals("$2a$10$encoded", saved.getPasswordHash());
        assertTrue("new accounts are active", saved.isActive());
        assertEquals(User.Role.AGENT, saved.getRole());

        assertEquals(Long.valueOf(20L), result.getId());
        assertNull(result.getPassword());
        verify(passwordEncoder).encode("Password1");
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    public void createUser_WritesCreateAuditEntry() {
        UserDTO request = validCreateRequest();
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User toSave = invocation.getArgument(0);
            toSave.setId(20L);
            return toSave;
        });

        userService.createUser(request);

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        AuditLog log = auditCaptor.getValue();
        assertEquals("User", log.getEntityType());
        assertEquals("CREATE", log.getAction());
        assertEquals("admin@kemper.com", log.getPerformedBy());
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateEmail_ThrowsIllegalArgument() {
        UserDTO request = validCreateRequest();
        when(userRepository.existsByEmailIgnoreCase(request.getEmail())).thenReturn(true);

        userService.createUser(request);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithMissingPassword_ThrowsIllegalArgument() {
        UserDTO request = validCreateRequest();
        request.setPassword(null);
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);

        userService.createUser(request);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithBlankPassword_ThrowsIllegalArgument() {
        UserDTO request = validCreateRequest();
        request.setPassword("   ");
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);

        userService.createUser(request);
    }

    @Test
    public void createUser_WithWeakPassword_ThrowsWithValidationDetail() {
        UserDTO request = validCreateRequest();
        request.setPassword("weak");
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);

        try {
            userService.createUser(request);
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("Password validation failed: "));
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateAgentCode_ThrowsIllegalArgument() {
        UserDTO request = validCreateRequest();
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-2000")).thenReturn(true);

        userService.createUser(request);
    }

    @Test
    public void createUser_WithoutAgentCode_SkipsAgentCodeUniquenessCheck() {
        UserDTO request = validCreateRequest();
        request.setAgentCode("  ");
        request.setRole(User.Role.CUSTOMER);
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User toSave = invocation.getArgument(0);
            toSave.setId(21L);
            return toSave;
        });

        userService.createUser(request);

        verify(userRepository, never()).existsByAgentCode(anyString());
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_WithPartialPayload_OnlyUpdatesProvidedFields() {
        UserDTO update = new UserDTO();
        update.setFirstName("Josefina");
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserDTO result = userService.updateUser(7L, update);

        assertEquals("Josefina", result.getFirstName());
        assertEquals("Martinez", result.getLastName());
        assertEquals("AG-1042", result.getAgentCode());
        assertEquals(User.Role.AGENT, result.getRole());
        assertEquals("password is untouched when not supplied", "$2a$10$existinghash", testUser.getPasswordHash());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    public void updateUser_WithAllFields_UpdatesEverythingAndAudits() {
        UserDTO update = new UserDTO();
        update.setFirstName("Ana");
        update.setLastName("Ruiz");
        update.setAgentCode("AG-9999");
        update.setRole(User.Role.ADMIN);
        update.setPassword("NewPassword1");
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(7L, update);

        assertEquals("Ana", testUser.getFirstName());
        assertEquals("Ruiz", testUser.getLastName());
        assertEquals("AG-9999", testUser.getAgentCode());
        assertEquals(User.Role.ADMIN, testUser.getRole());
        assertEquals("$2a$10$encoded", testUser.getPasswordHash());

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        assertEquals("UPDATE", auditCaptor.getValue().getAction());
    }

    @Test
    public void updateUser_WithBlankPassword_DoesNotRehash() {
        UserDTO update = new UserDTO();
        update.setPassword("   ");
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(7L, update);

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    public void updateUser_WithWeakPassword_ThrowsAndDoesNotSave() {
        UserDTO update = new UserDTO();
        update.setPassword("weak");
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));

        try {
            userService.updateUser(7L, update);
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("Password validation failed: "));
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.updateUser(99L, new UserDTO());
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_SoftDeletesAndAudits() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.deactivateUser(7L);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertFalse(userCaptor.getValue().isActive());
        verify(userRepository, never()).delete(any(User.class));
        verify(userRepository, never()).deleteById(any());

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        assertTrue(auditCaptor.getValue().getDetails().contains("deactivated"));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.deactivateUser(99L);
    }

    // --------------------------------------------------------
    // Audit logging is best-effort
    // --------------------------------------------------------

    @Test
    public void auditLogFailure_DoesNotBreakBusinessOperation() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(auditLogRepository.save(any(AuditLog.class)))
            .thenThrow(new RuntimeException("audit table unavailable"));

        UserDTO result = userService.updateUser(7L, new UserDTO());

        assertNotNull("update must still succeed when audit logging fails", result);
    }

    @Test
    public void auditLog_WhenUnauthenticated_RecordsSystemAsPerformer() {
        SecurityContextHolder.clearContext();
        when(userRepository.findById(7L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(7L, new UserDTO());

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        assertEquals("system", auditCaptor.getValue().getPerformedBy());
    }
}
