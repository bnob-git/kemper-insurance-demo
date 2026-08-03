package com.kemper.insurance.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for JwtTokenProvider.
 *
 * The @Value-injected fields (jwtSecret / jwtExpirationMs) are populated with
 * ReflectionTestUtils so no Spring context or property file is required — the
 * secret below is a throwaway test value.
 *
 * LEGACY: jjwt 0.9.x API (Jwts.parser(), SignatureAlgorithm enum) + JUnit 4.
 * Migration: jjwt 0.11+ (Jwts.parserBuilder(), Keys.hmacShaKeyFor) + JUnit 5.
 */
@RunWith(MockitoJUnitRunner.class)
public class JwtTokenProviderTest {

    private static final String TEST_SECRET = "test-only-secret-value-for-unit-tests-not-a-real-key";
    private static final int ONE_HOUR_MS = 3_600_000;

    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", ONE_HOUR_MS);
    }

    private Authentication authenticationFor(String email) {
        UserDetails principal = User.builder()
            .username(email)
            .password("$2a$10$hash")
            .authorities(AuthorityUtils.createAuthorityList("ROLE_AGENT"))
            .build();
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    // --------------------------------------------------------
    // generateToken / generateTokenFromEmail
    // --------------------------------------------------------

    @Test
    public void generateToken_UsesPrincipalUsernameAsSubject() {
        String token = jwtTokenProvider.generateToken(authenticationFor("j.martinez@kemper.com"));

        assertNotNull(token);
        assertEquals("j.martinez@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test
    public void generateTokenFromEmail_ProducesThreePartSignedToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("j.martinez@kemper.com");

        assertEquals("a JWS has header.payload.signature", 3, token.split("\\.").length);
    }

    @Test
    public void generateTokenFromEmail_SetsIssuerAndApplicationClaim() {
        String token = jwtTokenProvider.generateTokenFromEmail("j.martinez@kemper.com");

        io.jsonwebtoken.Claims claims = Jwts.parser()
            .setSigningKey(TEST_SECRET)
            .parseClaimsJws(token)
            .getBody();

        assertEquals("kemper-insurance", claims.getIssuer());
        assertEquals("kemper-insurance-legacy", claims.get("app"));
    }

    @Test
    public void generateTokenFromEmail_AppliesConfiguredExpiryWindow() {
        long before = System.currentTimeMillis();

        String token = jwtTokenProvider.generateTokenFromEmail("j.martinez@kemper.com");

        Date expiry = jwtTokenProvider.getExpirationFromToken(token);
        long delta = expiry.getTime() - before;
        assertTrue("expiry should be roughly the configured window away",
            delta > ONE_HOUR_MS - 10_000 && delta <= ONE_HOUR_MS + 10_000);
    }

    // --------------------------------------------------------
    // getEmailFromToken / getExpirationFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_RoundTripsSubject() {
        String token = jwtTokenProvider.generateTokenFromEmail("admin@kemper.com");

        assertEquals("admin@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    @Test(expected = io.jsonwebtoken.MalformedJwtException.class)
    public void getEmailFromToken_WithGarbageToken_Throws() {
        jwtTokenProvider.getEmailFromToken("not-a-jwt");
    }

    @Test(expected = io.jsonwebtoken.SignatureException.class)
    public void getEmailFromToken_WithForeignSignature_Throws() {
        jwtTokenProvider.getEmailFromToken(tokenSignedWith("a-completely-different-secret-value", ONE_HOUR_MS));
    }

    @Test
    public void getExpirationFromToken_ReturnsFutureDateForFreshToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("admin@kemper.com");

        assertTrue(jwtTokenProvider.getExpirationFromToken(token).after(new Date()));
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_WithFreshToken_ReturnsTrue() {
        assertTrue(jwtTokenProvider.validateToken(jwtTokenProvider.generateTokenFromEmail("admin@kemper.com")));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(tokenSignedWith(TEST_SECRET, -ONE_HOUR_MS)));
    }

    @Test
    public void validateToken_WithWrongSignature_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(
            tokenSignedWith("a-completely-different-secret-value", ONE_HOUR_MS)));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("header.payload.signature"));
    }

    @Test
    public void validateToken_WithEmptyToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_WithNullToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(null));
    }

    @Test
    public void validateToken_WithUnsignedToken_ReturnsFalse() {
        String unsigned = Jwts.builder()
            .setSubject("admin@kemper.com")
            .setExpiration(new Date(System.currentTimeMillis() + ONE_HOUR_MS))
            .compact();

        assertFalse(jwtTokenProvider.validateToken(unsigned));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_WithFreshToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.isTokenExpired(jwtTokenProvider.generateTokenFromEmail("admin@kemper.com")));
    }

    @Test
    public void isTokenExpired_WithExpiredToken_ReturnsTrue() {
        assertTrue(jwtTokenProvider.isTokenExpired(tokenSignedWith(TEST_SECRET, -ONE_HOUR_MS)));
    }

    /**
     * Builds a token directly (bypassing the provider) so the signing key and
     * expiry offset can be controlled — negative offsets produce expired tokens.
     */
    private String tokenSignedWith(String secret, int expiryOffsetMs) {
        Date now = new Date();
        return Jwts.builder()
            .setSubject("admin@kemper.com")
            .setIssuedAt(new Date(now.getTime() - 7_200_000))
            .setExpiration(new Date(now.getTime() + expiryOffsetMs))
            .setIssuer("kemper-insurance")
            .signWith(SignatureAlgorithm.HS512, secret)
            .compact();
    }
}
