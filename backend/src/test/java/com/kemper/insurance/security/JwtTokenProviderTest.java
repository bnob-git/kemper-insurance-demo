package com.kemper.insurance.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link JwtTokenProvider}.
 *
 * Uses {@link ReflectionTestUtils} to inject @Value fields (jwtSecret, jwtExpirationMs).
 *
 * LEGACY: JUnit 4 patterns.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class JwtTokenProviderTest {

    private static final String SECRET = "test-secret-1234567890-abcdefghijklmnopqrstuvwxyz";
    private static final int EXPIRATION_MS = 3_600_000; // 1 hour

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret",       SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", EXPIRATION_MS);
    }

    // --------------------------------------------------------
    // generateToken / generateTokenFromEmail
    // --------------------------------------------------------

    @Test
    public void generateTokenFromEmail_ReturnsNonEmptyToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("user@kemper.com");
        assertNotNull(token);
        assertTrue(token.length() > 20);
        // JWTs are three dot-delimited segments
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    public void generateToken_FromAuthentication_DelegatesToGenerateFromEmail() {
        UserDetails principal = User.withUsername("user@kemper.com")
                                    .password("pw")
                                    .authorities(Collections.emptyList())
                                    .build();
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertEquals("user@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ReturnsSubjectClaim() {
        String token = jwtTokenProvider.generateTokenFromEmail("alice@kemper.com");
        assertEquals("alice@kemper.com", jwtTokenProvider.getEmailFromToken(token));
    }

    // --------------------------------------------------------
    // getExpirationFromToken
    // --------------------------------------------------------

    @Test
    public void getExpirationFromToken_ReturnsFutureDate() {
        String token = jwtTokenProvider.generateTokenFromEmail("a@b.com");
        Date expiry = jwtTokenProvider.getExpirationFromToken(token);
        assertNotNull(expiry);
        assertTrue(expiry.after(new Date()));
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_WithValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("a@b.com");
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("not-a-real-token"));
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
    public void validateToken_WithWrongSignature_ReturnsFalse() {
        // Sign with a DIFFERENT secret then attempt to validate
        String foreignToken = Jwts.builder()
            .setSubject("a@b.com")
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 60_000))
            .signWith(SignatureAlgorithm.HS512, "DIFFERENT-SECRET-1234567890-ABCDEFGHIJKL")
            .compact();

        assertFalse(jwtTokenProvider.validateToken(foreignToken));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        String expired = Jwts.builder()
            .setSubject("a@b.com")
            .setIssuedAt(new Date(System.currentTimeMillis() - 120_000))
            .setExpiration(new Date(System.currentTimeMillis() - 60_000))
            .signWith(SignatureAlgorithm.HS512, SECRET)
            .compact();

        assertFalse(jwtTokenProvider.validateToken(expired));
    }

    @Test
    public void validateToken_WithUnsignedToken_ReturnsFalse() {
        String unsigned = Jwts.builder()
            .setSubject("a@b.com")
            .compact();

        assertFalse(jwtTokenProvider.validateToken(unsigned));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_WithFreshToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("a@b.com");
        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_WithExpiredToken_ReturnsTrue() {
        String expired = Jwts.builder()
            .setSubject("a@b.com")
            .setIssuedAt(new Date(System.currentTimeMillis() - 120_000))
            .setExpiration(new Date(System.currentTimeMillis() - 60_000))
            .signWith(SignatureAlgorithm.HS512, SECRET)
            .compact();

        assertTrue(jwtTokenProvider.isTokenExpired(expired));
    }

    // --------------------------------------------------------
    // Issuer claim
    // --------------------------------------------------------

    @Test
    public void generatedToken_ContainsExpectedIssuerClaim() {
        String token = jwtTokenProvider.generateTokenFromEmail("a@b.com");
        Claims claims = Jwts.parser().setSigningKey(SECRET).parseClaimsJws(token).getBody();
        assertEquals("kemper-insurance", claims.getIssuer());
        assertEquals("kemper-insurance-legacy", claims.get("app"));
    }
}
