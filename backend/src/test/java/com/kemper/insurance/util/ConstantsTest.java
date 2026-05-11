package com.kemper.insurance.util;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link Constants}.
 *
 * Verifies that all public constants have their expected values and that the
 * utility class itself cannot be instantiated.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ConstantsTest {

    @Test
    public void apiPathConstants_HaveExpectedValues() {
        assertEquals("/api",            Constants.API_BASE_PATH);
        assertEquals("/api/auth",       Constants.API_AUTH_PATH);
        assertEquals("/api/policies",   Constants.API_POLICY_PATH);
        assertEquals("/api/claims",     Constants.API_CLAIM_PATH);
        assertEquals("/api/users",      Constants.API_USER_PATH);
        assertEquals("/api/dashboard",  Constants.API_DASH_PATH);
    }

    @Test
    public void jwtConstants_HaveExpectedValues() {
        assertEquals("Authorization",    Constants.JWT_HEADER);
        assertEquals("Bearer ",          Constants.JWT_BEARER_PREFIX);
        assertEquals("kemper-insurance", Constants.JWT_ISSUER);
        assertEquals(86_400_000L,        Constants.DEFAULT_JWT_EXPIRY_MS);
    }

    @Test
    public void policyAndClaimNumberConstants_HaveExpectedValues() {
        assertEquals("KP-", Constants.POLICY_NUMBER_PREFIX);
        assertEquals(6,     Constants.POLICY_NUMBER_PAD_LEN);
        assertEquals("CL-", Constants.CLAIM_NUMBER_PREFIX);
        assertEquals(6,     Constants.CLAIM_NUMBER_PAD_LEN);
    }

    @Test
    public void securityConstants_HaveExpectedValues() {
        assertEquals(8, Constants.MIN_PASSWORD_LENGTH);
        assertEquals(5, Constants.MAX_LOGIN_ATTEMPTS);
    }

    @Test
    public void roleConstants_UseRolePrefix() {
        assertEquals("ROLE_ADMIN",    Constants.ROLE_ADMIN);
        assertEquals("ROLE_AGENT",    Constants.ROLE_AGENT);
        assertEquals("ROLE_CUSTOMER", Constants.ROLE_CUSTOMER);
        assertTrue(Constants.ROLE_ADMIN.startsWith("ROLE_"));
    }

    @Test
    public void paginationConstants_HaveExpectedValues() {
        assertEquals(20,  Constants.DEFAULT_PAGE_SIZE);
        assertEquals(100, Constants.MAX_PAGE_SIZE);
        assertTrue(Constants.MAX_PAGE_SIZE >= Constants.DEFAULT_PAGE_SIZE);
    }

    @Test
    public void dateFormatConstants_HaveExpectedValues() {
        assertEquals("yyyy-MM-dd",                 Constants.DATE_FORMAT);
        assertEquals("yyyy-MM-dd'T'HH:mm:ss",      Constants.DATETIME_FORMAT);
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSS",  Constants.DATETIME_FORMAT_FULL);
    }

    @Test
    public void auditActionConstants_HaveExpectedValues() {
        assertEquals("CREATE",        Constants.AUDIT_ACTION_CREATE);
        assertEquals("UPDATE",        Constants.AUDIT_ACTION_UPDATE);
        assertEquals("DELETE",        Constants.AUDIT_ACTION_DELETE);
        assertEquals("STATUS_CHANGE", Constants.AUDIT_ACTION_STATUS_CHANGE);
        assertEquals("LOGIN",         Constants.AUDIT_ACTION_LOGIN);
        assertEquals("LOGOUT",        Constants.AUDIT_ACTION_LOGOUT);
    }

    @Test
    public void entityTypeConstants_HaveExpectedValues() {
        assertEquals("Policy", Constants.ENTITY_POLICY);
        assertEquals("Claim",  Constants.ENTITY_CLAIM);
        assertEquals("User",   Constants.ENTITY_USER);
    }

    /**
     * Constants is a utility class with a private constructor — instantiation
     * via reflection should still succeed but should be the only way to do it.
     */
    @Test
    public void constructor_IsPrivate() throws NoSuchMethodException {
        Constructor<Constants> ctor = Constants.class.getDeclaredConstructor();
        assertTrue("Constants constructor should be private",
                   Modifier.isPrivate(ctor.getModifiers()));
    }

    @Test
    public void constructor_CanBeInvokedReflectively() throws NoSuchMethodException,
            IllegalAccessException, InvocationTargetException, InstantiationException {
        Constructor<Constants> ctor = Constants.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Constants instance = ctor.newInstance();
        assertNotNull(instance);
    }
}
