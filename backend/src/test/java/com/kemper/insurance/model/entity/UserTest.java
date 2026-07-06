package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link User} entity (constructors, getters/setters, helpers).
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class UserTest {

    @Test
    public void allArgsConstructor_SetsCoreFields() {
        User user = new User("a@b.com", "hash", "Ann", "Lee", User.Role.ADMIN);

        assertEquals("a@b.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals("Ann", user.getFirstName());
        assertEquals("Lee", user.getLastName());
        assertEquals(User.Role.ADMIN, user.getRole());
    }

    @Test
    public void defaultActive_IsTrue() {
        assertTrue(new User().isActive());
    }

    @Test
    public void getFullName_ConcatenatesNames() {
        User user = new User();
        user.setFirstName("Sarah");
        user.setLastName("Johnson");
        assertEquals("Sarah Johnson", user.getFullName());
    }

    @Test
    public void gettersAndSetters_RoundTrip() {
        User user = new User();
        LocalDateTime now = LocalDateTime.now();
        user.setId(7L);
        user.setAgentCode("AG-1042");
        user.setLastLogin(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setActive(false);

        assertEquals(Long.valueOf(7L), user.getId());
        assertEquals("AG-1042", user.getAgentCode());
        assertEquals(now, user.getLastLogin());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getUpdatedAt());
        assertEquals(false, user.isActive());
    }

    @Test
    public void roleEnum_HasExpectedValues() {
        assertEquals(3, User.Role.values().length);
        assertEquals(User.Role.AGENT, User.Role.valueOf("AGENT"));
        assertEquals(User.Role.CUSTOMER, User.Role.valueOf("CUSTOMER"));
        assertEquals(User.Role.ADMIN, User.Role.valueOf("ADMIN"));
    }

    @Test
    public void toString_ContainsEmailAndRole() {
        User user = new User();
        user.setEmail("a@b.com");
        user.setRole(User.Role.AGENT);
        String s = user.toString();
        assertTrue(s.contains("a@b.com"));
        assertTrue(s.contains("AGENT"));
    }
}
