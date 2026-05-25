package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ResourceNotFoundExceptionTest {

    @Test
    public void constructor_WithFieldDetails_FormatsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);

        assertEquals("Policy not found with id: '42'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(42L, ex.getFieldValue());
    }

    @Test
    public void constructor_WithSimpleMessage_SetsDefaults() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Custom not found message");

        assertEquals("Custom not found message", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }
}
