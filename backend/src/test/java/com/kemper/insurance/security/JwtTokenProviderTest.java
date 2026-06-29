package com.kemper.insurance.security;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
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

@RunWith(MockitoJUnitRunner.class)
public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "testSecretKeyForJwtTokenProviderTesting123456789");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);
    }

    // --------------------------------------------------------
    // generateToken
    // --------------------------------------------------------

    @Test
    public void generateToken_FromAuthentication_ReturnsValidToken() {
        UserDetails userDetails = User.builder()
            .username("agent@kemper.com")
            .password("password")
            .authorities(Collections.emptyList())
            .build();
        Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, Collections.emptyList());

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    // --------------------------------------------------------
    // generateTokenFromEmail
    // --------------------------------------------------------

    @Test
    public void generateTokenFromEmail_ReturnsValidToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ReturnsCorrectEmail() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        String email = jwtTokenProvider.getEmailFromToken(token);

        assertEquals("agent@kemper.com", email);
    }

    // --------------------------------------------------------
    // getExpirationFromToken
    // --------------------------------------------------------

    @Test
    public void getExpirationFromToken_ReturnsFutureDate() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        Date expiration = jwtTokenProvider.getExpirationFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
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
    public void validateToken_WithInvalidSignature_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.jwt.token"));
    }

    @Test
    public void validateToken_WithMalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("not-a-jwt"));
    }

    @Test
    public void validateToken_WithEmptyString_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_WithExpiredToken_ReturnsFalse() {
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(shortLivedProvider, "jwtSecret", "testSecretKeyForJwtTokenProviderTesting123456789");
        ReflectionTestUtils.setField(shortLivedProvider, "jwtExpirationMs", -1000); // already expired

        String token = shortLivedProvider.generateTokenFromEmail("agent@kemper.com");

        assertFalse(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_WithWrongSecret_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        JwtTokenProvider otherProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(otherProvider, "jwtSecret", "differentSecretKeyThatWontMatchTheOriginal123456");
        ReflectionTestUtils.setField(otherProvider, "jwtExpirationMs", 86400000);

        assertFalse(otherProvider.validateToken(token));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_WithValidToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_WithExpiredToken_ReturnsTrue() {
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(shortLivedProvider, "jwtSecret", "testSecretKeyForJwtTokenProviderTesting123456789");
        ReflectionTestUtils.setField(shortLivedProvider, "jwtExpirationMs", -1000);

        String token = shortLivedProvider.generateTokenFromEmail("agent@kemper.com");

        assertTrue(jwtTokenProvider.isTokenExpired(token));
    }
}
