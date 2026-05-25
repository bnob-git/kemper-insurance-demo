package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class UserDTOTest {

    @Test
    public void fromEntity_MapsAllFields() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@kemper.com");
        user.setPasswordHash("$2a$10$secret");
        user.setFirstName("Jane");
        user.setLastName("Doe");
        user.setAgentCode("AG-1001");
        user.setRole(User.Role.AGENT);
        user.setActive(true);
        user.setLastLogin(LocalDateTime.of(2024, 3, 15, 10, 0));
        user.setCreatedAt(LocalDateTime.of(2024, 1, 1, 0, 0));
        user.setUpdatedAt(LocalDateTime.of(2024, 3, 15, 10, 0));

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("test@kemper.com", dto.getEmail());
        assertNull(dto.getPassword());
        assertEquals("Jane", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
        assertEquals("AG-1001", dto.getAgentCode());
        assertEquals(User.Role.AGENT, dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(LocalDateTime.of(2024, 3, 15, 10, 0), dto.getLastLogin());
    }

    @Test
    public void getFullName_CombinesFirstAndLast() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Jane");
        dto.setLastName("Doe");

        assertEquals("Jane Doe", dto.getFullName());
    }
}
