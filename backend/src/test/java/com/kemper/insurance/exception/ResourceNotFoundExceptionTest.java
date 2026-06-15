package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ResourceNotFoundExceptionTest {

    @Test
    public void constructor_WithFieldDetails_FormatsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);

        assertTrue(ex.getMessage().contains("Policy"));
        assertTrue(ex.getMessage().contains("id"));
        assertTrue(ex.getMessage().contains("42"));
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(42L, ex.getFieldValue());
    }

    @Test
    public void constructor_WithSimpleMessage_SetsDefaults() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Custom not found");

        assertEquals("Custom not found", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }
}
