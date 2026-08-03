package com.kemper.insurance.model.dto;

import org.junit.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the ApiResponseDTO wrapper used by every REST endpoint.
 *
 * LEGACY: JUnit 4.
 * Migration: JUnit 5 + ProblemDetail-based error responses (see class javadoc of the DTO).
 */
public class ApiResponseDTOTest {

    // --------------------------------------------------------
    // success factories
    // --------------------------------------------------------

    @Test
    public void success_WithDataOnly_UsesDefaultMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("payload");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("payload", response.getData());
        assertNull(response.getErrors());
        assertNull(response.getStatusCode());
    }

    @Test
    public void success_WithMessageAndData_UsesProvidedMessage() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Policy created", 42);

        assertTrue(response.isSuccess());
        assertEquals("Policy created", response.getMessage());
        assertEquals(Integer.valueOf(42), response.getData());
    }

    @Test
    public void success_WithNullData_IsStillSuccessful() {
        ApiResponseDTO<Void> response = ApiResponseDTO.success("Logged out successfully", null);

        assertTrue(response.isSuccess());
        assertNull(response.getData());
    }

    // --------------------------------------------------------
    // error factories
    // --------------------------------------------------------

    @Test
    public void error_WithMessageOnly_SetsFailureAndNoData() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Not authenticated");

        assertFalse(response.isSuccess());
        assertEquals("Not authenticated", response.getMessage());
        assertNull(response.getData());
        assertNull(response.getErrors());
        assertNull(response.getStatusCode());
    }

    @Test
    public void error_WithFieldErrors_ExposesErrorList() {
        List<String> fieldErrors = Arrays.asList("Email is required", "Password is required");

        ApiResponseDTO<String> response = ApiResponseDTO.error("Validation failed", fieldErrors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(fieldErrors, response.getErrors());
        assertNull(response.getStatusCode());
    }

    @Test
    public void error_WithStatusCode_ExposesStatusCode() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Policy not found", 404);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
        assertNull(response.getErrors());
    }

    // --------------------------------------------------------
    // timestamp
    // --------------------------------------------------------

    @Test
    public void constructor_SetsIsoTimestamp() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();

        assertNotNull(response.getTimestamp());
        // Parses without throwing when it is a valid ISO local date-time
        LocalDateTime.parse(response.getTimestamp(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    @Test
    public void errorFactories_AlsoSetTimestamp() {
        assertNotNull(ApiResponseDTO.error("boom").getTimestamp());
        assertNotNull(ApiResponseDTO.error("boom", 500).getTimestamp());
        assertNotNull(ApiResponseDTO.error("boom", Arrays.asList("a")).getTimestamp());
    }

    // --------------------------------------------------------
    // setters
    // --------------------------------------------------------

    @Test
    public void setters_MutateAllFields() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        List<String> errors = Arrays.asList("error-1");

        response.setSuccess(true);
        response.setMessage("message");
        response.setData("data");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setErrors(errors);
        response.setStatusCode(201);

        assertTrue(response.isSuccess());
        assertEquals("message", response.getMessage());
        assertEquals("data", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(errors, response.getErrors());
        assertEquals(Integer.valueOf(201), response.getStatusCode());
    }
}
