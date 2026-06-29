package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class UserDTOTest {

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_MapsAllFieldsCorrectly() {
        User user = new User();
        user.setId(1L);
        user.setEmail("agent@kemper.com");
        user.setPasswordHash("secret");
        user.setFirstName("Jane");
        user.setLastName("Agent");
        user.setAgentCode("AG-1001");
        user.setRole(User.Role.AGENT);
        user.setActive(true);
        LocalDateTime now = LocalDateTime.now();
        user.setLastLogin(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("agent@kemper.com", dto.getEmail());
        assertNull(dto.getPassword()); // password intentionally omitted
        assertEquals("Jane", dto.getFirstName());
        assertEquals("Agent", dto.getLastName());
        assertEquals("AG-1001", dto.getAgentCode());
        assertEquals(User.Role.AGENT, dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(now, dto.getLastLogin());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }

    // --------------------------------------------------------
    // getFullName
    // --------------------------------------------------------

    @Test
    public void getFullName_ReturnsCombinedName() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");

        assertEquals("John Doe", dto.getFullName());
    }

    // --------------------------------------------------------
    // Getters and setters
    // --------------------------------------------------------

    @Test
    public void settersAndGetters_WorkCorrectly() {
        UserDTO dto = new UserDTO();
        dto.setId(5L);
        dto.setEmail("test@test.com");
        dto.setPassword("password123");
        dto.setFirstName("Test");
        dto.setLastName("User");
        dto.setAgentCode("AG-9999");
        dto.setRole(User.Role.ADMIN);
        dto.setActive(false);

        assertEquals(Long.valueOf(5L), dto.getId());
        assertEquals("test@test.com", dto.getEmail());
        assertEquals("password123", dto.getPassword());
        assertEquals("Test", dto.getFirstName());
        assertEquals("User", dto.getLastName());
        assertEquals("AG-9999", dto.getAgentCode());
        assertEquals(User.Role.ADMIN, dto.getRole());
        assertEquals(false, dto.isActive());
    }
}
