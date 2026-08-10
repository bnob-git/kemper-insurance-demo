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
 * Unit tests for the ApiResponseDTO envelope factory methods.
 */
public class ApiResponseDTOTest {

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
    public void success_WithMessageAndData_KeepsBoth() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("Policy created", "KP-000001");

        assertTrue(response.isSuccess());
        assertEquals("Policy created", response.getMessage());
        assertEquals("KP-000001", response.getData());
    }

    @Test
    public void success_WithNullData_IsStillSuccessful() {
        ApiResponseDTO<Void> response = ApiResponseDTO.success("Logged out successfully", null);

        assertTrue(response.isSuccess());
        assertNull(response.getData());
    }

    @Test
    public void error_WithMessageOnly_HasNoDataOrStatusCode() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Not authenticated");

        assertFalse(response.isSuccess());
        assertEquals("Not authenticated", response.getMessage());
        assertNull(response.getData());
        assertNull(response.getStatusCode());
        assertNull(response.getErrors());
    }

    @Test
    public void error_WithErrorList_CarriesFieldErrors() {
        List<String> errors = Arrays.asList("Premium is required", "Deductible is required");

        ApiResponseDTO<String> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals(2, response.getErrors().size());
        assertNull(response.getStatusCode());
    }

    @Test
    public void error_WithStatusCode_CarriesStatusCode() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Not found", 404);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
        assertNull(response.getErrors());
    }

    @Test
    public void constructor_SetsIsoTimestamp() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();

        assertNotNull(response.getTimestamp());
        // Must be parseable as ISO_LOCAL_DATE_TIME
        LocalDateTime.parse(response.getTimestamp(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    @Test
    public void setters_OverrideAllFields() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("msg");
        response.setData("data");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setErrors(Arrays.asList("e1"));
        response.setStatusCode(200);

        assertTrue(response.isSuccess());
        assertEquals("msg", response.getMessage());
        assertEquals("data", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(1, response.getErrors().size());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
    }
}
