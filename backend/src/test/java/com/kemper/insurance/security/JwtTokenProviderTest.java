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

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @Before
    public void setUp() {
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "testSecretKeyThatIsLongEnoughForHS512Algorithm123456789012345678901234567890");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 86400000);
    }

    // --------------------------------------------------------
    // generateToken
    // --------------------------------------------------------

    @Test
    public void generateToken_FromAuthentication_ReturnsToken() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("agent@kemper.com");
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userDetails);

        String token = jwtTokenProvider.generateToken(auth);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void generateTokenFromEmail_ReturnsValidToken() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // --------------------------------------------------------
    // getEmailFromToken
    // --------------------------------------------------------

    @Test
    public void getEmailFromToken_ValidToken_ReturnsEmail() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        String email = jwtTokenProvider.getEmailFromToken(token);

        assertEquals("agent@kemper.com", email);
    }

    // --------------------------------------------------------
    // getExpirationFromToken
    // --------------------------------------------------------

    @Test
    public void getExpirationFromToken_ValidToken_ReturnsFutureDate() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        Date expiration = jwtTokenProvider.getExpirationFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    // --------------------------------------------------------
    // validateToken
    // --------------------------------------------------------

    @Test
    public void validateToken_ValidToken_ReturnsTrue() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void validateToken_MalformedToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("not-a-valid-token"));
    }

    @Test
    public void validateToken_EmptyToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    public void validateToken_WrongSecret_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        JwtTokenProvider otherProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(otherProvider, "jwtSecret", "differentSecretKeyThatIsAlsoLongEnough12345678901234567890123456789012345");
        ReflectionTestUtils.setField(otherProvider, "jwtExpirationMs", 86400000);

        assertFalse(otherProvider.validateToken(token));
    }

    @Test
    public void validateToken_ExpiredToken_ReturnsFalse() {
        JwtTokenProvider expiredProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(expiredProvider, "jwtSecret", "testSecretKeyThatIsLongEnoughForHS512Algorithm123456789012345678901234567890");
        ReflectionTestUtils.setField(expiredProvider, "jwtExpirationMs", -1000);

        String token = expiredProvider.generateTokenFromEmail("agent@kemper.com");

        assertFalse(jwtTokenProvider.validateToken(token));
    }

    // --------------------------------------------------------
    // isTokenExpired
    // --------------------------------------------------------

    @Test
    public void isTokenExpired_FreshToken_ReturnsFalse() {
        String token = jwtTokenProvider.generateTokenFromEmail("agent@kemper.com");

        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    public void isTokenExpired_ExpiredToken_ReturnsTrue() {
        JwtTokenProvider expiredProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(expiredProvider, "jwtSecret", "testSecretKeyThatIsLongEnoughForHS512Algorithm123456789012345678901234567890");
        ReflectionTestUtils.setField(expiredProvider, "jwtExpirationMs", -1000);

        String token = expiredProvider.generateTokenFromEmail("agent@kemper.com");

        assertTrue(jwtTokenProvider.isTokenExpired(token));
    }
}
