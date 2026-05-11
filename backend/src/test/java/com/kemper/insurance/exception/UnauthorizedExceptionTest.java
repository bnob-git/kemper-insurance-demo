package com.kemper.insurance.exception;

import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link UnauthorizedException}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class UnauthorizedExceptionTest {

    @Test
    public void singleArgConstructor_PreservesMessage() {
        UnauthorizedException ex = new UnauthorizedException("You shall not pass");
        assertEquals("You shall not pass", ex.getMessage());
    }

    @Test
    public void actionResourceConstructor_FormatsMessage() {
        UnauthorizedException ex = new UnauthorizedException("delete", "policy");
        assertEquals("Not authorised to perform 'delete' on 'policy'", ex.getMessage());
    }

    @Test
    public void exception_IsRuntimeException() {
        assertTrue(new UnauthorizedException("x") instanceof RuntimeException);
    }

    @Test
    public void exception_IsAnnotatedWithForbidden() {
        ResponseStatus rs = UnauthorizedException.class.getAnnotation(ResponseStatus.class);
        assertNotNull(rs);
        assertEquals(HttpStatus.FORBIDDEN, rs.value());
    }
}
