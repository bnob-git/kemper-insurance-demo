package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the User entity.
 *
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class UserTest {

    @Test
    public void defaultConstructor_ActiveDefaultsToTrueAndPoliciesEmpty() {
        User user = new User();

        assertTrue(user.isActive());
        assertNotNull(user.getPolicies());
        assertTrue(user.getPolicies().isEmpty());
    }

    @Test
    public void allArgsConstructor_PopulatesFields() {
        User user = new User("agent@kemper.com", "$2a$10$hash", "Dana", "Reed", User.Role.AGENT);

        assertEquals("agent@kemper.com", user.getEmail());
        assertEquals("$2a$10$hash", user.getPasswordHash());
        assertEquals("Dana", user.getFirstName());
        assertEquals("Reed", user.getLastName());
        assertEquals(User.Role.AGENT, user.getRole());
    }

    @Test
    public void getFullName_ConcatenatesNames() {
        User user = new User("a@b.com", "hash", "Dana", "Reed", User.Role.AGENT);
        assertEquals("Dana Reed", user.getFullName());
    }

    @Test
    public void setActive_False_DeactivatesUser() {
        User user = new User();
        user.setActive(false);
        assertFalse(user.isActive());
    }

    @Test
    public void onCreate_SetsTimestamps() {
        User user = new User();

        user.onCreate();

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void onUpdate_RefreshesUpdatedTimestamp() {
        User user = new User();
        user.setUpdatedAt(LocalDateTime.of(2020, 1, 1, 0, 0));

        user.onUpdate();

        assertTrue(user.getUpdatedAt().isAfter(LocalDateTime.of(2020, 1, 1, 0, 0)));
    }

    @Test
    public void setPolicies_ReplacesCollection() {
        User user = new User();
        Policy policy = new Policy();

        user.setPolicies(Arrays.asList(policy));

        assertEquals(1, user.getPolicies().size());
        assertEquals(policy, user.getPolicies().get(0));
    }

    @Test
    public void toString_ContainsIdentifyingFieldsButNotPasswordHash() {
        User user = new User("agent@kemper.com", "$2a$10$secret", "Dana", "Reed", User.Role.AGENT);
        user.setId(4L);

        String printed = user.toString();

        assertTrue(printed.contains("agent@kemper.com"));
        assertTrue(printed.contains("AGENT"));
        assertFalse(printed.contains("$2a$10$secret"));
    }

    @Test
    public void role_ExposesAllSupportedRoles() {
        assertEquals(3, User.Role.values().length);
        assertEquals(User.Role.ADMIN, User.Role.valueOf("ADMIN"));
    }
}
