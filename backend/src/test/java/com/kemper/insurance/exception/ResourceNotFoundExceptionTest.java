package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ResourceNotFoundExceptionTest {

    @Test
    public void constructor_WithThreeArgs_FormatsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);

        assertEquals("Policy not found with id: '42'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(42L, ex.getFieldValue());
    }

    @Test
    public void constructor_WithStringArg_SetsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Custom message");

        assertEquals("Custom message", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }

    @Test
    public void constructor_WithStringFieldValue_FormatsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("User", "email", "test@test.com");

        assertEquals("User not found with email: 'test@test.com'", ex.getMessage());
        assertEquals("User", ex.getResourceName());
        assertEquals("email", ex.getFieldName());
        assertEquals("test@test.com", ex.getFieldValue());
    }
}
