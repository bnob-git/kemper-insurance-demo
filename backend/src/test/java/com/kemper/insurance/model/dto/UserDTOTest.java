package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link UserDTO}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class UserDTOTest {

    @Test
    public void defaultConstructor_LeavesFieldsNull() {
        UserDTO dto = new UserDTO();
        assertNull(dto.getId());
        assertNull(dto.getEmail());
        assertNull(dto.getPassword());
        assertNull(dto.getFirstName());
        assertNull(dto.getLastName());
        assertNull(dto.getAgentCode());
        assertNull(dto.getRole());
        assertNull(dto.getLastLogin());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 12, 0);

        UserDTO dto = new UserDTO();
        dto.setId(1L);
        dto.setEmail("admin@kemper.com");
        dto.setPassword("SuperSecret123");
        dto.setFirstName("Alice");
        dto.setLastName("Adams");
        dto.setAgentCode("AG-0001");
        dto.setRole(User.Role.ADMIN);
        dto.setActive(true);
        dto.setLastLogin(now);
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        assertEquals(Long.valueOf(1L),        dto.getId());
        assertEquals("admin@kemper.com",      dto.getEmail());
        assertEquals("SuperSecret123",        dto.getPassword());
        assertEquals("Alice",                 dto.getFirstName());
        assertEquals("Adams",                 dto.getLastName());
        assertEquals("AG-0001",               dto.getAgentCode());
        assertEquals(User.Role.ADMIN,         dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(now, dto.getLastLogin());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }

    @Test
    public void getFullName_ConcatenatesFirstAndLast() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Sarah");
        dto.setLastName("Johnson");
        assertEquals("Sarah Johnson", dto.getFullName());
    }

    @Test
    public void fromEntity_MapsAllFieldsExceptPassword() {
        LocalDateTime now = LocalDateTime.now();

        User user = new User();
        user.setId(7L);
        user.setEmail("test@kemper.com");
        user.setPasswordHash("$2a$10$hashedhash");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setAgentCode("AG-0007");
        user.setRole(User.Role.AGENT);
        user.setActive(true);
        user.setLastLogin(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        UserDTO dto = UserDTO.fromEntity(user);

        assertNotNull(dto);
        assertEquals(Long.valueOf(7L),    dto.getId());
        assertEquals("test@kemper.com",   dto.getEmail());
        assertEquals("Test",              dto.getFirstName());
        assertEquals("User",              dto.getLastName());
        assertEquals("AG-0007",           dto.getAgentCode());
        assertEquals(User.Role.AGENT,     dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(now, dto.getLastLogin());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
        // Password must NOT be copied into the DTO
        assertNull("DTO must not expose the password hash", dto.getPassword());
    }

    @Test
    public void fromEntity_WhenInactive_PreservesInactive() {
        User user = new User();
        user.setEmail("inactive@kemper.com");
        user.setFirstName("In");
        user.setLastName("Active");
        user.setRole(User.Role.CUSTOMER);
        user.setActive(false);

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(false, dto.isActive());
    }
}
