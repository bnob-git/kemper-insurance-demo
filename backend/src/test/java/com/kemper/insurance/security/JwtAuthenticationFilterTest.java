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
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import javax.servlet.FilterChain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for JwtAuthenticationFilter.
 *
 * doFilterInternal is protected, so this test lives in the same package and calls it
 * directly with Spring's servlet mocks — no container or Spring context needed.
 *
 * LEGACY: javax.servlet + JUnit 4.
 * Migration: jakarta.servlet (Spring Boot 3.x) and JUnit 5; consider replacing this
 * filter with the OAuth2 resource-server BearerTokenAuthenticationFilter.
 */
@RunWith(MockitoJUnitRunner.class)
public class JwtAuthenticationFilterTest {

    private static final String VALID_TOKEN = "valid.jwt.token";

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private UserDetails userDetails;

    @Before
    public void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        userDetails = User.builder()
            .username("j.martinez@kemper.com")
            .password("$2a$10$hash")
            .authorities(AuthorityUtils.createAuthorityList("ROLE_AGENT"))
            .build();
        SecurityContextHolder.clearContext();
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void invokeFilter() throws Exception {
        filter.doFilterInternal(request, response, filterChain);
    }

    // --------------------------------------------------------
    // Happy path
    // --------------------------------------------------------

    @Test
    public void doFilterInternal_WithValidBearerToken_PopulatesSecurityContext() throws Exception {
        request.addHeader("Authorization", "Bearer " + VALID_TOKEN);
        when(jwtTokenProvider.validateToken(VALID_TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(VALID_TOKEN)).thenReturn("j.martinez@kemper.com");
        when(userDetailsService.loadUserByUsername("j.martinez@kemper.com")).thenReturn(userDetails);

        invokeFilter();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals(userDetails, auth.getPrincipal());
        assertNull("credentials are not retained", auth.getCredentials());
        assertEquals("ROLE_AGENT", auth.getAuthorities().iterator().next().getAuthority());
        assertTrue(auth.getDetails() instanceof WebAuthenticationDetails);
        verify(filterChain).doFilter(request, response);
    }

    // --------------------------------------------------------
    // Header handling
    // --------------------------------------------------------

    @Test
    public void doFilterInternal_WithNoAuthorizationHeader_LeavesContextEmpty() throws Exception {
        invokeFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void doFilterInternal_WithNonBearerScheme_LeavesContextEmpty() throws Exception {
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");

        invokeFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void doFilterInternal_WithEmptyBearerToken_LeavesContextEmpty() throws Exception {
        request.addHeader("Authorization", "Bearer ");

        invokeFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtTokenProvider, never()).validateToken(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void doFilterInternal_WithBlankHeader_LeavesContextEmpty() throws Exception {
        request.addHeader("Authorization", "");

        invokeFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    // --------------------------------------------------------
    // Invalid / failing tokens
    // --------------------------------------------------------

    @Test
    public void doFilterInternal_WithInvalidToken_DoesNotAuthenticate() throws Exception {
        request.addHeader("Authorization", "Bearer " + VALID_TOKEN);
        when(jwtTokenProvider.validateToken(VALID_TOKEN)).thenReturn(false);

        invokeFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void doFilterInternal_WhenTokenProviderThrows_SwallowsAndContinuesChain() throws Exception {
        request.addHeader("Authorization", "Bearer " + VALID_TOKEN);
        when(jwtTokenProvider.validateToken(VALID_TOKEN)).thenThrow(new IllegalStateException("provider down"));

        invokeFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void doFilterInternal_WhenUserNoLongerExists_SwallowsAndContinuesChain() throws Exception {
        request.addHeader("Authorization", "Bearer " + VALID_TOKEN);
        when(jwtTokenProvider.validateToken(VALID_TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(VALID_TOKEN)).thenReturn("ghost@kemper.com");
        when(userDetailsService.loadUserByUsername("ghost@kemper.com"))
            .thenThrow(new UsernameNotFoundException("User not found with email: ghost@kemper.com"));

        invokeFilter();

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    // --------------------------------------------------------
    // The chain always continues
    // --------------------------------------------------------

    @Test
    public void doFilterInternal_AlwaysContinuesChainRegardlessOfOutcome() throws Exception {
        request.addHeader("Authorization", "Bearer " + VALID_TOKEN);
        when(jwtTokenProvider.validateToken(VALID_TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken(VALID_TOKEN)).thenReturn("j.martinez@kemper.com");
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(userDetails);

        invokeFilter();

        verify(filterChain).doFilter(any(), any());
    }
}
