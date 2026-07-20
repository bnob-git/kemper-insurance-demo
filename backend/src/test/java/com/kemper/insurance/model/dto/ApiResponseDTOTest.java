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
 * Unit tests for {@link ApiResponseDTO} factory methods and accessors.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class ApiResponseDTOTest {

    @Test
    public void success_WithData_SetsSuccessTrueAndDefaultMessage() {
        ApiResponseDTO<String> response = ApiResponseDTO.success("payload");

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals("payload", response.getData());
        assertNotNull(response.getTimestamp());
        assertNull(response.getErrors());
    }

    @Test
    public void success_WithCustomMessage_PreservesMessage() {
        ApiResponseDTO<Integer> response = ApiResponseDTO.success("Created", 42);

        assertTrue(response.isSuccess());
        assertEquals("Created", response.getMessage());
        assertEquals(Integer.valueOf(42), response.getData());
    }

    @Test
    public void error_WithMessage_SetsSuccessFalse() {
        ApiResponseDTO<Void> response = ApiResponseDTO.error("not found");

        assertFalse(response.isSuccess());
        assertEquals("not found", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    public void error_WithErrorsList_PopulatesErrors() {
        List<String> errors = Arrays.asList("field1 bad", "field2 bad");
        ApiResponseDTO<Void> response = ApiResponseDTO.error("Validation failed", errors);

        assertFalse(response.isSuccess());
        assertEquals("Validation failed", response.getMessage());
        assertEquals(2, response.getErrors().size());
    }

    @Test
    public void error_WithStatusCode_PopulatesStatusCode() {
        ApiResponseDTO<Void> response = ApiResponseDTO.error("bad request", 400);

        assertFalse(response.isSuccess());
        assertEquals(Integer.valueOf(400), response.getStatusCode());
    }

    @Test
    public void setters_MutateState() {
        ApiResponseDTO<String> response = new ApiResponseDTO<>();
        response.setSuccess(true);
        response.setMessage("m");
        response.setData("d");
        response.setTimestamp("2024-01-01T00:00:00");
        response.setErrors(Arrays.asList("e"));
        response.setStatusCode(200);

        assertTrue(response.isSuccess());
        assertEquals("m", response.getMessage());
        assertEquals("d", response.getData());
        assertEquals("2024-01-01T00:00:00", response.getTimestamp());
        assertEquals(1, response.getErrors().size());
        assertEquals(Integer.valueOf(200), response.getStatusCode());
    }
}
