package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class UnauthorizedExceptionTest {

    @Test
    public void constructor_WithMessage_SetsMessage() {
        UnauthorizedException ex = new UnauthorizedException("Not allowed");

        assertEquals("Not allowed", ex.getMessage());
    }

    @Test
    public void constructor_WithActionAndResource_FormatsMessage() {
        UnauthorizedException ex = new UnauthorizedException("delete", "Policy");

        assertEquals("Not authorised to perform 'delete' on 'Policy'", ex.getMessage());
    }

    @Test
    public void isRuntimeException() {
        UnauthorizedException ex = new UnauthorizedException("test");

        assertTrue(ex instanceof RuntimeException);
    }
}
