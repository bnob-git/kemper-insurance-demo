package com.kemper.insurance.model.dto;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ApiResponseDTO} factory methods and defaults.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class ApiResponseDTOTest {

    @Test
    public void success_WithData_SetsSuccessTrueAndDefaultMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("payload");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("payload", response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void success_WithCustomMessage_UsesProvidedMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("Created", "payload");

        assertTrue(response.isSuccess());
        assertEquals("Created", response.getMessage());
        assertEquals("payload", response.getData());
    }

    @Test
    public void error_WithMessage_SetsSuccessFalseAndNoData() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Something failed");

        assertFalse(response.isSuccess());
        assertEquals("Something failed", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    public void error_WithErrorList_PopulatesErrors() {
        List<String> errors = Arrays.asList("field a invalid", "field b required");
        ApiResponseDTO<String> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(2, response.getErrors().size());
    }

    @Test
    public void error_WithStatusCode_PopulatesStatusCode() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Not found", 404);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
    }

    @Test
    public void settersRoundTrip() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("m");
        response.setData("d");
        response.setStatusCode(200);
        response.setTimestamp("2024-01-01T00:00:00");

        assertTrue(response.isSuccess());
        assertEquals("m", response.getMessage());
        assertEquals("d", response.getData());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
    }
}
