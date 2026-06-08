package com.kemper.insurance.model.dto;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ApiResponseDTOTest {

    @Test
    public void successWithData_SetsFieldsCorrectly() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("Hello");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("Hello", response.getData());
        assertNotNull(response.getTimestamp());
        assertNull(response.getErrors());
        assertNull(response.getStatusCode());
    }

    @Test
    public void successWithMessageAndData_SetsFieldsCorrectly() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Created", 42);

        assertTrue(response.isSuccess());
        assertEquals("Created", response.getMessage());
        assertEquals(Integer.valueOf(42), response.getData());
    }

    @Test
    public void errorWithMessage_SetsFieldsCorrectly() {
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Something went wrong");

        assertFalse(response.isSuccess());
        assertEquals("Something went wrong", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    public void errorWithMessageAndErrors_SetsFieldsCorrectly() {
        List<String> errors = Arrays.asList("Error 1", "Error 2");
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(2, response.getErrors().size());
        assertEquals("Error 1", response.getErrors().get(0));
    }

    @Test
    public void errorWithMessageAndStatusCode_SetsFieldsCorrectly() {
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Not Found", 404);

        assertFalse(response.isSuccess());
        assertEquals("Not Found", response.getMessage());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
    }

    @Test
    public void defaultConstructor_SetsTimestamp() {
        ApiResponseDTO<Void> response = new ApiResponseDTO<>();

        assertNotNull(response.getTimestamp());
    }

    @Test
    public void setters_WorkCorrectly() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("Test");
        response.setData("data");
        response.setTimestamp("2023-01-01T00:00:00");
        response.setErrors(Arrays.asList("err"));
        response.setStatusCode(200);

        assertTrue(response.isSuccess());
        assertEquals("Test", response.getMessage());
        assertEquals("data", response.getData());
        assertEquals("2023-01-01T00:00:00", response.getTimestamp());
        assertEquals(1, response.getErrors().size());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
    }
}
