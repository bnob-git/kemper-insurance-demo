package com.kemper.insurance.model.dto;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class LoginRequestDTOTest {

    @Test
    public void constructor_SetsFields() {
        LoginRequestDTO dto = new LoginRequestDTO("user@test.com", "secret");

        assertEquals("user@test.com", dto.getEmail());
        assertEquals("secret", dto.getPassword());
    }

    @Test
    public void defaultConstructor_FieldsAreNull() {
        LoginRequestDTO dto = new LoginRequestDTO();

        assertEquals(null, dto.getEmail());
        assertEquals(null, dto.getPassword());
    }

    @Test
    public void toString_DoesNotIncludePassword() {
        LoginRequestDTO dto = new LoginRequestDTO("user@test.com", "mySecret123");

        String str = dto.toString();
        assertFalse(str.contains("mySecret123"));
        assertFalse(str.contains("secret"));
    }

    @Test
    public void settersAndGetters_Work() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("a@b.com");
        dto.setPassword("pass");

        assertEquals("a@b.com", dto.getEmail());
        assertEquals("pass", dto.getPassword());
    }
}
