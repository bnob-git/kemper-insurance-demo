package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link ResourceNotFoundException}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ResourceNotFoundExceptionTest {

    @Test
    public void threeArgConstructor_BuildsFormattedMessageAndFields() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException("Policy", "id", 99L);

        assertEquals("Policy not found with id: '99'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(99L, ex.getFieldValue());
    }

    @Test
    public void messageConstructor_UsesDefaultsForFields() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException("Custom message");

        assertEquals("Custom message", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals("unknown", ex.getFieldValue());
    }
}
