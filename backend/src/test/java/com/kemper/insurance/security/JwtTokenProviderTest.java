package com.kemper.insurance.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.Before;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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
 * LEGACY: @Value field injection means test setup uses ReflectionTestUtils.
 * Migration: constructor injection or @ConfigurationProperties makes this unnecessary.
 *
 * LEGACY: jjwt 0.9.x API used to build the fixture tokens below.
 */
public class JwtTokenProviderTest {

    private static final String SECRET = "test-secret-key-for-unit-tests-which-is-long-enough-for-hs512";
    private static final int EXPIRATION_MS = 60_000;

    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", EXPIRATION_MS);
    }

    private String expiredToken(String email) {
        Date issuedAt = new Date(System.currentTimeMillis() - 120_000);
        Date expiry   = new Date(System.currentTimeMillis() - 60_000);
        return Jwts.builder()
                   .setSubject(email)
                   .setIssuedAt(issuedAt)
                   .setExpiration(expiry)
                   .signWith(SignatureAlgorithm.HS512, SECRET)
                   .compact();
    }

    // --------------------------------------------------------
    // Generation
    // --------------------------------------------------------

    @Test
    public void testGenerateTokenFromEmail() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertNotNull(token);
        assertEquals(3, token.split("\\.").length);
        assertEquals("agent@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test
    public void testGenerateTokenFromAuthenticationUsesPrincipalUsername() {
        UserDetails principal = org.springframework.security.core.userdetails.User.builder()
            .username("admin@kemper.com")
            .password("hashed")
            .authorities(Collections.emptyList())
            .build();
        Authentication authentication =
            new UsernamePasswordAuthenticationToken(principal, null, Collections.emptyList());

        String token = jwtTokenProvider.generateToken(authentication);

        assertEquals("admin@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test
    public void testGeneratedTokenCarriesIssuerAndAppClaim() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        io.jsonwebtoken.Claims claims = Jwts.parser()
            .setSigningKey(SECRET)
            .parseClaimsJws(token)
            .getBody();

        assertEquals("kemper-insurance", claims.getIssuer());
        assertEquals("kemper-insurance-legacy", claims.get("app"));
    }

    @Test
    public void testGetExpirationFromTokenIsInTheFuture() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        Date expiration = jwtTokenProvider.getExpirationFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
        assertTrue(expiration.getTime() - System.currentTimeMillis() <= EXPIRATION_MS);
    }

    // --------------------------------------------------------
    // Validation
    // --------------------------------------------------------

    @Test
    public void testValidateTokenAcceptsFreshToken() {
        assertTrue(jwtTokenProvider.validateToken(
            jwtTokenProvider.generateTokenFromEmail("agent@kemper.com")));
    }

    @Test
    public void testValidateTokenRejectsWrongSignature() {
        String foreignToken = Jwts.builder()
            .setSubject("agent@kemper.com")
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
            .signWith(SignatureAlgorithm.HS512, "a-completely-different-secret-value-of-sufficient-length")
            .compact();

        assertFalse(jwtTokenProvider.validateToken(foreignToken));
    }

    @Test
    public void testValidateTokenRejectsMalformedToken() {
        assertFalse(jwtTokenProvider.validateToken("not-a-jwt"));
    }

    @Test
    public void testValidateTokenRejectsExpiredToken() {
        assertFalse(jwtTokenProvider.validateToken(expiredToken("agent@kemper.com")));
    }

    @Test
    public void testValidateTokenRejectsEmptyToken() {
        assertFalse(jwtTokenProvider.validateToken(""));
        assertFalse(jwtTokenProvider.validateToken(null));
    }

    @Test
    public void testValidateTokenRejectsUnsignedToken() {
        String unsigned = Jwts.builder()
            .setSubject("agent@kemper.com")
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
            .compact();

        assertFalse(jwtTokenProvider.validateToken(unsigned));
    }

    // --------------------------------------------------------
    // Expiry helper
    // --------------------------------------------------------

    @Test
    public void testIsTokenExpiredFalseForFreshToken() {
        assertFalse(jwtTokenProvider.isTokenExpired(
            jwtTokenProvider.generateTokenFromEmail("agent@kemper.com")));
    }

    @Test
    public void testIsTokenExpiredTrueForExpiredToken() {
        assertTrue(jwtTokenProvider.isTokenExpired(expiredToken("agent@kemper.com")));
    }
}
