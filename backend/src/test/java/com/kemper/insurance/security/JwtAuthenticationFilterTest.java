package com.kemper.insurance.security;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for JwtAuthenticationFilter.
 *
 * LEGACY: javax.servlet mocks (Spring's MockHttpServletRequest for Servlet 4.0).
 * Migration: jakarta.servlet mocks come from spring-test 6.x with Spring Boot 3.x.
 */
@RunWith(MockitoJUnitRunner.class)
public class JwtAuthenticationFilterTest {

    private static final String TOKEN = "valid.jwt.token";

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;
    private UserDetails userDetails;

    @Before
    public void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
        userDetails = org.springframework.security.core.userdetails.User.builder()
            .username("agent@kemper.com")
            .password("hashed")
            .authorities(Collections.emptyList())
            .build();
        SecurityContextHolder.clearContext();
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void testValidTokenPopulatesSecurityContext() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(TOKEN)).thenReturn("agent@kemper.com");
        when(userDetailsService.loadUserByUsername("agent@kemper.com")).thenReturn(userDetails);

        filter.doFilter(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertEquals(userDetails, authentication.getPrincipal());
        assertNull(authentication.getCredentials());
        assertTrue(authentication.getDetails() instanceof WebAuthenticationDetails);
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void testMissingAuthorizationHeaderLeavesContextEmpty() throws Exception {
        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void testNonBearerAuthorizationHeaderIsIgnored() throws Exception {
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
    }

    @Test
    public void testBlankBearerTokenIsIgnored() throws Exception {
        request.addHeader("Authorization", "Bearer ");

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
    }

    @Test
    public void testInvalidTokenLeavesContextEmpty() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(false);

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        assertNotNull(filterChain.getRequest());
    }

    /**
     * LEGACY: The filter swallows exceptions and continues the chain unauthenticated
     * rather than returning 401 itself.
     */
    @Test
    public void testUnknownUserIsSwallowedAndChainContinues() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(TOKEN)).thenReturn("ghost@kemper.com");
        when(userDetailsService.loadUserByUsername("ghost@kemper.com"))
            .thenThrow(new UsernameNotFoundException("User not found"));

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(200, response.getStatus());
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void testTokenProviderFailureIsSwallowedAndChainContinues() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenThrow(new IllegalStateException("provider down"));

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(filterChain.getRequest());
    }
}
