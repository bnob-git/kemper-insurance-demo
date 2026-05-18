package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ResourceNotFoundExceptionTest {

    @Test
    public void threeArgConstructor_FormatsMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);
        assertEquals("Policy not found with id: '42'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(42L, ex.getFieldValue());
    }

    @Test
    public void singleArgConstructor_UsesDefaults() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Custom message");
        assertEquals("Custom message", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }
}
