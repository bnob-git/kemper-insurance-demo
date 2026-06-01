package com.kemper.insurance.security;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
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

@RunWith(MockitoJUnitRunner.class)
public class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "testSecretKeyForJwtSigningThatIsLongEnoughForHS512Algorithm123456789012345678901234567890");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);
    }

    // --------------------------------------------------------
    // generateToken
    // --------------------------------------------------------

    @Test
    public void generateToken_FromAuthentication_ReturnsValidToken() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("agent@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userDetails);

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    public void generateTokenFromEmail_ReturnsValidToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ReturnsCorrectEmail() {
        String token = jwtTokenProvider.generateTokenFromEmail("extract@kemper.com");

        String email = jwtTokenProvider.getEmailFromToken(token);

        assertEquals("extract@kemper.com", email);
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
    public void validateToken_ValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("valid@kemper.com");

        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_InvalidSignature_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
    }

    @Test
    public void validateToken_MalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("not-a-jwt"));
    }

    @Test
    public void validateToken_EmptyClaims_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_ExpiredToken_ReturnsFalse() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", -1000);
        String expiredToken = jwtTokenProvider.generateTokenFromEmail("expired@kemper.com");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);

        assertFalse(jwtTokenProvider.validateToken(expiredToken));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_ValidToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("test@kemper.com");

        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_ExpiredToken_ReturnsTrue() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", -1000);
        String expiredToken = jwtTokenProvider.generateTokenFromEmail("expired@kemper.com");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);

        assertTrue(jwtTokenProvider.isTokenExpired(expiredToken));
    }
}
