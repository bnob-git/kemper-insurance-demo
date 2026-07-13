package com.kemper.insurance.model.entity;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link User}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class UserTest {

    @Test
    public void defaultConstructor_LeavesFieldsNull() {
        User user = new User();
        assertNull(user.getId());
        assertNull(user.getEmail());
        assertNull(user.getPasswordHash());
        assertNull(user.getFirstName());
        assertNull(user.getLastName());
        assertNull(user.getRole());
        assertNull(user.getAgentCode());
        assertNull(user.getLastLogin());
        assertNull(user.getCreatedAt());
        assertNull(user.getUpdatedAt());
        // active defaults to true via field initializer
        assertTrue("active should default to true", user.isActive());
        assertNotNull(user.getPolicies());
        assertTrue(user.getPolicies().isEmpty());
    }

    @Test
    public void allArgsConstructor_AssignsFields() {
        User user = new User("a@b.com", "hash", "Alice", "Adams", User.Role.AGENT);

        assertEquals("a@b.com",          user.getEmail());
        assertEquals("hash",             user.getPasswordHash());
        assertEquals("Alice",            user.getFirstName());
        assertEquals("Adams",            user.getLastName());
        assertEquals(User.Role.AGENT,    user.getRole());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 0, 0);
        User user = new User();

        user.setId(1L);
        user.setEmail("user@kemper.com");
        user.setPasswordHash("hashed");
        user.setFirstName("Joe");
        user.setLastName("Smith");
        user.setAgentCode("AG-1234");
        user.setRole(User.Role.CUSTOMER);
        user.setActive(false);
        user.setLastLogin(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setPolicies(new ArrayList<>());

        assertEquals(Long.valueOf(1L),     user.getId());
        assertEquals("user@kemper.com",    user.getEmail());
        assertEquals("hashed",             user.getPasswordHash());
        assertEquals("Joe",                user.getFirstName());
        assertEquals("Smith",              user.getLastName());
        assertEquals("AG-1234",            user.getAgentCode());
        assertEquals(User.Role.CUSTOMER,   user.getRole());
        assertFalse(user.isActive());
        assertEquals(now, user.getLastLogin());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getUpdatedAt());
        assertEquals(Collections.emptyList(), user.getPolicies());
    }

    @Test
    public void getFullName_ConcatenatesFirstAndLast() {
        User user = new User();
        user.setFirstName("Mike");
        user.setLastName("Chen");
        assertEquals("Mike Chen", user.getFullName());
    }

    @Test
    public void roleEnum_HasAllExpectedValues() {
        User.Role[] values = User.Role.values();
        assertEquals(3, values.length);
        assertEquals(User.Role.AGENT,    User.Role.valueOf("AGENT"));
        assertEquals(User.Role.CUSTOMER, User.Role.valueOf("CUSTOMER"));
        assertEquals(User.Role.ADMIN,    User.Role.valueOf("ADMIN"));
    }

    @Test
    public void toString_IncludesIdEmailAndRole() {
        User user = new User();
        user.setId(42L);
        user.setEmail("x@y.com");
        user.setRole(User.Role.ADMIN);
        String s = user.toString();
        assertTrue(s.contains("42"));
        assertTrue(s.contains("x@y.com"));
        assertTrue(s.contains("ADMIN"));
    }

    @Test
    public void lifecycleCallbacks_SetCreationAndUpdateTimestamps() {
        User user = new User();

        ReflectionTestUtils.invokeMethod(user, "onCreate");
        LocalDateTime createdAt = user.getCreatedAt();
        LocalDateTime firstUpdatedAt = user.getUpdatedAt();
        ReflectionTestUtils.invokeMethod(user, "onUpdate");

        assertNotNull(createdAt);
        assertNotNull(firstUpdatedAt);
        assertNotNull(user.getUpdatedAt());
    }
}
