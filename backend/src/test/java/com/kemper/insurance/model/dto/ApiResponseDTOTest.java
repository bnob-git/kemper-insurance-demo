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
 * Unit tests for {@link ApiResponseDTO}.
 *
 * Covers factory methods, getters/setters, and the auto-populated timestamp.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ApiResponseDTOTest {

    // --------------------------------------------------------
    // success factories
    // --------------------------------------------------------

    @Test
    public void success_WithData_BuildsSuccessResponseWithDefaultMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("hello");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("hello",   response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void success_WithMessageAndData_OverridesDefaultMessage() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Created", 7);

        assertTrue(response.isSuccess());
        assertEquals("Created", response.getMessage());
        assertEquals(Integer.valueOf(7), response.getData());
    }

    @Test
    public void success_WithNullData_StillSucceeds() {
        ApiResponseDTO<Void> response = ApiResponseDTO.success("Logged out", null);

        assertTrue(response.isSuccess());
        assertNull(response.getData());
    }

    // --------------------------------------------------------
    // error factories
    // --------------------------------------------------------

    @Test
    public void error_WithMessageOnly_BuildsErrorResponse() {
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Boom");

        assertFalse(response.isSuccess());
        assertEquals("Boom", response.getMessage());
        assertNull(response.getData());
        assertNull(response.getErrors());
        assertNull(response.getStatusCode());
        assertNotNull(response.getTimestamp());
    }

    @Test
    public void error_WithErrorList_AttachesErrors() {
        List<String> errors = Arrays.asList("e1", "e2");

        ApiResponseDTO<Void> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(errors, response.getErrors());
    }

    @Test
    public void error_WithStatusCode_AttachesStatusCode() {
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Not found", 404);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(404), response.getStatusCode());
    }

    // --------------------------------------------------------
    // Default constructor + setters
    // --------------------------------------------------------

    @Test
    public void defaultConstructor_SetsTimestamp() {
        ApiResponseDTO<Void> response = new ApiResponseDTO<>();
        assertNotNull(response.getTimestamp());
        // ISO LOCAL_DATE_TIME starts with year
        assertTrue(response.getTimestamp().matches("^\\d{4}-\\d{2}-\\d{2}T.*"));
    }

    @Test
    public void settersAndGetters_RoundTripValues() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("ok");
        response.setData("payload");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setErrors(Arrays.asList("a"));
        response.setStatusCode(200);

        assertTrue(response.isSuccess());
        assertEquals("ok", response.getMessage());
        assertEquals("payload", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(Arrays.asList("a"), response.getErrors());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
    }
}
