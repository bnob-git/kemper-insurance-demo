package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceNotFoundExceptionTest {

    @Test
    public void constructor_WithFields_SetsMessageCorrectly() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);

        assertEquals("Policy not found with id: '42'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(42L, ex.getFieldValue());
    }

    @Test
    public void constructor_WithMessage_SetsDefaults() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Custom message");

        assertEquals("Custom message", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }

    @Test
    public void constructor_WithStringFieldValue_FormatsCorrectly() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User", "email", "test@email.com");

        assertEquals("User not found with email: 'test@email.com'", ex.getMessage());
        assertEquals("email", ex.getFieldName());
        assertEquals("test@email.com", ex.getFieldValue());
    }
}
