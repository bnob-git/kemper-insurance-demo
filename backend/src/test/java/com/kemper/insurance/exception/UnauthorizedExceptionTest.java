package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class UnauthorizedExceptionTest {

    @Test
    public void constructor_WithMessage_SetsMessage() {
        UnauthorizedException ex = new UnauthorizedException("Access denied");

        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    public void constructor_WithActionAndResource_FormatsMessage() {
        UnauthorizedException ex = new UnauthorizedException("delete", "Policy");

        assertEquals("Not authorised to perform 'delete' on 'Policy'", ex.getMessage());
    }
}
