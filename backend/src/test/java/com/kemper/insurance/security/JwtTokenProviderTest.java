package com.kemper.insurance.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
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
 * Unit tests for JwtTokenProvider.
 *
 * LEGACY: jjwt 0.9.x API and @Value field injection populated via ReflectionTestUtils.
 * Migration: jjwt 0.11+ parserBuilder API and constructor injection /
 * @ConfigurationProperties, which removes the need for reflection in tests.
 */
public class JwtTokenProviderTest {

    private static final String SECRET = "test-secret-key-for-unit-tests-which-must-be-long-enough-for-hs512";
    private static final int EXPIRATION_MS = 60_000;

    private JwtTokenProvider tokenProvider;

    @Before
    public void setUp() {
        tokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(tokenProvider, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(tokenProvider, "jwtExpirationMs", EXPIRATION_MS);
    }

    // --------------------------------------------------------
    // generateToken / generateTokenFromEmail
    // --------------------------------------------------------

    @Test
    public void generateTokenFromEmail_ProducesTokenWithExpectedClaims() {
        String token = tokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertNotNull(token);
        Claims claims = Jwts.parser().setSigningKey(SECRET).parseClaimsJws(token).getBody();
        assertEquals("agent@kemper.com", claims.getSubject());
        assertEquals("kemper-insurance", claims.getIssuer());
        assertEquals("kemper-insurance-legacy", claims.get("app"));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }

    @Test
    public void generateToken_UsesPrincipalUsernameAsSubject() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("admin@kemper.com");
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(principal);

        String token = tokenProvider.generateToken(authentication);

        assertEquals("admin@kemper.com", tokenProvider.getEmailFromToken(token));
    }

    @Test
    public void generateTokenFromEmail_SetsExpirationAccordingToConfiguredWindow() {
        long before = System.currentTimeMillis();

        Date expiration = tokenProvider.getExpirationFromToken(
            tokenProvider.generateTokenFromEmail("agent@kemper.com"));

        long delta = expiration.getTime() - before;
        assertTrue("expiration should be within the configured window", delta > 0 && delta <= EXPIRATION_MS + 1000);
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ReturnsSubject() {
        String token = tokenProvider.generateTokenFromEmail("customer@kemper.com");
        assertEquals("customer@kemper.com", tokenProvider.getEmailFromToken(token));
    }

    @Test(expected = io.jsonwebtoken.SignatureException.class)
    public void getEmailFromToken_WithForeignSignature_Throws() {
        tokenProvider.getEmailFromToken(tokenSignedWith("another-secret-key-which-is-also-long-enough-here"));
    }

    @Test(expected = io.jsonwebtoken.MalformedJwtException.class)
    public void getEmailFromToken_WithMalformedToken_Throws() {
        tokenProvider.getEmailFromToken("not-a-jwt");
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_WithFreshToken_ReturnsTrue() {
        assertTrue(tokenProvider.validateToken(tokenProvider.generateTokenFromEmail("agent@kemper.com")));
    }

    @Test
    public void validateToken_WithWrongSignature_ReturnsFalse() {
        assertFalse(tokenProvider.validateToken(
            tokenSignedWith("another-secret-key-which-is-also-long-enough-here")));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(tokenProvider.validateToken("header.body.signature"));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        assertFalse(tokenProvider.validateToken(expiredToken()));
    }

    @Test
    public void validateToken_WithNullOrEmptyToken_ReturnsFalse() {
        assertFalse(tokenProvider.validateToken(null));
        assertFalse(tokenProvider.validateToken(""));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_WithFreshToken_ReturnsFalse() {
        assertFalse(tokenProvider.isTokenExpired(tokenProvider.generateTokenFromEmail("agent@kemper.com")));
    }

    @Test
    public void isTokenExpired_WithExpiredToken_ReturnsTrue() {
        assertTrue(tokenProvider.isTokenExpired(expiredToken()));
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private String tokenSignedWith(String secret) {
        return Jwts.builder()
                   .setSubject("agent@kemper.com")
                   .setIssuedAt(new Date())
                   .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                   .signWith(SignatureAlgorithm.HS512, secret)
                   .compact();
    }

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
