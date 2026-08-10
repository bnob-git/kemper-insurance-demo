package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for UserDTO mapping and bean validation constraints.
 */
public class UserDTOTest {

    private static final Validator VALIDATOR;

    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        VALIDATOR = factory.getValidator();
    }

    // --------------------------------------------------------
    // fromEntity
    // --------------------------------------------------------

    @Test
    public void fromEntity_CopiesAllExposedFields() {
        LocalDateTime now = LocalDateTime.now();
        User user = new User("j.martinez@kemper.com", "$2a$10$hash", "Jose", "Martinez", User.Role.AGENT);
        user.setId(1L);
        user.setAgentCode("AG-1042");
        user.setActive(true);
        user.setLastLogin(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("j.martinez@kemper.com", dto.getEmail());
        assertEquals("Jose", dto.getFirstName());
        assertEquals("Martinez", dto.getLastName());
        assertEquals("AG-1042", dto.getAgentCode());
        assertEquals(User.Role.AGENT, dto.getRole());
        assertTrue(dto.isActive());
        assertEquals(now, dto.getLastLogin());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }

    @Test
    public void fromEntity_NeverCopiesPasswordHash() {
        User user = new User("j.martinez@kemper.com", "$2a$10$hash", "Jose", "Martinez", User.Role.AGENT);

        assertNull(UserDTO.fromEntity(user).getPassword());
    }

    @Test
    public void getFullName_ConcatenatesFirstAndLastName() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("Sarah");
        dto.setLastName("Johnson");

        assertEquals("Sarah Johnson", dto.getFullName());
    }

    // --------------------------------------------------------
    // Bean validation
    // --------------------------------------------------------

    @Test
    public void validation_WithCompleteDTO_ProducesNoViolations() {
        assertTrue(VALIDATOR.validate(validDto()).isEmpty());
    }

    @Test
    public void validation_WithInvalidEmail_ProducesViolation() {
        UserDTO dto = validDto();
        dto.setEmail("not-an-email");

        assertTrue(hasViolationOn(dto, "email"));
    }

    @Test
    public void validation_WithBlankEmail_ProducesViolation() {
        UserDTO dto = validDto();
        dto.setEmail("  ");

        assertTrue(hasViolationOn(dto, "email"));
    }

    @Test
    public void validation_WithShortPassword_ProducesViolation() {
        UserDTO dto = validDto();
        dto.setPassword("short");

        assertTrue(hasViolationOn(dto, "password"));
    }

    @Test
    public void validation_WithNullPassword_IsAllowedForUpdates() {
        UserDTO dto = validDto();
        dto.setPassword(null);

        assertFalse(hasViolationOn(dto, "password"));
    }

    @Test
    public void validation_WithMissingRole_ProducesViolation() {
        UserDTO dto = validDto();
        dto.setRole(null);

        assertTrue(hasViolationOn(dto, "role"));
    }

    @Test
    public void validation_WithBlankNames_ProducesViolations() {
        UserDTO dto = validDto();
        dto.setFirstName("");
        dto.setLastName("");

        assertTrue(hasViolationOn(dto, "firstName"));
        assertTrue(hasViolationOn(dto, "lastName"));
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private UserDTO validDto() {
        UserDTO dto = new UserDTO();
        dto.setEmail("new.agent@kemper.com");
        dto.setPassword("Str0ngPass");
        dto.setFirstName("New");
        dto.setLastName("Agent");
        dto.setRole(User.Role.AGENT);
        return dto;
    }

    private boolean hasViolationOn(UserDTO dto, String property) {
        Set<ConstraintViolation<UserDTO>> violations = VALIDATOR.validate(dto);
        return violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }
}
