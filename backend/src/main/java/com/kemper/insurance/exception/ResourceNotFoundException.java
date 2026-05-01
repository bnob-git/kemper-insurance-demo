package com.kemper.insurance.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a requested resource cannot be found (maps to HTTP 404).
 *
 * LEGACY: Simple RuntimeException with @ResponseStatus.
 * Migration: Spring Boot 3.x supports RFC 7807 ProblemDetail via ResponseEntityExceptionHandler.
 * Replace with:
 *   throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Policy not found: " + id);
 * or use the new ProblemDetail-based ErrorResponse for structured error bodies.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName    = fieldName;
        this.fieldValue   = fieldValue;
    }

    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = "Resource";
        this.fieldName    = "id";
        this.fieldValue   = "unknown";
    }

    public String getResourceName() { return resourceName; }
    public String getFieldName()    { return fieldName; }
    public Object getFieldValue()   { return fieldValue; }
}
