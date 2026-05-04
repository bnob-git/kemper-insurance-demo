package com.kemper.insurance.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT Authentication Filter — intercepts every request and validates the JWT
 * from the Authorization header, populating the Spring SecurityContext.
 *
 * LEGACY: Extends OncePerRequestFilter (still valid).
 * LEGACY: Uses javax.servlet (Java EE 8).
 * Migration: Update to jakarta.servlet (Jakarta EE 10) for Spring Boot 3.x.
 *
 * LEGACY: Log4j 1.x Logger directly used.
 * Migration: Use SLF4J facade (LoggerFactory.getLogger).
 *
 * LEGACY: Field @Autowired — anti-pattern.
 * Migration: Constructor injection.
 *
 * LEGACY: Token is extracted only from Authorization header "Bearer <token>".
 * Migration: Same pattern is valid; consider also supporting cookie-based tokens
 * for browser-facing SPAs.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // LEGACY: Log4j 1.x — Migration: SLF4J
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    // LEGACY: Field injection — Migration: constructor injection
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String jwt = extractJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                String email = jwtTokenProvider.getEmailFromToken(jwt);

                // LEGACY: Loading full UserDetails on every request — no caching.
                // Migration: Consider caching UserDetails in a Redis-backed cache
                // (Spring Boot auto-configures Spring Cache with spring-boot-starter-cache).
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );
                authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.debug("JWT authentication set for user: " + email);
            }
        } catch (Exception ex) {
            // LEGACY: Catch-all exception handling in filter — logs and continues.
            // A more robust approach: return 401 directly from the filter.
            logger.error("Could not set user authentication in security context: " + ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT from the "Authorization: Bearer <token>" header.
     *
     * LEGACY: Token extraction duplicated in some places (e.g., also in AuthController).
     * Migration: Centralise in a utility method, or use Spring Security 6.x's
     * BearerTokenAuthenticationFilter from the OAuth2 Resource Server module.
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
