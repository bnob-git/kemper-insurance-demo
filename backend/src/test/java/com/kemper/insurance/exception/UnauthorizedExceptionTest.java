package com.kemper.insurance.exception;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link UnauthorizedException}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class UnauthorizedExceptionTest {

    @Test
    public void messageConstructor_PreservesMessage() {
        UnauthorizedException ex = new UnauthorizedException("nope");
        assertEquals("nope", ex.getMessage());
    }

    @Test
    public void actionResourceConstructor_BuildsFormattedMessage() {
        UnauthorizedException ex = new UnauthorizedException("DELETE", "Policy");
        assertEquals("Not authorised to perform 'DELETE' on 'Policy'", ex.getMessage());
    }
}
