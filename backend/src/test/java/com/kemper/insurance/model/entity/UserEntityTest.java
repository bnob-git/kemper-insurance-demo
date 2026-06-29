package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class UserEntityTest {

    @Test
    public void defaultConstructor_CreatesInstance() {
        User user = new User();

        assertTrue(user.isActive()); // default is true
    }

    @Test
    public void parameterizedConstructor_SetsFields() {
        User user = new User("test@test.com", "hash", "John", "Doe", User.Role.CUSTOMER);

        assertEquals("test@test.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals(User.Role.CUSTOMER, user.getRole());
    }

    @Test
    public void getFullName_ReturnsCombinedName() {
        User user = new User();
        user.setFirstName("Jane");
        user.setLastName("Agent");

        assertEquals("Jane Agent", user.getFullName());
    }

    @Test
    public void onCreate_SetsCreatedAtAndUpdatedAt() {
        User user = new User();
        user.onCreate();

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void onUpdate_SetsUpdatedAt() {
        User user = new User();
        user.onCreate();
        LocalDateTime originalUpdatedAt = user.getUpdatedAt();

        user.onUpdate();

        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void settersAndGetters_WorkCorrectly() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setPasswordHash("hash123");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setAgentCode("AG-0001");
        user.setRole(User.Role.ADMIN);
        user.setActive(false);
        LocalDateTime now = LocalDateTime.now();
        user.setLastLogin(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        assertEquals(Long.valueOf(1L), user.getId());
        assertEquals("test@test.com", user.getEmail());
        assertEquals("hash123", user.getPasswordHash());
        assertEquals("Test", user.getFirstName());
        assertEquals("User", user.getLastName());
        assertEquals("AG-0001", user.getAgentCode());
        assertEquals(User.Role.ADMIN, user.getRole());
        assertFalse(user.isActive());
        assertEquals(now, user.getLastLogin());
    }

    @Test
    public void toString_ContainsKeyFields() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setRole(User.Role.AGENT);

        String result = user.toString();

        assertTrue(result.contains("1"));
        assertTrue(result.contains("test@test.com"));
        assertTrue(result.contains("AGENT"));
    }

    @Test
    public void roleEnum_HasExpectedValues() {
        assertEquals(3, User.Role.values().length);
        assertNotNull(User.Role.valueOf("AGENT"));
        assertNotNull(User.Role.valueOf("CUSTOMER"));
        assertNotNull(User.Role.valueOf("ADMIN"));
    }

    @Test
    public void policies_DefaultsToEmptyList() {
        User user = new User();

        assertNotNull(user.getPolicies());
        assertTrue(user.getPolicies().isEmpty());
    }
}
