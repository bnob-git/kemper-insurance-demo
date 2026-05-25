package com.kemper.insurance.security;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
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

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "testSecretKeyForJwtTokenGenerationThatIsLongEnough");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);
    }

    // --------------------------------------------------------
    // generateToken
    // --------------------------------------------------------

    @Test
    public void generateToken_FromAuthentication_ReturnsNonNullToken() {
        UserDetails userDetails = User.builder()
            .username("agent@kemper.com")
            .password("password")
            .authorities(Collections.emptyList())
            .build();
        Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, Collections.emptyList());

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // --------------------------------------------------------
    // generateTokenFromEmail
    // --------------------------------------------------------

    @Test
    public void generateTokenFromEmail_ReturnsValidToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ExtractsCorrectEmail() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        String email = jwtTokenProvider.getEmailFromToken(token);

        assertEquals("agent@kemper.com", email);
    }

    // --------------------------------------------------------
    // getExpirationFromToken
    // --------------------------------------------------------

    @Test
    public void getExpirationFromToken_ReturnsFutureDate() {
        String token = jwtTokenProvider.generateTokenFromEmail("user@kemper.com");

        Date expiration = jwtTokenProvider.getExpirationFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_ValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("user@kemper.com");

        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_MalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("not-a-valid-jwt"));
    }

    @Test
    public void validateToken_WrongSignature_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("user@kemper.com");
        // Tamper with the token by modifying the last few characters
        String tampered = token.substring(0, token.length() - 4) + "XXXX";

        assertFalse(jwtTokenProvider.validateToken(tampered));
    }

    @Test
    public void validateToken_EmptyString_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_ExpiredToken_ReturnsFalse() {
        // Set expiration to 0ms (immediately expired)
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 0);
        String token = jwtTokenProvider.generateTokenFromEmail("user@kemper.com");
        // Restore
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);

        assertFalse(jwtTokenProvider.validateToken(token));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_ValidToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("user@kemper.com");

        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_ExpiredToken_ReturnsTrue() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 0);
        String token = jwtTokenProvider.generateTokenFromEmail("user@kemper.com");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);

        assertTrue(jwtTokenProvider.isTokenExpired(token));
    }
}
