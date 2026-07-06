package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link GlobalExceptionHandler}.
 *
 * Invokes the handler methods directly (no Spring context) and asserts the
 * resulting status codes and {@link ApiResponseDTO} bodies.
 *
 * LEGACY: JUnit 4 + Mockito. Migration: JUnit 5 (Jupiter).
 */
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @Before
    public void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
        when(webRequest.getDescription(false)).thenReturn("uri=/api/test");
    }

    @Test
    public void handleResourceNotFound_Returns404WithMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 99L);

        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleResourceNotFound(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertEquals(Integer.valueOf(404), response.getBody().getStatusCode());
    }

    @Test
    public void handleUnauthorized_Returns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new AccessDeniedException("nope"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    public void handleBadCredentials_Returns401WithGenericMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleBadCredentials(new BadCredentialsException("bad"), webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password", response.getBody().getMessage());
    }

    @Test
    public void handleValidationErrors_Returns400WithFieldErrors() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(
            new FieldError("obj", "email", "Email is required"),
            new FieldError("obj", "password", "Password is required")
        ));
        MethodArgumentNotValidException ex =
            new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation failed", response.getBody().getMessage());
        assertEquals(2, response.getBody().getErrors().size());
    }

    @Test
    public void handleMessageNotReadable_Returns400() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleMessageNotReadable(new HttpMessageNotReadableException("bad json"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Malformed request body", response.getBody().getMessage());
    }

    @Test
    public void handleIllegalArgument_Returns400WithMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleIllegalArgument(new IllegalArgumentException("bad enum"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("bad enum", response.getBody().getMessage());
    }

    @Test
    public void handleGenericException_Returns500WithSanitisedMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleGenericException(new RuntimeException("boom"), webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        // Internal exception message is never leaked to the client
        assertFalse(response.getBody().getMessage().contains("boom"));
    }
}
