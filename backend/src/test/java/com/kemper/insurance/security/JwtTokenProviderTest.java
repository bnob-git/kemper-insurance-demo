package com.kemper.insurance.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.Before;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for JwtTokenProvider.
 *
 * LEGACY: jjwt 0.9.x API and @Value field injection — the secret and expiry
 * are injected here via ReflectionTestUtils.
 * Migration: constructor injection makes this setup unnecessary.
 */
public class JwtTokenProviderTest {

    private static final String SECRET = "test-secret-key-for-unit-tests-that-is-long-enough-for-hs512-signing";
    private static final int EXPIRATION_MS = 60_000;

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
    public void generateToken_FromAuthentication_UsesPrincipalUsernameAsSubject() {
        UserDetails principal = User.builder()
            .username("j.martinez@kemper.com")
            .password("hash")
            .authorities(Collections.emptyList())
            .build();
        Authentication authentication =
            new UsernamePasswordAuthenticationToken(principal, null, Collections.emptyList());

        String token = jwtTokenProvider.generateToken(authentication);

        assertNotNull(token);
        assertEquals("j.martinez@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test
    public void generateTokenFromEmail_SetsIssuerAndAppClaim() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        io.jsonwebtoken.Claims claims = Jwts.parser()
            .setSigningKey(SECRET)
            .parseClaimsJws(token)
            .getBody();

        assertEquals("agent@kemper.com", claims.getSubject());
        assertEquals("kemper-insurance", claims.getIssuer());
        assertEquals("kemper-insurance-legacy", claims.get("app"));
    }

    @Test
    public void generateTokenFromEmail_SetsExpiryFromConfiguredWindow() {
        long before = System.currentTimeMillis();

        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");
        Date expiry = jwtTokenProvider.getExpirationFromToken(token);

        assertTrue(expiry.getTime() >= before + EXPIRATION_MS - 1000);
        assertTrue(expiry.getTime() <= System.currentTimeMillis() + EXPIRATION_MS + 1000);
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ReturnsSubject() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertEquals("agent@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test(expected = io.jsonwebtoken.SignatureException.class)
    public void getEmailFromToken_WithTokenSignedByAnotherKey_Throws() {
        String foreignToken = Jwts.builder()
            .setSubject("attacker@evil.com")
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
            .signWith(SignatureAlgorithm.HS512, "a-completely-different-secret-key-value-for-testing")
            .compact();

        jwtTokenProvider.getEmailFromToken(foreignToken);
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_WithFreshToken_ReturnsTrue() {
        assertTrue(jwtTokenProvider.validateToken(
            jwtTokenProvider.generateTokenFromEmail("agent@kemper.com")));
    }

    @Test
    public void validateToken_WithWrongSignature_ReturnsFalse() {
        String foreignToken = Jwts.builder()
            .setSubject("attacker@evil.com")
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
            .signWith(SignatureAlgorithm.HS512, "a-completely-different-secret-key-value-for-testing")
            .compact();

        assertFalse(jwtTokenProvider.validateToken(foreignToken));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("not-a-jwt"));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(expiredToken()));
    }

    @Test
    public void validateToken_WithUnsignedToken_ReturnsFalse() {
        String unsigned = Jwts.builder()
            .setSubject("agent@kemper.com")
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
            .compact();

        assertFalse(jwtTokenProvider.validateToken(unsigned));
    }

    @Test
    public void validateToken_WithEmptyToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_WithFreshToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.isTokenExpired(
            jwtTokenProvider.generateTokenFromEmail("agent@kemper.com")));
    }

    @Test
    public void isTokenExpired_WithExpiredToken_ReturnsTrue() {
        assertTrue(jwtTokenProvider.isTokenExpired(expiredToken()));
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private String expiredToken() {
        long now = System.currentTimeMillis();
        return Jwts.builder()
            .setSubject("agent@kemper.com")
            .setIssuedAt(new Date(now - 120_000))
            .setExpiration(new Date(now - 60_000))
            .signWith(SignatureAlgorithm.HS512, SECRET)
            .compact();
    }
}
