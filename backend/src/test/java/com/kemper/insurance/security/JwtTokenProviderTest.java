package com.kemper.insurance.security;

import org.junit.Before;
import org.junit.Test;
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

public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "testSecretKeyForJwtTokenGeneration12345");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);
    }

    @Test
    public void generateToken_FromAuthentication_ReturnsToken() {
        UserDetails userDetails = User.builder()
            .username("test@kemper.com")
            .password("password")
            .authorities(Collections.emptyList())
            .build();

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userDetails);

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void generateTokenFromEmail_ReturnsValidToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("user@test.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void getEmailFromToken_ReturnsCorrectEmail() {
        String email = "test@kemper.com";
        String token = jwtTokenProvider.generateTokenFromEmail(email);

        String extracted = jwtTokenProvider.getEmailFromToken(token);

        assertEquals(email, extracted);
    }

    @Test
    public void getExpirationFromToken_ReturnsFutureDate() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        Date expiration = jwtTokenProvider.getExpirationFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    public void validateToken_ValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_InvalidToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
    }

    @Test
    public void validateToken_MalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("notavalidjwt"));
    }

    @Test
    public void validateToken_EmptyString_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_WrongSecret_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        JwtTokenProvider otherProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(otherProvider, "jwtSecret", "differentSecretKey12345678901234567");
        ReflectionTestUtils.setField(otherProvider, "jwtExpirationMs", 86400000);

        assertFalse(otherProvider.validateToken(token));
    }

    @Test
    public void isTokenExpired_FreshToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_ExpiredToken_ReturnsTrue() {
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(shortLivedProvider, "jwtSecret", "testSecretKeyForJwtTokenGeneration12345");
        ReflectionTestUtils.setField(shortLivedProvider, "jwtExpirationMs", -1000);

        String token = shortLivedProvider.generateTokenFromEmail("test@kemper.com");

        assertTrue(shortLivedProvider.isTokenExpired(token));
    }
}
