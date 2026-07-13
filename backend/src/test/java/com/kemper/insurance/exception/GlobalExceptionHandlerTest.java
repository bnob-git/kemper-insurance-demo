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
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link GlobalExceptionHandler}.
 *
 * Exercises every @ExceptionHandler method directly (without MockMvc) and
 * verifies the HTTP status, body shape, and error message.
 *
 * LEGACY: JUnit 4 patterns.
 */
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest request;

    @Before
    public void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/test");
    }

    // --------------------------------------------------------
    // handleResourceNotFound
    // --------------------------------------------------------

    @Test
    public void handleResourceNotFound_Returns404WithMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 1L);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleResourceNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiResponseDTO<?> body = response.getBody();
        assertNotNull(body);
        assertFalse(body.isSuccess());
        assertTrue(body.getMessage().contains("Policy"));
        assertEquals(Integer.valueOf(404), body.getStatusCode());
    }

    // --------------------------------------------------------
    // handleUnauthorized (covers both UnauthorizedException and AccessDeniedException)
    // --------------------------------------------------------

    @Test
    public void handleUnauthorized_WithUnauthorizedException_Returns403() {
        UnauthorizedException ex = new UnauthorizedException("delete", "policy");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleUnauthorized(ex, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertTrue(response.getBody().getMessage().toLowerCase().contains("access denied"));
        assertEquals(Integer.valueOf(403), response.getBody().getStatusCode());
    }

    @Test
    public void handleUnauthorized_WithAccessDeniedException_Returns403() {
        AccessDeniedException ex = new AccessDeniedException("Nope");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleUnauthorized(ex, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Nope"));
    }

    // --------------------------------------------------------
    // handleBadCredentials
    // --------------------------------------------------------

    @Test
    public void handleBadCredentials_Returns401WithGenericMessage() {
        BadCredentialsException ex = new BadCredentialsException("Bad creds details");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleBadCredentials(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        // Should not leak internal message — returns a generic message
        assertEquals("Invalid email or password", response.getBody().getMessage());
        assertEquals(Integer.valueOf(401), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // handleValidationErrors
    // --------------------------------------------------------

    @Test
    public void handleValidationErrors_CollectsFieldErrorMessages() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError firstError = new FieldError("dto", "email", "Email is required");
        FieldError secondError = new FieldError("dto", "password", "Password is required");
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(firstError, secondError));

        MethodArgumentNotValidException ex =
            new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiResponseDTO<?> body = response.getBody();
        assertFalse(body.isSuccess());
        assertEquals("Validation failed", body.getMessage());
        assertNotNull(body.getErrors());
        assertEquals(2, body.getErrors().size());
        assertTrue(body.getErrors().contains("Email is required"));
        assertTrue(body.getErrors().contains("Password is required"));
    }

    // --------------------------------------------------------
    // handleMessageNotReadable
    // --------------------------------------------------------

    @Test
    public void handleMessageNotReadable_Returns400() {
        HttpMessageNotReadableException ex =
            new HttpMessageNotReadableException("bad JSON");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleMessageNotReadable(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Malformed request body", response.getBody().getMessage());
        assertEquals(Integer.valueOf(400), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // handleIllegalArgument
    // --------------------------------------------------------

    @Test
    public void handleIllegalArgument_Returns400WithMessage() {
        IllegalArgumentException ex = new IllegalArgumentException("Bad input");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleIllegalArgument(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad input", response.getBody().getMessage());
        assertEquals(Integer.valueOf(400), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // handleGenericException
    // --------------------------------------------------------

    @Test
    public void handleGenericException_Returns500WithSanitisedMessage() {
        Exception ex = new RuntimeException("Internal NPE leak");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleGenericException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ApiResponseDTO<?> body = response.getBody();
        assertFalse(body.isSuccess());
        // Should not leak internal exception text
        assertFalse(body.getMessage().contains("NPE"));
        assertTrue(body.getMessage().toLowerCase().contains("internal error"));
        assertEquals(Integer.valueOf(500), body.getStatusCode());
    }
}
