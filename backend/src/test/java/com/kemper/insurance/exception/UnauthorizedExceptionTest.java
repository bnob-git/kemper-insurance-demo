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

        assertTrue(ex.getMessage().contains("delete"));
        assertTrue(ex.getMessage().contains("Policy"));
    }
}
