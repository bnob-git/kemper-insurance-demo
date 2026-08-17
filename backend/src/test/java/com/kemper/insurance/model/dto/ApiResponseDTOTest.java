package com.kemper.insurance.model.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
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
 * Unit tests for the ApiResponseDTO wrapper: factory methods, null-field
 * omission during serialisation, and timestamp population.
 */
public class ApiResponseDTOTest {

    @Test
    public void testSuccessWithDataUsesDefaultMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("payload");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("payload", response.getData());
        assertNull(response.getErrors());
        assertNull(response.getStatusCode());
    }

    @Test
    public void testSuccessWithCustomMessage() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Created", 7);

        assertTrue(response.isSuccess());
        assertEquals("Created", response.getMessage());
        assertEquals(Integer.valueOf(7), response.getData());
    }

    @Test
    public void testSuccessAllowsNullData() {
        ApiResponseDTO<Void> response = ApiResponseDTO.success("Logged out successfully", null);

        assertTrue(response.isSuccess());
        assertNull(response.getData());
    }

    @Test
    public void testErrorWithMessageOnly() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Not authenticated");

        assertFalse(response.isSuccess());
        assertEquals("Not authenticated", response.getMessage());
        assertNull(response.getData());
        assertNull(response.getErrors());
        assertNull(response.getStatusCode());
    }

    @Test
    public void testErrorWithErrorList() {
        List<String> errors = Arrays.asList("Email is required", "Role is required");
        ApiResponseDTO<String> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals(2, response.getErrors().size());
        assertEquals("Email is required", response.getErrors().get(0));
        assertNull(response.getStatusCode());
    }

    @Test
    public void testErrorWithStatusCode() {
        ApiResponseDTO<String> response = ApiResponseDTO.error("Access denied", 403);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(403), response.getStatusCode());
        assertNull(response.getErrors());
    }

    @Test
    public void testTimestampIsPopulatedAndParseable() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("data");

        assertNotNull(response.getTimestamp());
        LocalDateTime parsed = LocalDateTime.parse(response.getTimestamp(),
                                                   DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertNotNull(parsed);
    }

    @Test
    public void testSettersOverrideFactoryValues() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("data");
        response.setSuccess(false);
        response.setMessage("changed");
        response.setData("other");
        response.setErrors(Arrays.asList("boom"));
        response.setStatusCode(500);
        response.setTimestamp("2024-01-01T00:00:00");

        assertFalse(response.isSuccess());
        assertEquals("changed", response.getMessage());
        assertEquals("other", response.getData());
        assertEquals(1, response.getErrors().size());
        assertEquals(Integer.valueOf(500), response.getStatusCode());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
    }

    @Test
    public void testSerialisationOmitsNullFields() throws Exception {
        String json = new ObjectMapper().writeValueAsString(ApiResponseDTO.error("Bad request", 400));

        assertTrue(json.contains("\"success\":false"));
        assertTrue(json.contains("\"statusCode\":400"));
        assertFalse(json.contains("\"data\""));
        assertFalse(json.contains("\"errors\""));
    }

    @Test
    public void testSerialisationIncludesData() throws Exception {
        String json = new ObjectMapper().writeValueAsString(ApiResponseDTO.success("Created", "abc"));

        assertTrue(json.contains("\"data\":\"abc\""));
        assertTrue(json.contains("\"message\":\"Created\""));
    }
}
