package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Unit tests for UnauthorizedException.
 *
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class UnauthorizedExceptionTest {

    @Test
    public void messageConstructor_PreservesMessage() {
        UnauthorizedException ex = new UnauthorizedException("Token missing");
        assertEquals("Token missing", ex.getMessage());
    }

    @Test
    public void actionResourceConstructor_BuildsFormattedMessage() {
        UnauthorizedException ex = new UnauthorizedException("DELETE", "Policy");
        assertEquals("Not authorised to perform 'DELETE' on 'Policy'", ex.getMessage());
    }

    @Test
    public void isMappedToForbidden() {
        ResponseStatus annotation = UnauthorizedException.class.getAnnotation(ResponseStatus.class);
        assertNotNull(annotation);
        assertEquals(HttpStatus.FORBIDDEN, annotation.value());
    }
}
