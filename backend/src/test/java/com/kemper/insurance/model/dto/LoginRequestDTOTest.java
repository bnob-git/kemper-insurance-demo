package com.kemper.insurance.model.dto;

import org.junit.Test;

import javax.validation.Validation;
import javax.validation.Validator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for LoginRequestDTO.
 */
public class LoginRequestDTOTest {

    private static final Validator VALIDATOR =
        Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    public void constructor_SetsEmailAndPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("agent@kemper.com", "Str0ngPass");

        assertEquals("agent@kemper.com", dto.getEmail());
        assertEquals("Str0ngPass", dto.getPassword());
    }

    @Test
    public void setters_UpdateFields() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("agent@kemper.com");
        dto.setPassword("Str0ngPass");

        assertEquals("agent@kemper.com", dto.getEmail());
        assertEquals("Str0ngPass", dto.getPassword());
    }

    @Test
    public void toString_DoesNotLeakPassword() {
        String rendered = new LoginRequestDTO("agent@kemper.com", "Str0ngPass").toString();

        assertTrue(rendered.contains("agent@kemper.com"));
        assertFalse(rendered.contains("Str0ngPass"));
    }

    @Test
    public void validation_WithValidRequest_ProducesNoViolations() {
        assertTrue(VALIDATOR.validate(new LoginRequestDTO("agent@kemper.com", "Str0ngPass")).isEmpty());
    }

    @Test
    public void validation_WithInvalidEmail_ProducesViolation() {
        assertTrue(hasViolationOn(new LoginRequestDTO("not-an-email", "Str0ngPass"), "email"));
    }

    @Test
    public void validation_WithBlankPassword_ProducesViolation() {
        assertTrue(hasViolationOn(new LoginRequestDTO("agent@kemper.com", "  "), "password"));
    }

    @Test
    public void validation_WithNullFields_ProducesViolations() {
        LoginRequestDTO dto = new LoginRequestDTO();

        assertEquals(2, VALIDATOR.validate(dto).size());
    }

    private boolean hasViolationOn(LoginRequestDTO dto, String property) {
        return VALIDATOR.validate(dto).stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }
}
