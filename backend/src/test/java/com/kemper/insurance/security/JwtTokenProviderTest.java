package com.kemper.insurance.security;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.Jwts;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link JwtTokenProvider}.
 *
 * The {@code @Value}-injected {@code jwtSecret} / {@code jwtExpirationMs} fields are
 * populated with {@link ReflectionTestUtils} since no Spring context is loaded.
 *
 * LEGACY: JUnit 4 + jjwt 0.9.x. Migration: JUnit 5 + jjwt 0.11+.
 */
@RunWith(MockitoJUnitRunner.class)
public class JwtTokenProviderTest {

    private static final String SECRET =
        "kemper-insurance-legacy-jwt-secret-key-do-not-use-in-production-replace-this";
    private static final int EXPIRATION_MS = 86_400_000;

    @Mock
    private Authentication authentication;

    @Mock
    private UserDetails userDetails;

    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", EXPIRATION_MS);
    }

    // --------------------------------------------------------
    // generateToken / generateTokenFromEmail
    // --------------------------------------------------------

    @Test
    public void generateToken_FromAuthentication_ProducesTokenForPrincipal() {
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("sarah.johnson@email.com");

        String token = jwtTokenProvider.generateToken(authentication);

        assertNotNull(token);
        assertEquals("sarah.johnson@email.com", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test
    public void generateTokenFromEmail_RoundTripsSubjectAndFutureExpiry() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertEquals("agent@kemper.com", jwtTokenProvider.getEmailFromToken(token));
        assertTrue(jwtTokenProvider.getExpirationFromToken(token).after(new Date()));
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_WithValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("this.is.not.a.valid.jwt"));
    }

    @Test
    public void validateToken_WithEmptyToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_WithWrongSignature_ReturnsFalse() {
        // Signed with a different secret → signature mismatch
        String foreignToken = Jwts.builder()
            .setSubject("attacker@evil.com")
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 60_000))
            .signWith(SignatureAlgorithm.HS512, "a-totally-different-secret-key-value-used-here")
            .compact();

        assertFalse(jwtTokenProvider.validateToken(foreignToken));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        String expired = expiredToken();
        assertFalse(jwtTokenProvider.validateToken(expired));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_WithFreshToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");
        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_WithExpiredToken_ReturnsTrue() {
        assertTrue(jwtTokenProvider.isTokenExpired(expiredToken()));
    }

    /** Build a token that expired in the past, signed with the same secret. */
    private String expiredToken() {
        long past = System.currentTimeMillis() - 10_000;
        return Jwts.builder()
            .setSubject("agent@kemper.com")
            .setIssuedAt(new Date(past - 1_000))
            .setExpiration(new Date(past))
            .signWith(SignatureAlgorithm.HS512, SECRET)
            .compact();
    }
}
