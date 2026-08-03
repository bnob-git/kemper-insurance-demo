package com.kemper.insurance.model.dto;

import org.junit.BeforeClass;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for LoginRequestDTO.
 *
 * LEGACY: javax.validation + JUnit 4.
 * Migration: jakarta.validation + JUnit 5; the DTO itself becomes a record.
 */
public class LoginRequestDTOTest {

    private static Validator validator;

    @BeforeClass
    public static void initValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // --------------------------------------------------------
    // Constructors / accessors
    // --------------------------------------------------------

    @Test
    public void noArgConstructor_LeavesFieldsNull() {
        LoginRequestDTO dto = new LoginRequestDTO();

        assertNull(dto.getEmail());
        assertNull(dto.getPassword());
    }

    @Test
    public void allArgConstructor_SetsFields() {
        LoginRequestDTO dto = new LoginRequestDTO("j.martinez@kemper.com", "Password1");

        assertEquals("j.martinez@kemper.com", dto.getEmail());
        assertEquals("Password1", dto.getPassword());
    }

    @Test
    public void setters_MutateFields() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("admin@kemper.com");
        dto.setPassword("Secret123");

        assertEquals("admin@kemper.com", dto.getEmail());
        assertEquals("Secret123", dto.getPassword());
    }

    // --------------------------------------------------------
    // toString must never leak credentials
    // --------------------------------------------------------

    @Test
    public void toString_OmitsPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("j.martinez@kemper.com", "Password1");

        String rendered = dto.toString();

        assertTrue(rendered.contains("j.martinez@kemper.com"));
        assertFalse("password must never be rendered", rendered.contains("Password1"));
    }

    // --------------------------------------------------------
    // Bean validation
    // --------------------------------------------------------

    @Test
    public void validation_WithValidCredentials_ProducesNoViolations() {
        assertTrue(validator.validate(new LoginRequestDTO("j.martinez@kemper.com", "Password1")).isEmpty());
    }

    @Test
    public void validation_WithBlankEmail_ProducesViolation() {
        assertTrue(hasViolationOn(validator.validate(new LoginRequestDTO("  ", "Password1")), "email"));
    }

    @Test
    public void validation_WithMalformedEmail_ProducesViolation() {
        assertTrue(hasViolationOn(validator.validate(new LoginRequestDTO("not-an-email", "Password1")), "email"));
    }

    @Test
    public void validation_WithBlankPassword_ProducesViolation() {
        assertTrue(hasViolationOn(validator.validate(new LoginRequestDTO("j.martinez@kemper.com", "")), "password"));
    }

    @Test
    public void validation_WithNullFields_ProducesViolationPerField() {
        Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(new LoginRequestDTO());

        assertTrue(hasViolationOn(violations, "email"));
        assertTrue(hasViolationOn(violations, "password"));
    }

    private boolean hasViolationOn(Set<ConstraintViolation<LoginRequestDTO>> violations, String property) {
        return violations.stream()
            .anyMatch(v -> property.equals(v.getPropertyPath().toString()));
    }
}
