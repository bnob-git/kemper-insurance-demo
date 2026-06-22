package com.kemper.insurance.security;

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
 */
public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    private static final String TEST_SECRET = "myTestSecretKeyThatIsLongEnoughForHS512AlgorithmSigning123456789";
    private static final int TEST_EXPIRATION_MS = 86400000; // 24 hours

    @Before
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", TEST_EXPIRATION_MS);
    }

    // --------------------------------------------------------
    // generateToken
    // --------------------------------------------------------

    @Test
    public void generateToken_WithAuthentication_ReturnsValidToken() {
        UserDetails userDetails = User.builder()
            .username("test@kemper.com")
            .password("password")
            .authorities(Collections.emptyList())
            .build();
        Authentication auth = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    // --------------------------------------------------------
    // generateTokenFromEmail
    // --------------------------------------------------------

    @Test
    public void generateTokenFromEmail_ReturnsValidToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");
        assertNotNull(token);
        assertTrue(token.contains("."));
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ReturnsCorrectEmail() {
        String email = "sarah.johnson@kemper.com";
        String token = jwtTokenProvider.generateTokenFromEmail(email);

        String extracted = jwtTokenProvider.getEmailFromToken(token);

        assertEquals(email, extracted);
    }

    // --------------------------------------------------------
    // getExpirationFromToken
    // --------------------------------------------------------

    @Test
    public void getExpirationFromToken_ReturnsFutureDate() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        Date expiration = jwtTokenProvider.getExpirationFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_WithValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("not.a.valid.token"));
    }

    @Test
    public void validateToken_WithEmptyToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_WithWrongSignature_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");
        // Tamper with the token
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";
        assertFalse(jwtTokenProvider.validateToken(tampered));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        // Create a provider with 0ms expiration to get an expired token
        JwtTokenProvider expiredProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(expiredProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(expiredProvider, "jwtExpirationMs", -1000); // already expired

        String token = expiredProvider.generateTokenFromEmail("test@kemper.com");
        assertFalse(jwtTokenProvider.validateToken(token));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_WithFreshToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");
        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_WithExpiredToken_ReturnsTrue() {
        JwtTokenProvider expiredProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(expiredProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(expiredProvider, "jwtExpirationMs", -1000);

        String token = expiredProvider.generateTokenFromEmail("test@kemper.com");
        assertTrue(jwtTokenProvider.isTokenExpired(token));
    }
}
