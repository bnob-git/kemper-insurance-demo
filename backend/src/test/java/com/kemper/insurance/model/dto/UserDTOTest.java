package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link UserDTO} — focuses on the manual {@code fromEntity} mapping.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class UserDTOTest {

    @Test
    public void fromEntity_MapsAllFieldsExceptPassword() {
        User user = new User();
        user.setId(3L);
        user.setEmail("sarah.johnson@email.com");
        user.setPasswordHash("$2a$10$secret");
        user.setFirstName("Sarah");
        user.setLastName("Johnson");
        user.setAgentCode("AG-1042");
        user.setRole(User.Role.AGENT);
        user.setActive(true);
        LocalDateTime now = LocalDateTime.now();
        user.setLastLogin(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(Long.valueOf(3L), dto.getId());
        assertEquals("sarah.johnson@email.com", dto.getEmail());
        assertEquals("Sarah", dto.getFirstName());
        assertEquals("Johnson", dto.getLastName());
        assertEquals("AG-1042", dto.getAgentCode());
        assertEquals(User.Role.AGENT, dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(now, dto.getLastLogin());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
        // Password is never exposed via fromEntity
        assertNull(dto.getPassword());
    }

    @Test
    public void getFullName_ConcatenatesFirstAndLast() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Sarah");
        dto.setLastName("Johnson");
        assertEquals("Sarah Johnson", dto.getFullName());
    }

    @Test
    public void gettersAndSetters_RoundTrip() {
        UserDTO dto = new UserDTO();
        dto.setPassword("Str0ngPass");
        dto.setEmail("x@y.com");
        assertEquals("Str0ngPass", dto.getPassword());
        assertEquals("x@y.com", dto.getEmail());
    }
}
