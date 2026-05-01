package com.kemper.insurance.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Utility component for creating and validating JWT tokens.
 *
 * LEGACY: Uses jjwt 0.9.x API (Jwts.parser(), SignatureAlgorithm enum, SignatureException).
 * Migration: jjwt 0.11+ (required for Spring Boot 3.x) changed the API significantly:
 *   - Jwts.parser() → Jwts.parserBuilder()
 *   - SignatureException → JwtException (parent)
 *   - Keys.secretKeyFor(SignatureAlgorithm) for key generation
 *   - io.jsonwebtoken.security.SignatureException (new package)
 *
 * LEGACY: Uses Log4j 1.x Logger directly.
 * Migration: Use SLF4J facade (private static final Logger log = LoggerFactory.getLogger(...))
 * which is what Spring Boot + Logback uses automatically.
 *
 * LEGACY: @Value field injection — anti-pattern.
 * Migration: Constructor injection or @ConfigurationProperties.
 */
@Component
public class JwtTokenProvider {

    // LEGACY: Log4j 1.x Logger — Migration target: SLF4J
    private static final Logger logger = Logger.getLogger(JwtTokenProvider.class);

    // LEGACY: Field injection of configuration values
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration.ms}")
    private int jwtExpirationMs;

    /**
     * Generate a JWT token from an authenticated principal.
     *
     * LEGACY: Uses deprecated jjwt 0.9.x builder API with plain String secret.
     * Migration: Use Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)) for key.
     */
    public String generateToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        return generateTokenFromEmail(userPrincipal.getUsername());
    }

    public String generateTokenFromEmail(String email) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);

        // LEGACY: jjwt 0.9.x API — signWith(algorithm, secret) is deprecated in 0.10+
        return Jwts.builder()
                   .setSubject(email)
                   .setIssuedAt(now)
                   .setExpiration(expiry)
                   .setIssuer("kemper-insurance")
                   .claim("app", "kemper-insurance-legacy")
                   .signWith(SignatureAlgorithm.HS512, jwtSecret)
                   .compact();
    }

    /**
     * Extract the email (subject) from a JWT token.
     */
    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parser()
                            .setSigningKey(jwtSecret)
                            .parseClaimsJws(token)
                            .getBody();
        return claims.getSubject();
    }

    /**
     * Get the token expiration date.
     */
    public Date getExpirationFromToken(String token) {
        Claims claims = Jwts.parser()
                            .setSigningKey(jwtSecret)
                            .parseClaimsJws(token)
                            .getBody();
        return claims.getExpiration();
    }

    /**
     * Validate a JWT token — returns true if valid, false otherwise.
     *
     * LEGACY: Catches io.jsonwebtoken.SignatureException (jjwt 0.9.x package).
     * Migration: io.jsonwebtoken.security.SignatureException in jjwt 0.11+.
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(authToken);
            return true;
        } catch (SignatureException ex) {
            logger.error("Invalid JWT signature: " + ex.getMessage());
        } catch (MalformedJwtException ex) {
            logger.error("Invalid JWT token: " + ex.getMessage());
        } catch (ExpiredJwtException ex) {
            logger.warn("JWT token expired: " + ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            logger.error("Unsupported JWT token: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims string is empty: " + ex.getMessage());
        }
        return false;
    }

    /**
     * Check if a token is expired without throwing an exception.
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiry = getExpirationFromToken(token);
            return expiry.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
}
