package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Unit tests for ResourceNotFoundException.
 *
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class ResourceNotFoundExceptionTest {

    @Test
    public void threeArgConstructor_BuildsFormattedMessageAndExposesFields() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);

        assertEquals("Policy not found with id: '42'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(42L, ex.getFieldValue());
    }

    @Test
    public void threeArgConstructor_WithNullFieldValue_RendersNullInMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Claim", "claimNumber", null);
        assertEquals("Claim not found with claimNumber: 'null'", ex.getMessage());
    }

    @Test
    public void messageConstructor_UsesDefaultFieldMetadata() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Nothing here");

        assertEquals("Nothing here", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }

    @Test
    public void isRuntimeExceptionMappedToNotFound() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User", "email", "a@b.com");
        assertEquals(RuntimeException.class, ex.getClass().getSuperclass());

        ResponseStatus annotation = ResourceNotFoundException.class.getAnnotation(ResponseStatus.class);
        assertNotNull(annotation);
        assertEquals(HttpStatus.NOT_FOUND, annotation.value());
    }
}
