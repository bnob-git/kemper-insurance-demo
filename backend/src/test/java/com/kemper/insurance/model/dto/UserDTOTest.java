package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for UserDTO — mapping from entity and JSR-303 bean validation.
 *
 * LEGACY: javax.validation (Bean Validation 2.0) + JUnit 4.
 * Migration: jakarta.validation (Spring Boot 3.x) + JUnit 5.
 */
public class UserDTOTest {

    private static Validator validator;

    @BeforeClass
    public static void initValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private User buildUser() {
        User user = new User();
        user.setId(7L);
        user.setEmail("j.martinez@kemper.com");
        user.setPasswordHash("$2a$10$hashedpassword");
        user.setFirstName("Jose");
        user.setLastName("Martinez");
        user.setAgentCode("AG-1042");
        user.setRole(User.Role.AGENT);
        user.setActive(true);
        user.setLastLogin(LocalDateTime.of(2024, 3, 9, 8, 0));
        user.setCreatedAt(LocalDateTime.of(2023, 1, 1, 8, 0));
        user.setUpdatedAt(LocalDateTime.of(2024, 3, 1, 8, 0));
        return user;
    }

    private UserDTO buildValidDTO() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.agent@kemper.com");
        dto.setPassword("Password1");
        dto.setFirstName("New");
        dto.setLastName("Agent");
        dto.setRole(User.Role.AGENT);
        return dto;
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_CopiesAllExposedFields() {
        User user = buildUser();

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(Long.valueOf(7L), dto.getId());
        assertEquals("j.martinez@kemper.com", dto.getEmail());
        assertEquals("Jose", dto.getFirstName());
        assertEquals("Martinez", dto.getLastName());
        assertEquals("AG-1042", dto.getAgentCode());
        assertEquals(User.Role.AGENT, dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(user.getLastLogin(), dto.getLastLogin());
        assertEquals(user.getCreatedAt(), dto.getCreatedAt());
        assertEquals(user.getUpdatedAt(), dto.getUpdatedAt());
    }

    @Test
    public void fromEntity_NeverExposesPassword() {
        UserDTO dto = UserDTO.fromEntity(buildUser());

        assertNull("password hash must never leak into the DTO", dto.getPassword());
    }

    @Test
    public void fromEntity_WithCustomerWithoutAgentCode_LeavesAgentCodeNull() {
        User user = buildUser();
        user.setAgentCode(null);
        user.setRole(User.Role.CUSTOMER);
        user.setActive(false);

        UserDTO dto = UserDTO.fromEntity(user);

        assertNull(dto.getAgentCode());
        assertEquals(User.Role.CUSTOMER, dto.getRole());
        assertEquals(false, dto.isActive());
    }

    // --------------------------------------------------------
    // getFullName
    // --------------------------------------------------------

    @Test
    public void getFullName_JoinsFirstAndLastName() {
        UserDTO dto = buildValidDTO();

        assertEquals("New Agent", dto.getFullName());
    }

    // --------------------------------------------------------
    // Bean validation
    // --------------------------------------------------------

    @Test
    public void validation_WithValidDTO_ProducesNoViolations() {
        Set<ConstraintViolation<UserDTO>> violations = validator.validate(buildValidDTO());

        assertTrue(violations.isEmpty());
    }

    @Test
    public void validation_WithBlankEmail_ProducesViolation() {
        UserDTO dto = buildValidDTO();
        dto.setEmail("");

        assertTrue(hasViolationOn(validator.validate(dto), "email"));
    }

    @Test
    public void validation_WithMalformedEmail_ProducesViolation() {
        UserDTO dto = buildValidDTO();
        dto.setEmail("not-an-email");

        assertTrue(hasViolationOn(validator.validate(dto), "email"));
    }

    @Test
    public void validation_WithShortPassword_ProducesViolation() {
        UserDTO dto = buildValidDTO();
        dto.setPassword("Pass1");

        assertTrue(hasViolationOn(validator.validate(dto), "password"));
    }

    @Test
    public void validation_WithNullPassword_IsAllowedForUpdates() {
        UserDTO dto = buildValidDTO();
        dto.setPassword(null);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    public void validation_WithMissingNames_ProducesViolations() {
        UserDTO dto = buildValidDTO();
        dto.setFirstName("  ");
        dto.setLastName(null);

        Set<ConstraintViolation<UserDTO>> violations = validator.validate(dto);

        assertTrue(hasViolationOn(violations, "firstName"));
        assertTrue(hasViolationOn(violations, "lastName"));
    }

    @Test
    public void validation_WithNullRole_ProducesViolation() {
        UserDTO dto = buildValidDTO();
        dto.setRole(null);

        assertTrue(hasViolationOn(validator.validate(dto), "role"));
    }

    private boolean hasViolationOn(Set<ConstraintViolation<UserDTO>> violations, String property) {
        return violations.stream()
            .anyMatch(v -> property.equals(v.getPropertyPath().toString()));
    }
}
