package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ResourceNotFoundException}.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class ResourceNotFoundExceptionTest {

    @Test
    public void detailedConstructor_FormatsMessageAndStoresFields() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException("Policy", "id", 99L);

        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(99L, ex.getFieldValue());
        assertTrue(ex.getMessage().contains("Policy"));
        assertTrue(ex.getMessage().contains("id"));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    public void messageConstructor_UsesDefaults() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Custom message");

        assertEquals("Custom message", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }

    @Test
    public void isRuntimeException() {
        assertTrue(new ResourceNotFoundException("x") instanceof RuntimeException);
    }
}
