package com.kemper.insurance.security;

import org.junit.Before;
import org.junit.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link JwtTokenProvider}.
 *
 * Configuration values normally injected via {@code @Value} are set with
 * {@link ReflectionTestUtils}.
 *
 * LEGACY: JUnit 4 + jjwt 0.9.x API.
 */
public class JwtTokenProviderTest {

    private static final String SECRET =
        "kemper-insurance-legacy-jwt-secret-key-do-not-use-in-production-replace-this";
    private static final int EXPIRY_MS = 86_400_000;

    private JwtTokenProvider provider;

    @Before
    public void setUp() {
        provider = newProvider(SECRET, EXPIRY_MS);
    }

    private JwtTokenProvider newProvider(String secret, int expiryMs) {
        JwtTokenProvider p = new JwtTokenProvider();
        ReflectionTestUtils.setField(p, "jwtSecret", secret);
        ReflectionTestUtils.setField(p, "jwtExpirationMs", expiryMs);
        return p;
    }

    @Test
    public void generateTokenFromEmail_ThenGetEmail_RoundTrips() {
        String token = provider.generateTokenFromEmail("agent@kemper.com");

        assertNotNull(token);
        assertEquals("agent@kemper.com", provider.getEmailFromToken(token));
    }

    @Test
    public void generateToken_UsesPrincipalUsername() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("admin@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);

        String token = provider.generateToken(auth);

        assertEquals("admin@kemper.com", provider.getEmailFromToken(token));
    }

    @Test
    public void getExpirationFromToken_IsInTheFuture() {
        String token = provider.generateTokenFromEmail("agent@kemper.com");
        Date expiry = provider.getExpirationFromToken(token);
        assertTrue(expiry.after(new Date()));
    }

    @Test
    public void validateToken_WithValidToken_ReturnsTrue() {
        String token = provider.generateTokenFromEmail("agent@kemper.com");
        assertTrue(provider.validateToken(token));
    }

    @Test
    public void validateToken_WithWrongSignature_ReturnsFalse() {
        String token = provider.generateTokenFromEmail("agent@kemper.com");
        JwtTokenProvider otherProvider = newProvider("a-totally-different-secret-value-1234567890", EXPIRY_MS);
        assertFalse(otherProvider.validateToken(token));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(provider.validateToken("this.is.not-a-jwt"));
    }

    @Test
    public void validateToken_WithEmptyToken_ReturnsFalse() {
        assertFalse(provider.validateToken(""));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        JwtTokenProvider expiredProvider = newProvider(SECRET, -1000);
        String token = expiredProvider.generateTokenFromEmail("agent@kemper.com");
        assertFalse(expiredProvider.validateToken(token));
    }

    @Test
    public void isTokenExpired_TrueForExpiredToken() {
        JwtTokenProvider expiredProvider = newProvider(SECRET, -1000);
        String token = expiredProvider.generateTokenFromEmail("agent@kemper.com");
        assertTrue(expiredProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_FalseForFreshToken() {
        String token = provider.generateTokenFromEmail("agent@kemper.com");
        assertFalse(provider.isTokenExpired(token));
    }
}
