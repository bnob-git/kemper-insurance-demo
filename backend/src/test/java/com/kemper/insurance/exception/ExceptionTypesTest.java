package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the custom exception hierarchy: message formatting,
 * accessors, and the @ResponseStatus contract relied upon by the API.
 */
public class ExceptionTypesTest {

    // --------------------------------------------------------
    // ResourceNotFoundException
    // --------------------------------------------------------

    @Test
    public void testResourceNotFoundFormatsMessageFromFields() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Claim", "claimNumber", "CL-000123");

        assertEquals("Claim not found with claimNumber: 'CL-000123'", ex.getMessage());
        assertEquals("Claim", ex.getResourceName());
        assertEquals("claimNumber", ex.getFieldName());
        assertEquals("CL-000123", ex.getFieldValue());
    }

    @Test
    public void testResourceNotFoundWithNumericFieldValue() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 99L);

        assertEquals("Policy not found with id: '99'", ex.getMessage());
        assertEquals(99L, ex.getFieldValue());
    }

    @Test
    public void testResourceNotFoundWithNullFieldValue() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User", "email", null);

        assertEquals("User not found with email: 'null'", ex.getMessage());
    }

    @Test
    public void testResourceNotFoundMessageOnlyConstructorUsesDefaults() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy is gone");

        assertEquals("Policy is gone", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }

    @Test
    public void testResourceNotFoundIsRuntimeExceptionMappedTo404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 1L);

        assertTrue(ex instanceof RuntimeException);
        ResponseStatus status = ResourceNotFoundException.class.getAnnotation(ResponseStatus.class);
        assertNotNull(status);
        assertEquals(HttpStatus.NOT_FOUND, status.value());
    }

    // --------------------------------------------------------
    // UnauthorizedException
    // --------------------------------------------------------

    @Test
    public void testUnauthorizedExceptionKeepsMessage() {
        UnauthorizedException ex = new UnauthorizedException("You do not own policy KP-000001");

        assertEquals("You do not own policy KP-000001", ex.getMessage());
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void testUnauthorizedExceptionIsMappedTo403() {
        ResponseStatus status = UnauthorizedException.class.getAnnotation(ResponseStatus.class);

        assertNotNull(status);
        assertEquals(HttpStatus.FORBIDDEN, status.value());
    }
}
