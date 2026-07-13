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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserService}.
 *
 * LEGACY: JUnit 4 + Mockito @InjectMocks.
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

    private User existingUser;

    @Before
    public void setUp() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("admin@kemper.com");
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        existingUser = new User();
        existingUser.setId(1L);
        existingUser.setEmail("existing@kemper.com");
        existingUser.setPasswordHash("$2a$10$hash");
        existingUser.setFirstName("Existing");
        existingUser.setLastName("User");
        existingUser.setRole(User.Role.AGENT);
        existingUser.setActive(true);
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // getAllUsers
    // --------------------------------------------------------

    @Test
    public void getAllUsers_ReturnsListOfDTOs() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(existingUser));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("existing@kemper.com", result.get(0).getEmail());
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
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));

        UserDTO dto = userService.getUserById(1L);

        assertEquals("existing@kemper.com", dto.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserById_WhenMissing_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.getUserById(99L);
    }

    @Test
    public void getUserByEmail_WhenExists_ReturnsDTO() {
        when(userRepository.findByEmailIgnoreCase("existing@kemper.com"))
            .thenReturn(Optional.of(existingUser));

        UserDTO dto = userService.getUserByEmail("existing@kemper.com");

        assertEquals("existing@kemper.com", dto.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void getUserByEmail_WhenMissing_ThrowsResourceNotFound() {
        when(userRepository.findByEmailIgnoreCase("missing@kemper.com"))
            .thenReturn(Optional.empty());
        userService.getUserByEmail("missing@kemper.com");
    }

    // --------------------------------------------------------
    // createUser
    // --------------------------------------------------------

    @Test
    public void createUser_WithValidInput_PersistsAndReturnsDTO() {
        UserDTO request = new UserDTO();
        request.setEmail("new@kemper.com");
        request.setPassword("Password1");
        request.setFirstName("New");
        request.setLastName("User");
        request.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(passwordEncoder.encode("Password1")).thenReturn("encoded-pw");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        UserDTO result = userService.createUser(request);

        assertNotNull(result);
        assertEquals(Long.valueOf(10L), result.getId());

        // Verify the saved entity had email lowercased + trimmed and password encoded
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertEquals("new@kemper.com", saved.getEmail());
        assertEquals("encoded-pw",      saved.getPasswordHash());
        assertEquals(User.Role.CUSTOMER, saved.getRole());
        assertTrue(saved.isActive());

        // Audit log written
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    public void createUser_LowercasesAndTrimsEmail() {
        UserDTO request = new UserDTO();
        request.setEmail("  Mixed.Case@Example.com  ");
        request.setPassword("Password1");
        request.setFirstName("M");
        request.setLastName("C");
        request.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("  Mixed.Case@Example.com  "))
            .thenReturn(false);
        when(passwordEncoder.encode("Password1")).thenReturn("enc");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.createUser(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("mixed.case@example.com", userCaptor.getValue().getEmail());
    }

    @Test(expected = IllegalArgumentException.class)
    public void createUser_WithDuplicateEmail_ThrowsIllegalArgument() {
        UserDTO request = new UserDTO();
        request.setEmail("dup@kemper.com");
        request.setPassword("Password1");

        when(userRepository.existsByEmailIgnoreCase("dup@kemper.com")).thenReturn(true);

        userService.createUser(request);
    }

    @Test
    public void createUser_WithMissingPassword_ThrowsIllegalArgument() {
        UserDTO request = new UserDTO();
        request.setEmail("new@kemper.com");
        request.setRole(User.Role.CUSTOMER);
        request.setPassword(null);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        try {
            userService.createUser(request);
            fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Password is required"));
        }
    }

    @Test
    public void createUser_WithWeakPassword_ThrowsIllegalArgumentWithErrors() {
        UserDTO request = new UserDTO();
        request.setEmail("new@kemper.com");
        request.setPassword("weak");
        request.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);

        try {
            userService.createUser(request);
            fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Password validation failed"));
        }
    }

    @Test
    public void createUser_WithDuplicateAgentCode_ThrowsIllegalArgument() {
        UserDTO request = new UserDTO();
        request.setEmail("new@kemper.com");
        request.setPassword("Password1");
        request.setAgentCode("AG-1234");
        request.setRole(User.Role.AGENT);

        when(userRepository.existsByEmailIgnoreCase("new@kemper.com")).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1234")).thenReturn(true);

        try {
            userService.createUser(request);
            fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Agent code already in use"));
        }
    }

    // --------------------------------------------------------
    // updateUser
    // --------------------------------------------------------

    @Test
    public void updateUser_UpdatesProvidedFieldsOnly() {
        UserDTO request = new UserDTO();
        request.setFirstName("Updated");
        // lastName, agentCode, role, password intentionally null — partial update

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        UserDTO result = userService.updateUser(1L, request);

        assertEquals("Updated",       result.getFirstName());
        // Untouched fields preserved
        assertEquals("User",          result.getLastName());
        assertEquals(User.Role.AGENT, result.getRole());

        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
        // Password was NOT updated — encoder not invoked
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    public void updateUser_WithNewPassword_EncodesAndPersists() {
        UserDTO request = new UserDTO();
        request.setPassword("NewPassword1");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("NewPassword1")).thenReturn("new-encoded");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.updateUser(1L, request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("new-encoded", captor.getValue().getPasswordHash());
    }

    @Test
    public void updateUser_UpdatesAllProfileFields() {
        UserDTO request = new UserDTO();
        request.setFirstName("New");
        request.setLastName("Name");
        request.setAgentCode("AG-9000");
        request.setRole(User.Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        UserDTO result = userService.updateUser(1L, request);

        assertEquals("New", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertEquals("AG-9000", result.getAgentCode());
        assertEquals(User.Role.ADMIN, result.getRole());
    }

    @Test
    public void updateUser_WithWeakNewPassword_ThrowsIllegalArgument() {
        UserDTO request = new UserDTO();
        request.setPassword("weak");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));

        try {
            userService.updateUser(1L, request);
            fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Password validation failed"));
        }
        // Did not persist
        verify(userRepository, never()).save(any(User.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void updateUser_WhenMissing_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.updateUser(99L, new UserDTO());
    }

    // --------------------------------------------------------
    // deactivateUser
    // --------------------------------------------------------

    @Test
    public void deactivateUser_FlipsActiveAndAudits() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.deactivateUser(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertFalse(captor.getValue().isActive());
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void deactivateUser_WhenMissing_ThrowsResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.deactivateUser(99L);
    }

    @Test
    public void deactivateUser_AuditFailureDoesNotFailOperation() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));
        doThrow(new RuntimeException("audit unavailable"))
            .when(auditLogRepository).save(any(AuditLog.class));

        userService.deactivateUser(1L);

        assertFalse(existingUser.isActive());
    }

    @Test
    public void deactivateUser_WithoutAuthentication_AuditsAsSystem() {
        SecurityContextHolder.clearContext();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.deactivateUser(1L);

        ArgumentCaptor<AuditLog> auditLog = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditLog.capture());
        assertEquals("system", auditLog.getValue().getPerformedBy());
    }
}
