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

import static org.junit.Assert.*;

public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "testSecretKeyForJwtTokenProviderTesting12345");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);
    }

    @Test
    public void generateToken_fromAuthentication() {
        UserDetails userDetails = new User("test@example.com", "password", Collections.emptyList());
        Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, Collections.emptyList());

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void generateTokenFromEmail_returnsValidToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@example.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void getEmailFromToken_extractsCorrectEmail() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@example.com");
        String email = jwtTokenProvider.getEmailFromToken(token);

        assertEquals("test@example.com", email);
    }

    @Test
    public void getExpirationFromToken_returnsFutureDate() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@example.com");
        Date expiration = jwtTokenProvider.getExpirationFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    public void validateToken_validToken_returnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@example.com");
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
    }

    @Test
    public void validateToken_emptyToken_returnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_wrongSignature_returnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@example.com");
        assertFalse(jwtTokenProvider.validateToken(token + "tampered"));
    }

    @Test
    public void isTokenExpired_validToken_returnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@example.com");
        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_expiredToken_returnsTrue() {
        JwtTokenProvider shortLived = new JwtTokenProvider();
        ReflectionTestUtils.setField(shortLived, "jwtSecret", "testSecretKeyForJwtTokenProviderTesting12345");
        ReflectionTestUtils.setField(shortLived, "jwtExpirationMs", -1000);

        String token = shortLived.generateTokenFromEmail("test@example.com");
        assertTrue(shortLived.isTokenExpired(token));
    }
}
