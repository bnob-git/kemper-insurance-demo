package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for UnauthorizedException.
 */
public class UnauthorizedExceptionTest {

    @Test
    public void constructor_WithMessage_KeepsMessageAsIs() {
        assertEquals("No access", new UnauthorizedException("No access").getMessage());
    }

    @Test
    public void constructor_WithActionAndResource_FormatsMessage() {
        UnauthorizedException ex = new UnauthorizedException("delete", "Policy");

        assertEquals("Not authorised to perform 'delete' on 'Policy'", ex.getMessage());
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
