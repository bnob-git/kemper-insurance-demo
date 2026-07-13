package com.kemper.insurance.security;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import javax.servlet.FilterChain;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link JwtAuthenticationFilter}.
 *
 * LEGACY: JUnit 4 + Mockito; MockHttpServletRequest from spring-test.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class JwtAuthenticationFilterTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    @Before
    public void setUp() {
        SecurityContextHolder.clearContext();
        request     = new MockHttpServletRequest();
        response    = new MockHttpServletResponse();
        filterChain = org.mockito.Mockito.mock(FilterChain.class);
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------------
    // doFilterInternal - happy path
    // --------------------------------------------------------

    @Test
    public void doFilter_WithValidToken_SetsAuthentication() throws Exception {
        request.addHeader("Authorization", "Bearer valid.jwt.token");
        UserDetails details = User.withUsername("a@b.com")
            .password("x")
            .authorities(Collections.singleton(new SimpleGrantedAuthority("ROLE_AGENT")))
            .build();

        when(jwtTokenProvider.validateToken("valid.jwt.token")).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken("valid.jwt.token")).thenReturn("a@b.com");
        when(userDetailsService.loadUserByUsername("a@b.com")).thenReturn(details);

        filter.doFilter(request, response, filterChain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull("Authentication should be set", auth);
        assertEquals(details, auth.getPrincipal());
        assertEquals(1, auth.getAuthorities().size());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    // --------------------------------------------------------
    // doFilterInternal - no header
    // --------------------------------------------------------

    @Test
    public void doFilter_WithNoAuthorizationHeader_DoesNotSetAuthentication() throws Exception {
        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(any());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    public void doFilter_WithNonBearerAuthorizationHeader_DoesNotValidate() throws Exception {
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(any());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    // --------------------------------------------------------
    // doFilterInternal - invalid token
    // --------------------------------------------------------

    @Test
    public void doFilter_WithInvalidToken_DoesNotSetAuthentication() throws Exception {
        request.addHeader("Authorization", "Bearer bad.token");
        when(jwtTokenProvider.validateToken("bad.token")).thenReturn(false);

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(userDetailsService, never()).loadUserByUsername(any());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    // --------------------------------------------------------
    // doFilterInternal - thrown exception is swallowed
    // --------------------------------------------------------

    @Test
    public void doFilter_WhenValidateThrows_DoesNotPropagate() throws Exception {
        request.addHeader("Authorization", "Bearer foo");
        when(jwtTokenProvider.validateToken("foo"))
            .thenThrow(new RuntimeException("boom"));

        // Should not propagate — filter swallows exceptions.
        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    public void doFilter_WithEmptyBearerToken_DoesNotValidate() throws Exception {
        // "Bearer " with no token => StringUtils.hasText returns false
        request.addHeader("Authorization", "Bearer ");

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(any());
        verify(filterChain, times(1)).doFilter(request, response);
    }
}
