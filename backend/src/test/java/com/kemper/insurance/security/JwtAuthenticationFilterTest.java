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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for JwtAuthenticationFilter.
 *
 * Uses Spring's MockHttpServletRequest / MockFilterChain rather than a servlet container.
 *
 * LEGACY: javax.servlet mocks — Migration: jakarta.servlet equivalents (Spring Boot 3.x).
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

    @Before
    public void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
        SecurityContextHolder.clearContext();
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void doFilterInternal_WithValidBearerToken_PopulatesSecurityContext() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(TOKEN)).thenReturn("agent@kemper.com");
        when(userDetailsService.loadUserByUsername("agent@kemper.com")).thenReturn(userDetails());

        filter.doFilterInternal(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertEquals("agent@kemper.com", ((UserDetails) authentication.getPrincipal()).getUsername());
        assertEquals(1, authentication.getAuthorities().size());
        assertNotNull(authentication.getDetails());
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void doFilterInternal_WithoutAuthorizationHeader_LeavesContextEmpty() throws Exception {
        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void doFilterInternal_WithNonBearerScheme_IgnoresHeader() throws Exception {
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
    }

    @Test
    public void doFilterInternal_WithBlankBearerToken_DoesNotAuthenticate() throws Exception {
        request.addHeader("Authorization", "Bearer ");

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
    }

    @Test
    public void doFilterInternal_WithInvalidToken_DoesNotAuthenticateButContinuesChain() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        assertNotNull(filterChain.getRequest());
    }

    @Test
    public void doFilterInternal_WhenUserLookupFails_SwallowsExceptionAndContinuesChain() throws Exception {
        request.addHeader("Authorization", "Bearer " + TOKEN);
        when(jwtTokenProvider.validateToken(TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(TOKEN)).thenReturn("ghost@kemper.com");
        when(userDetailsService.loadUserByUsername("ghost@kemper.com"))
            .thenThrow(new UsernameNotFoundException("User not found"));

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        // LEGACY: filter logs and continues instead of returning 401
        assertEquals(200, response.getStatus());
        assertNotNull(filterChain.getRequest());
    }

    private UserDetails userDetails() {
        return org.springframework.security.core.userdetails.User.builder()
            .username("agent@kemper.com")
            .password("$2a$10$hash")
            .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_AGENT")))
            .build();
    }
}
