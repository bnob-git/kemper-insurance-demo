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
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.test.util.ReflectionTestUtils;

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
 * LEGACY: doFilterInternal is protected, so it is invoked via ReflectionTestUtils.
 * Migration: Spring Security 6 test support (MockMvc + SecurityMockMvcRequestPostProcessors)
 * exercises the filter chain end-to-end instead.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class JwtAuthenticationFilterTest {

    private static final String TOKEN = "valid.jwt.token";
    private static final String EMAIL = "j.martinez@kemper.com";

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
        SecurityContextHolder.clearContext();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
        userDetails = User.builder()
            .username(EMAIL)
            .password("hash")
            .authorities(Collections.emptyList())
            .build();
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void doFilterInternal_WithValidBearerToken_SetsAuthentication() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(userDetails);

        doFilter();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals(userDetails, auth.getPrincipal());
        assertNull(auth.getCredentials());
        assertTrue(auth.getDetails() instanceof WebAuthenticationDetails);
        assertEquals(request, filterChain.getRequest());
    }

    @Test
    public void doFilterInternal_WithoutAuthorizationHeader_LeavesContextEmpty() throws Exception {
        doFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
        assertEquals(request, filterChain.getRequest());
    }

    @Test
    public void doFilterInternal_WithNonBearerHeader_LeavesContextEmpty() throws Exception {
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");

        doFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
    }

    @Test
    public void doFilterInternal_WithInvalidToken_LeavesContextEmpty() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(false);

        doFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
    }

    @Test
    public void doFilterInternal_WithBlankBearerToken_SkipsValidation() throws Exception {
        request.addHeader("Authorization", "Bearer ");

        doFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
    }

    @Test
    public void doFilterInternal_WhenUserLookupFails_ContinuesChainWithoutAuthentication() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL))
            .thenThrow(new UsernameNotFoundException("User not found"));

        doFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(request, filterChain.getRequest());
    }

    private void doFilter() {
        ReflectionTestUtils.invokeMethod(filter, "doFilterInternal", request, response, filterChain);
    }
}
