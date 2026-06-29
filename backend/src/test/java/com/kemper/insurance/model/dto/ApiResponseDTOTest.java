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

    // --------------------------------------------------------
    // success(T data)
    // --------------------------------------------------------

    @Test
    public void success_WithData_SetsFieldsCorrectly() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("testData");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("testData", response.getData());
        assertNotNull(response.getTimestamp());
    }

    // --------------------------------------------------------
    // success(String message, T data)
    // --------------------------------------------------------

    @Test
    public void success_WithMessageAndData_SetsFieldsCorrectly() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Custom message", 42);

        assertTrue(response.isSuccess());
        assertEquals("Custom message", response.getMessage());
        assertEquals(Integer.valueOf(42), response.getData());
    }

    // --------------------------------------------------------
    // error(String message)
    // --------------------------------------------------------

    @Test
    public void error_WithMessage_SetsFieldsCorrectly() {
        ApiResponseDTO<Object> response = ApiResponseDTO.error("Something went wrong");

        assertFalse(response.isSuccess());
        assertEquals("Something went wrong", response.getMessage());
        assertNull(response.getData());
    }

    // --------------------------------------------------------
    // error(String message, List<String> errors)
    // --------------------------------------------------------

    @Test
    public void error_WithMessageAndErrors_SetsFieldsCorrectly() {
        List<String> errors = Arrays.asList("Field A required", "Field B invalid");
        ApiResponseDTO<Object> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(2, response.getErrors().size());
    }

    // --------------------------------------------------------
    // error(String message, int statusCode)
    // --------------------------------------------------------

    @Test
    public void error_WithMessageAndStatusCode_SetsFieldsCorrectly() {
        ApiResponseDTO<Object> response = ApiResponseDTO.error("Not found", 404);

        assertFalse(response.isSuccess());
        assertEquals("Not found", response.getMessage());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
    }

    // --------------------------------------------------------
    // Default constructor
    // --------------------------------------------------------

    @Test
    public void defaultConstructor_SetsTimestamp() {
        ApiResponseDTO<Object> response = new ApiResponseDTO<>();

        assertNotNull(response.getTimestamp());
    }

    // --------------------------------------------------------
    // Getters and setters
    // --------------------------------------------------------

    @Test
    public void settersAndGetters_WorkCorrectly() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("test");
        response.setData("data");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setErrors(Arrays.asList("err1"));
        response.setStatusCode(200);

        assertTrue(response.isSuccess());
        assertEquals("test", response.getMessage());
        assertEquals("data", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(1, response.getErrors().size());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
    }
}
