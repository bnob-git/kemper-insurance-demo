package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import org.junit.After;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
 * every test). Migration: JUnit 5 + @ExtendWith(MockitoExtension.class).
 *
 * LEGACY: Manual SecurityContext mock setup.
 * Migration: @WithMockUser from spring-security-test.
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

        testUser = new User("agent@kemper.com", "$2a$10$existinghash", "Dana", "Reed", User.Role.AGENT);
        testUser.setId(1L);
        testUser.setAgentCode("AG-1042");
        testUser.setActive(true);

        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // READ
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsMappedDTOList() {
        User customer = new User("cust@kemper.com", "hash", "Sam", "Lee", User.Role.CUSTOMER);
        customer.setId(2L);
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, customer));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("agent@kemper.com", result.get(0).getEmail());
        assertEquals(User.Role.CUSTOMER, result.get(1).getRole());
        // Password hashes must never leak into DTOs
        assertNull(result.get(0).getPassword());
    }

    @Test
    public void getAllUsers_WhenNoUsers_ReturnsEmptyList() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(userService.getAllUsers().isEmpty());
    }

    @Test
    public void getUserById_WhenExists_ReturnsDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(1L);

        assertEquals(Long.valueOf(1L), result.getId());
        assertEquals("AG-1042", result.getAgentCode());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.getUserById(99L);
    }

    @Test
    public void getUserByEmail_WhenExists_ReturnsDTO() {
        when(userRepository.findByEmailIgnoreCase("AGENT@kemper.com")).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("AGENT@kemper.com");

        assertEquals("agent@kemper.com", result.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());
        userService.getUserByEmail("ghost@kemper.com");
    }

    // --------------------------------------------------------
    // CREATE
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidDTO_NormalisesEmailEncodesPasswordAndAudits() {
        UserDTO dto = buildCreateRequest("  New.Agent@Kemper.COM  ", "Str0ngPass");
        dto.setAgentCode("AG-2000");
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-2000")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        UserDTO result = userService.createUser(dto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertEquals("new.agent@kemper.com", saved.getEmail());
        assertEquals("$2a$10$encoded", saved.getPasswordHash());
        assertTrue(saved.isActive());
        assertEquals(User.Role.AGENT, saved.getRole());
        assertEquals(Long.valueOf(10L), result.getId());
        verify(passwordEncoder).encode("Str0ngPass");

        ArgumentCaptor<AuditLog> logCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(logCaptor.capture());
        assertEquals("CREATE", logCaptor.getValue().getAction());
        assertEquals("admin@kemper.com", logCaptor.getValue().getPerformedBy());
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateEmail_ThrowsIllegalArgument() {
        UserDTO dto = buildCreateRequest("agent@kemper.com", "Str0ngPass");
        when(userRepository.existsByEmailIgnoreCase("agent@kemper.com")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithMissingPassword_ThrowsIllegalArgument() {
        UserDTO dto = buildCreateRequest("new@kemper.com", null);
        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithBlankPassword_ThrowsIllegalArgument() {
        UserDTO dto = buildCreateRequest("new@kemper.com", "   ");
        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        userService.createUser(dto);
    }

    @Test
    public void createUser_WithWeakPassword_ThrowsWithValidationDetails() {
        UserDTO dto = buildCreateRequest("new@kemper.com", "weak");
        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        try {
            userService.createUser(dto);
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("Password validation failed: "));
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateAgentCode_ThrowsIllegalArgument() {
        UserDTO dto = buildCreateRequest("new@kemper.com", "Str0ngPass");
        dto.setAgentCode("AG-1042");
        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test
    public void createUser_WithBlankAgentCode_SkipsAgentCodeUniquenessCheck() {
        UserDTO dto = buildCreateRequest("new@kemper.com", "Str0ngPass");
        dto.setAgentCode("   ");
        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.createUser(dto);

        verify(userRepository, never()).existsByAgentCode(anyString());
    }

    // --------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------

    @Test
    public void updateUser_WithPartialDTO_UpdatesOnlyProvidedFields() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Danielle");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        UserDTO result = userService.updateUser(1L, dto);

        assertEquals("Danielle", result.getFirstName());
        assertEquals("Reed", result.getLastName());
        assertEquals("AG-1042", result.getAgentCode());
        assertEquals(User.Role.AGENT, result.getRole());
        // Password untouched when not supplied
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    public void updateUser_WithNewPassword_ReencodesPasswordHash() {
        UserDTO dto = new UserDTO();
        dto.setPassword("N3wStrongPass");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.updateUser(1L, dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("$2a$10$encoded", captor.getValue().getPasswordHash());
        verify(passwordEncoder).encode("N3wStrongPass");
    }

    @Test
    public void updateUser_WithWeakPassword_ThrowsAndDoesNotSave() {
        UserDTO dto = new UserDTO();
        dto.setPassword("short");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        try {
            userService.updateUser(1L, dto);
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("Password validation failed: "));
        }
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    public void updateUser_WithBlankPassword_LeavesHashUnchanged() {
        UserDTO dto = new UserDTO();
        dto.setPassword("  ");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.updateUser(1L, dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("$2a$10$existinghash", captor.getValue().getPasswordHash());
    }

    @Test
    public void updateUser_WritesUpdateAuditLog() {
        UserDTO dto = new UserDTO();
        dto.setRole(User.Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.updateUser(1L, dto);

        ArgumentCaptor<AuditLog> logCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(logCaptor.capture());
        assertEquals("UPDATE", logCaptor.getValue().getAction());
        assertEquals("User", logCaptor.getValue().getEntityType());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.updateUser(99L, new UserDTO());
    }

    // --------------------------------------------------------
    // DEACTIVATE
    // --------------------------------------------------------

    @Test
    public void deactivateUser_SetsActiveFalseAndAudits() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.deactivateUser(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertFalse(captor.getValue().isActive());
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenNotExists_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.deactivateUser(99L);
    }

    @Test
    public void auditLogFailure_DoesNotBreakBusinessOperation() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
        when(auditLogRepository.save(any(AuditLog.class)))
            .thenThrow(new RuntimeException("audit table unavailable"));

        userService.deactivateUser(1L);

        verify(userRepository).save(any(User.class));
    }

    @Test
    public void unauthenticatedContext_AuditsAsSystem() {
        SecurityContextHolder.clearContext();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.deactivateUser(1L);

        ArgumentCaptor<AuditLog> logCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(logCaptor.capture());
        assertEquals("system", logCaptor.getValue().getPerformedBy());
    }

    // --------------------------------------------------------
    // Helper
    // --------------------------------------------------------

    private UserDTO buildCreateRequest(String email, String password) {
        UserDTO dto = new UserDTO();
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setFirstName("New");
        dto.setLastName("Agent");
        dto.setRole(User.Role.AGENT);
        return dto;
    }
}
