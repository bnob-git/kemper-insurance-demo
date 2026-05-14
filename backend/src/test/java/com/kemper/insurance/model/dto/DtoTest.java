package com.kemper.insurance.model.dto;

import com.kemper.insurance.model.entity.User;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.*;

public class DtoTest {

    @Test
    public void loginRequestDTO_defaultConstructor() {
        LoginRequestDTO dto = new LoginRequestDTO();
        assertNull(dto.getEmail());
        assertNull(dto.getPassword());
    }

    @Test
    public void loginRequestDTO_parameterizedConstructor() {
        LoginRequestDTO dto = new LoginRequestDTO("test@example.com", "password");
        assertEquals("test@example.com", dto.getEmail());
        assertEquals("password", dto.getPassword());
    }

    @Test
    public void loginRequestDTO_setters() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("user@example.com");
        dto.setPassword("secret");
        assertEquals("user@example.com", dto.getEmail());
        assertEquals("secret", dto.getPassword());
    }

    @Test
    public void loginRequestDTO_toStringDoesNotContainPassword() {
        LoginRequestDTO dto = new LoginRequestDTO("test@example.com", "secretPassword");
        String str = dto.toString();
        assertTrue(str.contains("test@example.com"));
        assertFalse(str.contains("secretPassword"));
    }

    @Test
    public void userDTO_fromEntity() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setAgentCode("AG-1042");
        user.setRole(User.Role.AGENT);
        user.setActive(true);
        user.setLastLogin(LocalDateTime.now());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        UserDTO dto = UserDTO.fromEntity(user);

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("test@example.com", dto.getEmail());
        assertEquals("John", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
        assertEquals("AG-1042", dto.getAgentCode());
        assertEquals(User.Role.AGENT, dto.getRole());
        assertTrue(dto.isActive());
        assertNotNull(dto.getLastLogin());
        assertNotNull(dto.getCreatedAt());
        assertNotNull(dto.getUpdatedAt());
    }

    @Test
    public void userDTO_getFullName() {
        UserDTO dto = new UserDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        assertEquals("John Doe", dto.getFullName());
    }

    @Test
    public void userDTO_settersGetters() {
        UserDTO dto = new UserDTO();
        dto.setId(1L);
        dto.setEmail("test@example.com");
        dto.setPassword("password");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setAgentCode("AG-0001");
        dto.setRole(User.Role.CUSTOMER);
        dto.setActive(false);
        dto.setLastLogin(LocalDateTime.now());
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());

        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("test@example.com", dto.getEmail());
        assertEquals("password", dto.getPassword());
        assertEquals("John", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
        assertEquals("AG-0001", dto.getAgentCode());
        assertEquals(User.Role.CUSTOMER, dto.getRole());
        assertFalse(dto.isActive());
    }

    @Test
    public void apiResponseDTO_successWithData() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("test data");
        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("test data", response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void apiResponseDTO_successWithMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("Custom message", "data");
        assertTrue(response.isSuccess());
        assertEquals("Custom message", response.getMessage());
        assertEquals("data", response.getData());
    }

    @Test
    public void apiResponseDTO_errorWithMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Something went wrong");
        assertFalse(response.isSuccess());
        assertEquals("Something went wrong", response.getMessage());
    }

    @Test
    public void apiResponseDTO_errorWithErrors() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Validation failed",
                List.of("Field1 is required", "Field2 is invalid"));
        assertFalse(response.isSuccess());
        assertEquals(2, response.getErrors().size());
    }

    @Test
    public void apiResponseDTO_errorWithStatusCode() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Not found", 404);
        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
    }

    @Test
    public void apiResponseDTO_settersGetters() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("msg");
        response.setData("data");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setErrors(List.of("err"));
        response.setStatusCode(200);

        assertTrue(response.isSuccess());
        assertEquals("msg", response.getMessage());
        assertEquals("data", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(1, response.getErrors().size());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
    }
}
