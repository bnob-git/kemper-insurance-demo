package com.kemper.insurance.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a user attempts to perform an action they are not authorised for (HTTP 403).
 *
 * LEGACY: Simple RuntimeException with @ResponseStatus.
 * Migration: Spring Boot 3.x / Spring Security 6.x typically handles
 * authorization failures via AccessDeniedException + AccessDeniedHandler.
 * Use ResponseStatusException or let Spring Security handle it directly.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String action, String resource) {
        super(String.format("Not authorised to perform '%s' on '%s'", action, resource));
    }
}
