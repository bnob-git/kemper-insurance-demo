package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the User entity: constructors, defaults, derived values and
 * JPA lifecycle callbacks (invoked directly since no persistence context is used).
 */
public class UserTest {

    @Test
    public void defaultConstructor_LeavesUserActive() {
        assertTrue(new User().isActive());
    }

    @Test
    public void convenienceConstructor_SetsCoreFields() {
        User user = new User("j.martinez@kemper.com", "$2a$10$hash", "Jose", "Martinez", User.Role.AGENT);

        assertEquals("j.martinez@kemper.com", user.getEmail());
        assertEquals("$2a$10$hash", user.getPasswordHash());
        assertEquals(User.Role.AGENT, user.getRole());
        assertTrue(user.isActive());
        assertNull(user.getId());
    }

    @Test
    public void getFullName_ConcatenatesNames() {
        User user = new User();
        user.setFirstName("Sarah");
        user.setLastName("Johnson");

        assertEquals("Sarah Johnson", user.getFullName());
    }

    @Test
    public void getPolicies_DefaultsToEmptyMutableList() {
        User user = new User();

        assertNotNull(user.getPolicies());
        assertTrue(user.getPolicies().isEmpty());
    }

    @Test
    public void onCreate_SetsCreatedAndUpdatedTimestamps() {
        User user = new User();

        ReflectionTestUtils.invokeMethod(user, "onCreate");

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void onUpdate_SetsUpdatedTimestampOnly() {
        User user = new User();

        ReflectionTestUtils.invokeMethod(user, "onUpdate");

        assertNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void toString_IncludesIdEmailAndRoleButNotPasswordHash() {
        User user = new User("j.martinez@kemper.com", "$2a$10$secrethash", "Jose", "Martinez", User.Role.AGENT);
        user.setId(1L);

        String rendered = user.toString();

        assertTrue(rendered.contains("id=1"));
        assertTrue(rendered.contains("j.martinez@kemper.com"));
        assertTrue(rendered.contains("AGENT"));
        org.junit.Assert.assertFalse(rendered.contains("$2a$10$secrethash"));
    }

    @Test
    public void roleEnum_ContainsExpectedValues() {
        assertEquals(3, User.Role.values().length);
        assertEquals(User.Role.ADMIN, User.Role.valueOf("ADMIN"));
        assertEquals(User.Role.AGENT, User.Role.valueOf("AGENT"));
        assertEquals(User.Role.CUSTOMER, User.Role.valueOf("CUSTOMER"));
    }
}
