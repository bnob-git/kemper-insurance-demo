package com.kemper.insurance.model.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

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
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class ApiResponseDTOTest {

    @Test
    public void success_WithDataOnly_SetsDefaultMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("payload");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("payload", response.getData());
        assertNotNull(response.getTimestamp());
        assertNull(response.getErrors());
        assertNull(response.getStatusCode());
    }

    @Test
    public void success_WithCustomMessage_SetsMessageAndData() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Policy created", 7);

        assertTrue(response.isSuccess());
        assertEquals("Policy created", response.getMessage());
        assertEquals(Integer.valueOf(7), response.getData());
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
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void error_WithErrorList_ExposesErrors() {
        List<String> errors = Arrays.asList("Email is required", "Password is required");

        ApiResponseDTO<String> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals(errors, response.getErrors());
    }

    @Test
    public void error_WithStatusCode_ExposesStatusCode() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Not found", 404);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
    }

    @Test
    public void setters_MutateAllFields() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("msg");
        response.setData("data");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setErrors(Arrays.asList("e1"));
        response.setStatusCode(201);

        assertTrue(response.isSuccess());
        assertEquals("msg", response.getMessage());
        assertEquals("data", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(1, response.getErrors().size());
        assertEquals(Integer.valueOf(201), response.getStatusCode());
    }

    @Test
    public void jsonSerialization_OmitsNullFields() throws Exception {
        String json = new ObjectMapper().writeValueAsString(ApiResponseDTO.success("x"));

        assertTrue(json.contains("\"success\":true"));
        assertFalse(json.contains("errors"));
        assertFalse(json.contains("statusCode"));
    }
}
