package com.kemper.insurance.model.dto;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ApiResponseDTOTest {

    @Test
    public void success_WithData_CreatesSuccessResponse() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("hello");

        assertTrue(response.isSuccess());
        assertEquals("hello", response.getData());
        assertEquals("Success", response.getMessage());
        assertNull(response.getErrors());
    }

    @Test
    public void success_WithMessageAndData_CreatesSuccessResponse() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Found it", 42);

        assertTrue(response.isSuccess());
        assertEquals("Found it", response.getMessage());
        assertEquals(Integer.valueOf(42), response.getData());
    }

    @Test
    public void error_WithMessage_CreatesErrorResponse() {
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Something failed");

        assertFalse(response.isSuccess());
        assertEquals("Something failed", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    public void error_WithMessageAndErrors_CreatesErrorResponseWithErrors() {
        List<String> errors = Arrays.asList("email is required", "name is required");
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertNotNull(response.getErrors());
        assertEquals(2, response.getErrors().size());
    }

    @Test
    public void success_NullData_CreatesSuccessWithNullData() {
        ApiResponseDTO<Void> response = ApiResponseDTO.success("OK", null);

        assertTrue(response.isSuccess());
        assertNull(response.getData());
    }
}
