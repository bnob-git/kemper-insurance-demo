package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link UnauthorizedException}.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class UnauthorizedExceptionTest {

    @Test
    public void messageConstructor_PreservesMessage() {
        UnauthorizedException ex = new UnauthorizedException("Access denied");
        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    public void actionResourceConstructor_FormatsMessage() {
        UnauthorizedException ex = new UnauthorizedException("delete", "Policy");
        assertTrue(ex.getMessage().contains("delete"));
        assertTrue(ex.getMessage().contains("Policy"));
    }

    @Test
    public void isRuntimeException() {
        assertTrue(new UnauthorizedException("x") instanceof RuntimeException);
    }
}
