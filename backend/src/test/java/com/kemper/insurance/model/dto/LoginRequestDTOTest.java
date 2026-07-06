package com.kemper.insurance.model.dto;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link LoginRequestDTO}.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class LoginRequestDTOTest {

    @Test
    public void constructor_SetsEmailAndPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("user@email.com", "secret");
        assertEquals("user@email.com", dto.getEmail());
        assertEquals("secret", dto.getPassword());
    }

    @Test
    public void settersRoundTrip() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("a@b.com");
        dto.setPassword("pw");
        assertEquals("a@b.com", dto.getEmail());
        assertEquals("pw", dto.getPassword());
    }

    @Test
    public void toString_NeverExposesPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("user@email.com", "super-secret");
        String s = dto.toString();
        assertTrue(s.contains("user@email.com"));
        assertFalse(s.contains("super-secret"));
    }
}
