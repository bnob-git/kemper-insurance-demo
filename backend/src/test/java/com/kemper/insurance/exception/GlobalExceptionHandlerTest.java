package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for GlobalExceptionHandler.
 */
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @Before
    public void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
    }

    // --------------------------------------------------------
    // handleResourceNotFound
    // --------------------------------------------------------

    @Test
    public void handleResourceNotFound_Returns404WithMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleResourceNotFound(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertNotNull(response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // handleUnauthorized - UnauthorizedException
    // --------------------------------------------------------

    @Test
    public void handleUnauthorized_WithUnauthorizedException_Returns403() {
        UnauthorizedException ex = new UnauthorizedException("Access denied");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleUnauthorized(ex, webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    // --------------------------------------------------------
    // handleUnauthorized - AccessDeniedException
    // --------------------------------------------------------

    @Test
    public void handleUnauthorized_WithAccessDeniedException_Returns403() {
        AccessDeniedException ex = new AccessDeniedException("Forbidden");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleUnauthorized(ex, webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    // --------------------------------------------------------
    // handleBadCredentials
    // --------------------------------------------------------

    @Test
    public void handleBadCredentials_Returns401() {
        BadCredentialsException ex = new BadCredentialsException("Bad credentials");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleBadCredentials(ex, webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Invalid email or password", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // handleValidationErrors
    // --------------------------------------------------------

    @Test
    public void handleValidationErrors_Returns400WithFieldErrors() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "object");
        bindingResult.addError(new FieldError("object", "email", "Email is required"));
        bindingResult.addError(new FieldError("object", "password", "Password is required"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Validation failed", response.getBody().getMessage());
        assertNotNull(response.getBody().getErrors());
        assertEquals(2, response.getBody().getErrors().size());
    }

    // --------------------------------------------------------
    // handleMessageNotReadable
    // --------------------------------------------------------

    @Test
    public void handleMessageNotReadable_Returns400() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("Bad JSON");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleMessageNotReadable(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Malformed request body", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // handleIllegalArgument
    // --------------------------------------------------------

    @Test
    public void handleIllegalArgument_Returns400WithMessage() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid status transition");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleIllegalArgument(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Invalid status transition", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // handleGenericException
    // --------------------------------------------------------

    @Test
    public void handleGenericException_Returns500WithGenericMessage() {
        Exception ex = new RuntimeException("Unexpected NPE");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleGenericException(ex, webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        // Should not expose internal error message
        assertNotNull(response.getBody().getMessage());
    }
}
