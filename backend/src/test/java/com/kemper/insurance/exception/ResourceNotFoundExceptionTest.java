package com.kemper.insurance.exception;

import com.kemper.insurance.util.Constants;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ResourceNotFoundException.
 *
 * LEGACY: JUnit 4.
 * Migration: JUnit 5 + ProblemDetail-based errors (Spring Boot 3.x).
 */
public class ResourceNotFoundExceptionTest {

    @Test
    public void resourceFieldConstructor_FormatsMessageAndExposesMetadata() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException(Constants.ENTITY_POLICY, "id", 99L);

        assertEquals("Policy not found with id: '99'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(99L, ex.getFieldValue());
    }

    @Test
    public void resourceFieldConstructor_WithStringFieldValue_FormatsMessage() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException(Constants.ENTITY_USER, "email", "nobody@kemper.com");

        assertEquals("User not found with email: 'nobody@kemper.com'", ex.getMessage());
        assertEquals("nobody@kemper.com", ex.getFieldValue());
    }

    @Test
    public void resourceFieldConstructor_WithNullFieldValue_RendersNull() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException(Constants.ENTITY_CLAIM, "id", null);

        assertEquals("Claim not found with id: 'null'", ex.getMessage());
    }

    @Test
    public void messageOnlyConstructor_AppliesGenericMetadataDefaults() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Nothing here");

        assertEquals("Nothing here", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }

    @Test
    public void exception_IsUnchecked() {
        assertTrue(RuntimeException.class.isAssignableFrom(ResourceNotFoundException.class));
    }

    @Test
    public void exception_IsAnnotatedWithNotFoundStatus() {
        ResponseStatus annotation = ResourceNotFoundException.class.getAnnotation(ResponseStatus.class);

        assertNotNull(annotation);
        assertEquals(HttpStatus.NOT_FOUND, annotation.value());
    }
}
