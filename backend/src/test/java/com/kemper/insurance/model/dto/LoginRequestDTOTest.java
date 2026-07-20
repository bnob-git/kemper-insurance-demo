package com.kemper.insurance.model.dto;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Unit tests for {@link LoginRequestDTO}.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class LoginRequestDTOTest {

    @Test
    public void allArgsConstructor_SetsFields() {
        LoginRequestDTO dto = new LoginRequestDTO("agent@kemper.com", "secret");
        assertEquals("agent@kemper.com", dto.getEmail());
        assertEquals("secret", dto.getPassword());
    }

    @Test
    public void settersAndGetters_RoundTrip() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("a@b.com");
        dto.setPassword("pw");
        assertEquals("a@b.com", dto.getEmail());
        assertEquals("pw", dto.getPassword());
    }

    @Test
    public void toString_NeverExposesPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("agent@kemper.com", "topsecret");
        String s = dto.toString();
        assertFalse(s.contains("topsecret"));
        assertEquals("LoginRequestDTO{email='agent@kemper.com'}", s);
    }
}
