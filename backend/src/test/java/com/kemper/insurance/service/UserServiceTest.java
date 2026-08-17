package com.kemper.insurance.service;

import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.UserDTO;
import com.kemper.insurance.model.entity.AuditLog;
import com.kemper.insurance.model.entity.User;
import com.kemper.insurance.repository.AuditLogRepository;
import com.kemper.insurance.repository.UserRepository;
import com.kemper.insurance.util.Constants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UserService.
 *
 * LEGACY: JUnit 4 + MockitoJUnitRunner.Silent (shared @Before stubs).
 * See PolicyServiceTest for JUnit 5 migration notes.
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
    private UserDTO testUserDTO;

    @Before
    public void setUp() {
        testUser = new User("agent@kemper.com", "hashed", "Alice", "Adams", User.Role.AGENT);
        testUser.setId(1L);
        testUser.setAgentCode("AG-1042");
        testUser.setActive(true);

        testUserDTO = new UserDTO();
        testUserDTO.setEmail("agent@kemper.com");
        testUserDTO.setPassword("Str0ngPass");
        testUserDTO.setFirstName("Alice");
        testUserDTO.setLastName("Adams");
        testUserDTO.setAgentCode("AG-1042");
        testUserDTO.setRole(User.Role.AGENT);

        when(passwordEncoder.encode(anyString())).thenReturn("encoded-hash");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // READ
    // --------------------------------------------------------

    @Test
    public void testGetAllUsersReturnsMappedDTOs() {
        User other = new User("cust@kemper.com", "h", "Bob", "Brown", User.Role.CUSTOMER);
        other.setId(2L);
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, other));

        List<UserDTO> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("agent@kemper.com", result.get(0).getEmail());
        assertEquals(User.Role.CUSTOMER, result.get(1).getRole());
    }

    @Test
    public void testGetAllUsersReturnsEmptyListWhenNoUsers() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(userService.getAllUsers().isEmpty());
    }

    @Test
    public void testGetUserByIdFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(Long.valueOf(1L), result.getId());
        assertEquals("Alice Adams", result.getFullName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetUserByIdNotFoundThrows() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.getUserById(99L);
    }

    @Test
    public void testGetUserByIdNeverExposesPassword() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        assertNull(userService.getUserById(1L).getPassword());
    }

    @Test
    public void testGetUserByEmailFound() {
        when(userRepository.findByEmailIgnoreCase("agent@kemper.com")).thenReturn(Optional.of(testUser));

        UserDTO result = userService.getUserByEmail("agent@kemper.com");

        assertEquals("agent@kemper.com", result.getEmail());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetUserByEmailNotFoundThrows() {
        when(userRepository.findByEmailIgnoreCase("missing@kemper.com")).thenReturn(Optional.empty());
        userService.getUserByEmail("missing@kemper.com");
    }

    // --------------------------------------------------------
    // CREATE
    // --------------------------------------------------------

    @Test
    public void testCreateUserSuccess() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode(anyString())).thenReturn(false);

        UserDTO result = userService.createUser(testUserDTO);

        assertNotNull(result);
        assertEquals("agent@kemper.com", result.getEmail());
        verify(passwordEncoder).encode("Str0ngPass");
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void testCreateUserNormalisesEmailAndActivates() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode(anyString())).thenReturn(false);
        testUserDTO.setEmail("  Agent@Kemper.COM  ");

        userService.createUser(testUserDTO);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("agent@kemper.com", captor.getValue().getEmail());
        assertEquals("encoded-hash", captor.getValue().getPasswordHash());
        assertTrue(captor.getValue().isActive());
    }

    @Test
    public void testCreateUserWritesAuditLog() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode(anyString())).thenReturn(false);

        userService.createUser(testUserDTO);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(Constants.ENTITY_USER, captor.getValue().getEntityType());
        assertEquals(Constants.AUDIT_ACTION_CREATE, captor.getValue().getAction());
        assertEquals("system", captor.getValue().getPerformedBy());
    }

    @Test
    public void testCreateUserUsesAuthenticatedUserAsAuditPerformer() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode(anyString())).thenReturn(false);
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("admin@kemper.com", "pwd", Collections.emptyList()));

        userService.createUser(testUserDTO);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals("admin@kemper.com", captor.getValue().getPerformedBy());
    }

    @Test
    public void testCreateUserSucceedsWhenAuditLogWriteFails() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode(anyString())).thenReturn(false);
        doThrow(new RuntimeException("audit table offline"))
            .when(auditLogRepository).save(any(AuditLog.class));

        assertNotNull(userService.createUser(testUserDTO));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateUserDuplicateEmailThrows() {
        when(userRepository.existsByEmailIgnoreCase("agent@kemper.com")).thenReturn(true);
        userService.createUser(testUserDTO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateUserMissingPasswordThrows() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        testUserDTO.setPassword(null);
        userService.createUser(testUserDTO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateUserBlankPasswordThrows() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        testUserDTO.setPassword("   ");
        userService.createUser(testUserDTO);
    }

    @Test
    public void testCreateUserWeakPasswordThrowsWithValidationDetail() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        testUserDTO.setPassword("weak");

        try {
            userService.createUser(testUserDTO);
            org.junit.Assert.fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().startsWith("Password validation failed:"));
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateUserDuplicateAgentCodeThrows() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByAgentCode("AG-1042")).thenReturn(true);
        userService.createUser(testUserDTO);
    }

    @Test
    public void testCreateUserSkipsAgentCodeCheckWhenBlank() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        testUserDTO.setAgentCode("  ");

        userService.createUser(testUserDTO);

        verify(userRepository, never()).existsByAgentCode(anyString());
    }

    // --------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------

    @Test
    public void testUpdateUserAppliesProvidedFields() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO update = new UserDTO();
        update.setFirstName("Alicia");
        update.setLastName("Anderson");
        update.setAgentCode("AG-2000");
        update.setRole(User.Role.ADMIN);

        userService.updateUser(1L, update);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("Alicia", captor.getValue().getFirstName());
        assertEquals("Anderson", captor.getValue().getLastName());
        assertEquals("AG-2000", captor.getValue().getAgentCode());
        assertEquals(User.Role.ADMIN, captor.getValue().getRole());
    }

    @Test
    public void testUpdateUserLeavesUnsetFieldsUnchanged() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUser(1L, new UserDTO());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("Alice", captor.getValue().getFirstName());
        assertEquals("hashed", captor.getValue().getPasswordHash());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    public void testUpdateUserEncodesNewPassword() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO update = new UserDTO();
        update.setPassword("NewPass123");

        userService.updateUser(1L, update);

        verify(passwordEncoder).encode("NewPass123");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("encoded-hash", captor.getValue().getPasswordHash());
    }

    @Test
    public void testUpdateUserIgnoresBlankPassword() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO update = new UserDTO();
        update.setPassword("   ");

        userService.updateUser(1L, update);

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateUserWeakPasswordThrows() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDTO update = new UserDTO();
        update.setPassword("weak");

        userService.updateUser(1L, update);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testUpdateUserNotFoundThrows() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.updateUser(99L, new UserDTO());
    }

    @Test
    public void testUpdateUserWritesAuditLog() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUser(1L, new UserDTO());

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(Constants.AUDIT_ACTION_UPDATE, captor.getValue().getAction());
    }

    // --------------------------------------------------------
    // DEACTIVATE
    // --------------------------------------------------------

    @Test
    public void testDeactivateUserSoftDeletes() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.deactivateUser(1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertFalse(captor.getValue().isActive());
    }

    @Test
    public void testDeactivateUserWritesAuditLog() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.deactivateUser(1L);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(Constants.AUDIT_ACTION_UPDATE, captor.getValue().getAction());
        assertEquals(Long.valueOf(1L), captor.getValue().getEntityId());
        assertTrue(captor.getValue().getDetails().contains("deactivated"));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testDeactivateUserNotFoundThrows() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        userService.deactivateUser(99L);
    }

    @Test
    public void testDeactivateUserDoesNotDeleteRow() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.deactivateUser(1L);

        verify(userRepository, never()).delete(any(User.class));
        verify(userRepository, never()).deleteById(eq(1L));
    }
}
