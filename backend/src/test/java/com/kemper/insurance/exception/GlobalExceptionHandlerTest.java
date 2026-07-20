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
 * Each handler is invoked directly and its {@link ResponseEntity} inspected —
 * no MockMvc / servlet container required.
 *
 * LEGACY: JUnit 4 patterns.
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
    public void handleResourceNotFound_Returns404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 99L);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleResourceNotFound(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertEquals(ex.getMessage(), response.getBody().getMessage());
    }

    @Test
    public void handleUnauthorized_Returns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new UnauthorizedException("denied"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    public void handleUnauthorized_AlsoHandlesAccessDenied() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new AccessDeniedException("no access"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    public void handleBadCredentials_Returns401WithGenericMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleBadCredentials(new BadCredentialsException("bad"), webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password", response.getBody().getMessage());
    }

    @Test
    public void handleValidationErrors_CollectsFieldMessages() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(
            new FieldError("userDTO", "email", "Email is required"),
            new FieldError("userDTO", "password", "Password must be at least 8 characters")
        ));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation failed", response.getBody().getMessage());
        assertEquals(2, response.getBody().getErrors().size());
        assertEquals("Email is required", response.getBody().getErrors().get(0));
    }

    @Test
    public void handleMessageNotReadable_Returns400() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleMessageNotReadable(new HttpMessageNotReadableException("bad json"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Malformed request body", response.getBody().getMessage());
    }

    @Test
    public void handleIllegalArgument_Returns400WithExceptionMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleIllegalArgument(new IllegalArgumentException("invalid transition"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("invalid transition", response.getBody().getMessage());
    }

    @Test
    public void handleGenericException_Returns500WithSanitisedMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleGenericException(new RuntimeException("boom"), webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("An internal error occurred. Please contact support if the problem persists.",
                     response.getBody().getMessage());
    }
}
