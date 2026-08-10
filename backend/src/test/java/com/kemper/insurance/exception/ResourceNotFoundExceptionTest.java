package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ResourceNotFoundException.
 */
public class ResourceNotFoundExceptionTest {

    @Test
    public void constructor_WithResourceFieldValue_FormatsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 99L);

        assertEquals("Policy not found with id: '99'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(99L, ex.getFieldValue());
    }

    @Test
    public void constructor_WithStringFieldValue_FormatsMessage() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException("User", "email", "ghost@kemper.com");

        assertEquals("User not found with email: 'ghost@kemper.com'", ex.getMessage());
    }

    @Test
    public void constructor_WithMessageOnly_UsesDefaultMetadata() {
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
