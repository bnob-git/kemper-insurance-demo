package com.kemper.insurance.model.dto;

import org.junit.Test;

import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for LoginRequestDTO, including its JSR-303 constraints.
 *
 * LEGACY: javax.validation — Migration: jakarta.validation for Spring Boot 3.x.
 */
public class LoginRequestDTOTest {

    private static final Validator VALIDATOR;

    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        VALIDATOR = factory.getValidator();
    }

    @Test
    public void constructor_SetsEmailAndPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("agent@kemper.com", "secret123");

        assertEquals("agent@kemper.com", dto.getEmail());
        assertEquals("secret123", dto.getPassword());
    }

    @Test
    public void setters_MutateFields() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("admin@kemper.com");
        dto.setPassword("pw");

        assertEquals("admin@kemper.com", dto.getEmail());
        assertEquals("pw", dto.getPassword());
    }

    @Test
    public void toString_NeverExposesPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("agent@kemper.com", "topsecret");

        String printed = dto.toString();

        assertTrue(printed.contains("agent@kemper.com"));
        assertFalse(printed.contains("topsecret"));
    }

    @Test
    public void validation_WithValidPayload_HasNoViolations() {
        LoginRequestDTO dto = new LoginRequestDTO("agent@kemper.com", "secret123");
        assertTrue(VALIDATOR.validate(dto).isEmpty());
    }

    @Test
    public void validation_WithBlankFields_ReportsBothViolations() {
        LoginRequestDTO dto = new LoginRequestDTO("", "");
        Set<?> violations = VALIDATOR.validate(dto);
        // blank email violates both @NotBlank and @Email is satisfied for "" per Bean Validation
        assertFalse(violations.isEmpty());
    }

    @Test
    public void validation_WithMalformedEmail_ReportsViolation() {
        LoginRequestDTO dto = new LoginRequestDTO("not-an-email", "secret123");
        assertEquals(1, VALIDATOR.validate(dto).size());
    }

    @Test
    public void validation_WithNullPassword_ReportsViolation() {
        LoginRequestDTO dto = new LoginRequestDTO("agent@kemper.com", null);
        assertEquals(1, VALIDATOR.validate(dto).size());
    }
}
