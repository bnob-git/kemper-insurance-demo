package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for UserDTO mapping.
 *
 * LEGACY: manual entity-to-DTO mapping — Migration: MapStruct.
 */
public class UserDTOTest {

    @Test
    public void fromEntity_MapsAllExposedFields() {
        LocalDateTime lastLogin = LocalDateTime.of(2024, 2, 1, 8, 30);
        LocalDateTime createdAt = LocalDateTime.of(2023, 1, 1, 9, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2024, 2, 1, 8, 31);

        User user = new User("Agent@Kemper.com", "$2a$10$hash", "Dana", "Reed", User.Role.AGENT);
        user.setId(11L);
        user.setAgentCode("AG-1042");
        user.setActive(true);
        user.setLastLogin(lastLogin);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(Long.valueOf(11L), dto.getId());
        assertEquals("Agent@Kemper.com", dto.getEmail());
        assertEquals("Dana", dto.getFirstName());
        assertEquals("Reed", dto.getLastName());
        assertEquals("AG-1042", dto.getAgentCode());
        assertEquals(User.Role.AGENT, dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(lastLogin, dto.getLastLogin());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }

    @Test
    public void fromEntity_NeverExposesPasswordHash() {
        User user = new User("customer@kemper.com", "$2a$10$verysecret", "Sam", "Lee", User.Role.CUSTOMER);

        UserDTO dto = UserDTO.fromEntity(user);

        assertNull(dto.getPassword());
    }

    @Test
    public void fromEntity_WithNullOptionalFields_MapsNulls() {
        User user = new User("customer@kemper.com", "hash", "Sam", "Lee", User.Role.CUSTOMER);

        UserDTO dto = UserDTO.fromEntity(user);

        assertNull(dto.getId());
        assertNull(dto.getAgentCode());
        assertNull(dto.getLastLogin());
    }

    @Test
    public void getFullName_ConcatenatesFirstAndLastName() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Dana");
        dto.setLastName("Reed");

        assertEquals("Dana Reed", dto.getFullName());
    }

    @Test
    public void setters_MutateAllFields() {
        LocalDateTime now = LocalDateTime.now();
        UserDTO dto = new UserDTO();
        dto.setId(3L);
        dto.setEmail("x@kemper.com");
        dto.setPassword("Str0ngPass");
        dto.setAgentCode("AG-0001");
        dto.setRole(User.Role.ADMIN);
        dto.setActive(false);
        dto.setLastLogin(now);
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        assertEquals(Long.valueOf(3L), dto.getId());
        assertEquals("x@kemper.com", dto.getEmail());
        assertEquals("Str0ngPass", dto.getPassword());
        assertEquals("AG-0001", dto.getAgentCode());
        assertEquals(User.Role.ADMIN, dto.getRole());
        assertEquals(false, dto.isActive());
        assertEquals(now, dto.getLastLogin());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }
}
