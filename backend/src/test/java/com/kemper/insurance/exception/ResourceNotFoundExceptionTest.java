package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ResourceNotFoundException}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ResourceNotFoundExceptionTest {

    @Test
    public void threeArgConstructor_FormatsMessageWithResourceFieldAndValue() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException("Policy", "id", 42L);

        assertEquals("Policy not found with id: '42'", ex.getMessage());
        assertEquals("Policy", ex.getResourceName());
        assertEquals("id",     ex.getFieldName());
        assertEquals(42L,      ex.getFieldValue());
    }

    @Test
    public void threeArgConstructor_AcceptsStringFieldValue() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException("User", "email", "missing@example.com");

        assertEquals("User not found with email: 'missing@example.com'", ex.getMessage());
        assertEquals("User", ex.getResourceName());
        assertEquals("email", ex.getFieldName());
        assertEquals("missing@example.com", ex.getFieldValue());
    }

    @Test
    public void messageOnlyConstructor_UsesPassedMessageAndDefaultFields() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Something missing");

        assertEquals("Something missing", ex.getMessage());
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id",       ex.getFieldName());
        assertEquals("unknown",  ex.getFieldValue());
    }

    @Test
    public void exception_IsRuntimeException() {
        assertTrue(new ResourceNotFoundException("x") instanceof RuntimeException);
    }

    @Test
    public void exception_IsAnnotatedWithNotFound() {
        ResponseStatus rs = ResourceNotFoundException.class.getAnnotation(ResponseStatus.class);
        assertNotNull("Class should have @ResponseStatus", rs);
        assertEquals(HttpStatus.NOT_FOUND, rs.value());
    }
}
