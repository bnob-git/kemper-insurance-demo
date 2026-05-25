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
    public void success_WithData_SetsFieldsCorrectly() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("hello");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("hello", response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void success_WithMessageAndData_SetsFieldsCorrectly() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Count retrieved", 42);

        assertTrue(response.isSuccess());
        assertEquals("Count retrieved", response.getMessage());
        assertEquals(Integer.valueOf(42), response.getData());
    }

    @Test
    public void error_WithMessage_SetsFieldsCorrectly() {
        ApiResponseDTO<Object> response = ApiResponseDTO.error("Something failed");

        assertFalse(response.isSuccess());
        assertEquals("Something failed", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    public void error_WithMessageAndErrors_SetsErrorsList() {
        List<String> errors = Arrays.asList("Field A invalid", "Field B required");
        ApiResponseDTO<Object> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(2, response.getErrors().size());
    }

    @Test
    public void error_WithMessageAndStatusCode_SetsStatusCode() {
        ApiResponseDTO<Object> response = ApiResponseDTO.error("Not Found", 404);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
    }

    @Test
    public void defaultConstructor_SetsTimestamp() {
        ApiResponseDTO<Object> response = new ApiResponseDTO<>();

        assertNotNull(response.getTimestamp());
    }

    @Test
    public void settersAndGetters_Work() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("test");
        response.setData("value");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setStatusCode(200);

        assertTrue(response.isSuccess());
        assertEquals("test", response.getMessage());
        assertEquals("value", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
    }
}
