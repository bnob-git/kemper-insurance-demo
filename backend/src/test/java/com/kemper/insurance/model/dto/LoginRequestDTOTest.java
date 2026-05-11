package com.kemper.insurance.model.dto;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link LoginRequestDTO}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class LoginRequestDTOTest {

    @Test
    public void defaultConstructor_LeavesFieldsNull() {
        LoginRequestDTO dto = new LoginRequestDTO();
        assertNull(dto.getEmail());
        assertNull(dto.getPassword());
    }

    @Test
    public void allArgsConstructor_AssignsFields() {
        LoginRequestDTO dto = new LoginRequestDTO("john@kemper.com", "Password1");
        assertEquals("john@kemper.com", dto.getEmail());
        assertEquals("Password1",       dto.getPassword());
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("test@kemper.com");
        dto.setPassword("Secret123");
        assertEquals("test@kemper.com", dto.getEmail());
        assertEquals("Secret123",       dto.getPassword());
    }

    @Test
    public void toString_IncludesEmailButOmitsPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("john@kemper.com", "SuperSecret123");
        String result = dto.toString();
        assertTrue(result.contains("john@kemper.com"));
        assertFalse("toString must NOT leak the password",
            result.contains("SuperSecret123"));
    }
}
