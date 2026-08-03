package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for UnauthorizedException.
 *
 * LEGACY: JUnit 4.
 * Migration: JUnit 5; Spring Security 6.x AccessDeniedHandler for authorization failures.
 */
public class UnauthorizedExceptionTest {

    @Test
    public void messageConstructor_PreservesMessage() {
        UnauthorizedException ex = new UnauthorizedException("Token expired");

        assertEquals("Token expired", ex.getMessage());
    }

    @Test
    public void actionResourceConstructor_FormatsMessage() {
        UnauthorizedException ex = new UnauthorizedException("DELETE", "Policy KP-000001");

        assertEquals("Not authorised to perform 'DELETE' on 'Policy KP-000001'", ex.getMessage());
    }

    @Test
    public void exception_IsUnchecked() {
        assertTrue(RuntimeException.class.isAssignableFrom(UnauthorizedException.class));
    }

    @Test
    public void exception_IsAnnotatedWithForbiddenStatus() {
        ResponseStatus annotation = UnauthorizedException.class.getAnnotation(ResponseStatus.class);

        assertNotNull(annotation);
        assertEquals(HttpStatus.FORBIDDEN, annotation.value());
    }
}
