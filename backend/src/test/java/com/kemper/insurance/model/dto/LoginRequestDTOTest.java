package com.kemper.insurance.model.dto;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

public class LoginRequestDTOTest {

    @Test
    public void defaultConstructor_CreatesEmptyInstance() {
        LoginRequestDTO dto = new LoginRequestDTO();

        assertNull(dto.getEmail());
        assertNull(dto.getPassword());
    }

    @Test
    public void parameterizedConstructor_SetsFields() {
        LoginRequestDTO dto = new LoginRequestDTO("user@test.com", "password123");

        assertEquals("user@test.com", dto.getEmail());
        assertEquals("password123", dto.getPassword());
    }

    @Test
    public void settersAndGetters_WorkCorrectly() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("user@test.com");
        dto.setPassword("secret");

        assertEquals("user@test.com", dto.getEmail());
        assertEquals("secret", dto.getPassword());
    }

    @Test
    public void toString_NeverIncludesPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("user@test.com", "supersecret");

        String result = dto.toString();

        assertFalse(result.contains("supersecret"));
        assertEquals("LoginRequestDTO{email='user@test.com'}", result);
    }
}
