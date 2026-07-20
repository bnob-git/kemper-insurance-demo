package com.kemper.insurance.model.entity;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the {@link User} entity — constructor, derived accessors,
 * lifecycle callbacks and enum.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class UserTest {

    @Test
    public void convenienceConstructor_SetsCoreFields() {
        User user = new User("a@b.com", "hash", "Ann", "Bell", User.Role.ADMIN);

        assertEquals("a@b.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals("Ann", user.getFirstName());
        assertEquals("Bell", user.getLastName());
        assertEquals(User.Role.ADMIN, user.getRole());
        // active defaults to true
        assertTrue(user.isActive());
    }

    @Test
    public void getFullName_ConcatenatesNames() {
        User user = new User();
        user.setFirstName("Mike");
        user.setLastName("Chen");
        assertEquals("Mike Chen", user.getFullName());
    }

    @Test
    public void onCreate_SetsCreatedAndUpdatedTimestamps() {
        User user = new User();
        user.onCreate();
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void onUpdate_RefreshesUpdatedTimestamp() {
        User user = new User();
        user.onCreate();
        user.onUpdate();
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void role_EnumHasExpectedValues() {
        assertEquals(3, User.Role.values().length);
        assertEquals(User.Role.AGENT, User.Role.valueOf("AGENT"));
        assertEquals(User.Role.CUSTOMER, User.Role.valueOf("CUSTOMER"));
        assertEquals(User.Role.ADMIN, User.Role.valueOf("ADMIN"));
    }

    @Test
    public void toString_ContainsEmailAndRole() {
        User user = new User("a@b.com", "hash", "Ann", "Bell", User.Role.ADMIN);
        user.setId(7L);
        String s = user.toString();
        assertTrue(s.contains("a@b.com"));
        assertTrue(s.contains("ADMIN"));
    }
}
