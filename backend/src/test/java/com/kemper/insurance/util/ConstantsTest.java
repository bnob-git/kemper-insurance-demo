package com.kemper.insurance.util;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests pinning the Constants values that the API contract and
 * identifier formats depend on.
 */
public class ConstantsTest {

    @Test
    public void apiPaths_MatchControllerRequestMappings() {
        assertEquals("/api", Constants.API_BASE_PATH);
        assertEquals("/api/auth", Constants.API_AUTH_PATH);
        assertEquals("/api/policies", Constants.API_POLICY_PATH);
        assertEquals("/api/claims", Constants.API_CLAIM_PATH);
        assertEquals("/api/users", Constants.API_USER_PATH);
        assertEquals("/api/dashboard", Constants.API_DASH_PATH);
    }

    @Test
    public void jwtConstants_MatchTokenProviderExpectations() {
        assertEquals("Authorization", Constants.JWT_HEADER);
        assertEquals("Bearer ", Constants.JWT_BEARER_PREFIX);
        assertEquals("kemper-insurance", Constants.JWT_ISSUER);
        assertEquals(86_400_000L, Constants.DEFAULT_JWT_EXPIRY_MS);
    }

    @Test
    public void identifierConstants_MatchNumberFormats() {
        assertEquals("KP-", Constants.POLICY_NUMBER_PREFIX);
        assertEquals(6, Constants.POLICY_NUMBER_PAD_LEN);
        assertEquals("CL-", Constants.CLAIM_NUMBER_PREFIX);
        assertEquals(6, Constants.CLAIM_NUMBER_PAD_LEN);
    }

    @Test
    public void roleConstants_UseSpringSecurityPrefix() {
        assertEquals("ROLE_ADMIN", Constants.ROLE_ADMIN);
        assertEquals("ROLE_AGENT", Constants.ROLE_AGENT);
        assertEquals("ROLE_CUSTOMER", Constants.ROLE_CUSTOMER);
    }

    @Test
    public void auditActionConstants_MatchPersistedValues() {
        assertEquals("CREATE", Constants.AUDIT_ACTION_CREATE);
        assertEquals("UPDATE", Constants.AUDIT_ACTION_UPDATE);
        assertEquals("DELETE", Constants.AUDIT_ACTION_DELETE);
        assertEquals("STATUS_CHANGE", Constants.AUDIT_ACTION_STATUS_CHANGE);
        assertEquals("LOGIN", Constants.AUDIT_ACTION_LOGIN);
        assertEquals("LOGOUT", Constants.AUDIT_ACTION_LOGOUT);
        assertEquals("Policy", Constants.ENTITY_POLICY);
        assertEquals("Claim", Constants.ENTITY_CLAIM);
        assertEquals("User", Constants.ENTITY_USER);
    }

    @Test
    public void paginationAndPasswordConstants_HaveSaneBounds() {
        assertEquals(8, Constants.MIN_PASSWORD_LENGTH);
        assertEquals(5, Constants.MAX_LOGIN_ATTEMPTS);
        assertTrue(Constants.DEFAULT_PAGE_SIZE <= Constants.MAX_PAGE_SIZE);
    }

    @Test
    public void class_IsFinalWithPrivateConstructor() throws Exception {
        assertTrue(Modifier.isFinal(Constants.class.getModifiers()));

        Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        constructor.newInstance();
    }
}
