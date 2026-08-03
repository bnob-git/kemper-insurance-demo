package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the User entity — derived accessors and JPA lifecycle callbacks.
 *
 * The lifecycle callbacks (@PrePersist / @PreUpdate) are protected; this test lives
 * in the same package so it can invoke them directly instead of booting a persistence
 * context.
 *
 * LEGACY: JUnit 4 + manually written getters/setters (no Lombok).
 */
public class UserTest {

    // --------------------------------------------------------
    // Constructors / defaults
    // --------------------------------------------------------

    @Test
    public void noArgConstructor_DefaultsToActiveWithEmptyPolicies() {
        User user = new User();

        assertTrue("new users are active by default", user.isActive());
        assertNotNull(user.getPolicies());
        assertTrue(user.getPolicies().isEmpty());
        assertNull(user.getId());
    }

    @Test
    public void allArgConstructor_SetsCoreFields() {
        User user = new User("j.martinez@kemper.com", "hash", "Jose", "Martinez", User.Role.AGENT);

        assertEquals("j.martinez@kemper.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals("Jose", user.getFirstName());
        assertEquals("Martinez", user.getLastName());
        assertEquals(User.Role.AGENT, user.getRole());
    }

    // --------------------------------------------------------
    // getFullName
    // --------------------------------------------------------

    @Test
    public void getFullName_JoinsFirstAndLastName() {
        User user = new User("a@b.com", "hash", "Jose", "Martinez", User.Role.AGENT);

        assertEquals("Jose Martinez", user.getFullName());
    }

    // --------------------------------------------------------
    // Lifecycle callbacks
    // --------------------------------------------------------

    @Test
    public void onCreate_PopulatesCreatedAndUpdatedTimestamps() {
        User user = new User();

        user.onCreate();

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void onUpdate_RefreshesUpdatedAtOnly() {
        User user = new User();
        LocalDateTime created = LocalDateTime.of(2020, 1, 1, 0, 0);
        user.setCreatedAt(created);
        user.setUpdatedAt(created);

        user.onUpdate();

        assertEquals("createdAt is immutable", created, user.getCreatedAt());
        assertTrue(user.getUpdatedAt().isAfter(created));
    }

    // --------------------------------------------------------
    // Accessors
    // --------------------------------------------------------

    @Test
    public void setters_MutateAllFields() {
        User user = new User();
        List<Policy> policies = new ArrayList<>(Arrays.asList(new Policy()));
        LocalDateTime lastLogin = LocalDateTime.of(2024, 3, 9, 8, 0);

        user.setId(7L);
        user.setEmail("admin@kemper.com");
        user.setPasswordHash("hash");
        user.setFirstName("Admin");
        user.setLastName("User");
        user.setAgentCode("AG-1042");
        user.setRole(User.Role.ADMIN);
        user.setActive(false);
        user.setLastLogin(lastLogin);
        user.setPolicies(policies);

        assertEquals(Long.valueOf(7L), user.getId());
        assertEquals("admin@kemper.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals("Admin", user.getFirstName());
        assertEquals("User", user.getLastName());
        assertEquals("AG-1042", user.getAgentCode());
        assertEquals(User.Role.ADMIN, user.getRole());
        assertFalse(user.isActive());
        assertEquals(lastLogin, user.getLastLogin());
        assertEquals(policies, user.getPolicies());
    }

    @Test
    public void roleEnum_ContainsExpectedValues() {
        assertEquals(3, User.Role.values().length);
        assertEquals(User.Role.AGENT, User.Role.valueOf("AGENT"));
        assertEquals(User.Role.CUSTOMER, User.Role.valueOf("CUSTOMER"));
        assertEquals(User.Role.ADMIN, User.Role.valueOf("ADMIN"));
    }

    // --------------------------------------------------------
    // toString
    // --------------------------------------------------------

    @Test
    public void toString_IncludesIdentityButNotPasswordHash() {
        User user = new User("j.martinez@kemper.com", "$2a$10$secrethash", "Jose", "Martinez", User.Role.AGENT);
        user.setId(7L);

        String rendered = user.toString();

        assertTrue(rendered.contains("7"));
        assertTrue(rendered.contains("j.martinez@kemper.com"));
        assertTrue(rendered.contains("AGENT"));
        assertFalse("password hash must never be rendered", rendered.contains("$2a$10$secrethash"));
    }
}
