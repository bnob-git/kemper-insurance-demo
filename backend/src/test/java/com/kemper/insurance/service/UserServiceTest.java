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
 * LEGACY: JUnit 4 — see PolicyServiceTest for JUnit 5 migration notes.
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
        testUser.setId(3L);
        testUser.setEmail("sarah.johnson@email.com");
        testUser.setPasswordHash("$2a$10$existinghash");
        testUser.setFirstName("Sarah");
        testUser.setLastName("Johnson");
        testUser.setRole(User.Role.CUSTOMER);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // getAllUsers
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsMappedDTOList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("sarah.johnson@email.com", result.get(0).getEmail());
        // Password hash must never leak into the DTO
        assertNull(result.get(0).getPassword());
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
    public void getUserById_WhenExists_ReturnsUserDTO() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(3L);

        assertEquals(Long.valueOf(3L), result.getId());
        assertEquals("Sarah Johnson", result.getFullName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenNotExists_ThrowsResourceNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.getUserById(99L);
    }

    @Test
    public void getUserByEmail_WhenExists_ReturnsUserDTO() {
        when(userRepository.findByEmailIgnoreCase("sarah.johnson@email.com"))
            .thenReturn(Optional.of(testUser));

        assertEquals(Long.valueOf(3L), userService.getUserByEmail("sarah.johnson@email.com").getId());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenNotExists_ThrowsResourceNotFoundException() {
        when(userRepository.findByEmailIgnoreCase("ghost@kemper.com")).thenReturn(Optional.empty());

        userService.getUserByEmail("ghost@kemper.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidDTO_NormalisesEmailAndEncodesPassword() {
        UserDTO dto = buildCreateRequest("  New.Agent@KEMPER.com ", "Str0ngPass");
        dto.setAgentCode("AG-2001");

        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-2001")).thenReturn(false);
        when(passwordEncoder.encode("Str0ngPass")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User toSave = invocation.getArgument(0);
            toSave.setId(10L);
            return toSave;
        });

        UserDTO result = userService.createUser(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("new.agent@kemper.com", captor.getValue().getEmail());
        assertEquals("$2a$10$encoded", captor.getValue().getPasswordHash());
        assertTrue(captor.getValue().isActive());
        assertEquals(Long.valueOf(10L), result.getId());
    }

    @Test
    public void createUser_WithValidDTO_WritesCreateAuditLog() {
        UserDTO dto = buildCreateRequest("new.agent@kemper.com", "Str0ngPass");

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User toSave = invocation.getArgument(0);
            toSave.setId(10L);
            return toSave;
        });

        userService.createUser(dto);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());
        assertEquals("CREATE", captor.getValue().getAction());
        assertEquals("admin@kemper.com", captor.getValue().getPerformedBy());
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateEmail_ThrowsIllegalArgumentException() {
        UserDTO dto = buildCreateRequest("sarah.johnson@email.com", "Str0ngPass");
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(true);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithoutPassword_ThrowsIllegalArgumentException() {
        UserDTO dto = buildCreateRequest("new.agent@kemper.com", null);
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithBlankPassword_ThrowsIllegalArgumentException() {
        UserDTO dto = buildCreateRequest("new.agent@kemper.com", "   ");
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithWeakPassword_ThrowsIllegalArgumentException() {
        UserDTO dto = buildCreateRequest("new.agent@kemper.com", "weak");
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);

        userService.createUser(dto);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateAgentCode_ThrowsIllegalArgumentException() {
        UserDTO dto = buildCreateRequest("new.agent@kemper.com", "Str0ngPass");
        dto.setAgentCode("AG-1042");

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);

        userService.createUser(dto);
    }

    @Test
    public void createUser_WithBlankAgentCode_SkipsAgentCodeUniquenessCheck() {
        UserDTO dto = buildCreateRequest("new.agent@kemper.com", "Str0ngPass");
        dto.setAgentCode("  ");

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.createUser(dto);

        verify(userRepository, never()).existsByAgentCode(anyString());
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_WithPartialDTO_OnlyUpdatesProvidedFields() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Sara");

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO result = userService.updateUser(3L, dto);

        assertEquals("Sara", result.getFirstName());
        assertEquals("Johnson", result.getLastName());
        assertEquals(User.Role.CUSTOMER, result.getRole());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    public void updateUser_WithNewPassword_EncodesAndStoresHash() {
        UserDTO dto = new UserDTO();
        dto.setPassword("N3wStrongPass");

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("N3wStrongPass")).thenReturn("$2a$10$newhash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.updateUser(3L, dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("$2a$10$newhash", captor.getValue().getPasswordHash());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateUser_WithWeakPassword_ThrowsIllegalArgumentException() {
        UserDTO dto = new UserDTO();
        dto.setPassword("weak");

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));

        userService.updateUser(3L, dto);
    }

    @Test
    public void updateUser_WithBlankPassword_LeavesExistingHash() {
        UserDTO dto = new UserDTO();
        dto.setPassword("   ");

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.updateUser(3L, dto);

        verify(passwordEncoder, never()).encode(anyString());
        assertEquals("$2a$10$existinghash", testUser.getPasswordHash());
    }

    @Test
    public void updateUser_WritesUpdateAuditLog() {
        UserDTO dto = new UserDTO();
        dto.setLastName("Johnson-Smith");
        dto.setAgentCode("AG-3003");
        dto.setRole(User.Role.AGENT);

        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO result = userService.updateUser(3L, dto);

        assertEquals("AG-3003", result.getAgentCode());
        assertEquals(User.Role.AGENT, result.getRole());

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());
        assertEquals("UPDATE", captor.getValue().getAction());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenNotExists_ThrowsResourceNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.updateUser(99L, new UserDTO());
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_WhenExists_SetsActiveFalseWithoutDeleting() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.deactivateUser(3L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertFalse(captor.getValue().isActive());
        verify(userRepository, never()).delete(any(User.class));
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenNotExists_ThrowsResourceNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.deactivateUser(99L);
    }

    // --------------------------------------------------------
    // Audit log failures must not break the operation
    // --------------------------------------------------------

    @Test
    public void createUser_WhenAuditLogWriteFails_StillReturnsCreatedUser() {
        UserDTO dto = buildCreateRequest("new.agent@kemper.com", "Str0ngPass");

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(auditLogRepository.save(any(AuditLog.class)))
            .thenThrow(new RuntimeException("audit store unavailable"));

        UserDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("new.agent@kemper.com", result.getEmail());
    }

    // --------------------------------------------------------
    // Helpers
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
