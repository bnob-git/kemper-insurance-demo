package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import org.junit.Before;
import org.junit.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for GlobalExceptionHandler.
 *
 * The handler methods are plain methods returning ResponseEntity, so they are
 * invoked directly instead of going through MockMvc.
 *
 * LEGACY: JUnit 4 — Migration: JUnit 5.
 */
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @Before
    public void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
        when(webRequest.getDescription(false)).thenReturn("uri=/api/policies/99");
    }

    // --------------------------------------------------------
    // 404
    // --------------------------------------------------------

    @Test
    public void handleResourceNotFound_Returns404WithExceptionMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 99L);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleResourceNotFound(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiResponseDTO<?> body = response.getBody();
        assertNotNull(body);
        assertFalse(body.isSuccess());
        assertEquals("Policy not found with id: '99'", body.getMessage());
        assertEquals(Integer.valueOf(404), body.getStatusCode());
    }

    // --------------------------------------------------------
    // 403
    // --------------------------------------------------------

    @Test
    public void handleUnauthorized_WithUnauthorizedException_Returns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new UnauthorizedException("UPDATE", "Claim"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().startsWith("Access denied: "));
        assertEquals(Integer.valueOf(403), response.getBody().getStatusCode());
    }

    @Test
    public void handleUnauthorized_WithAccessDeniedException_Returns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new AccessDeniedException("Denied"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Access denied: Denied", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // 401
    // --------------------------------------------------------

    @Test
    public void handleBadCredentials_Returns401WithGenericMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleBadCredentials(new BadCredentialsException("Bad password for bob@x.com"), webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        // Internal detail must not leak to the client
        assertEquals("Invalid email or password", response.getBody().getMessage());
        assertEquals(Integer.valueOf(401), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // 400
    // --------------------------------------------------------

    @Test
    public void handleValidationErrors_Returns400WithFieldErrorMessages() throws Exception {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "policyDTO");
        bindingResult.addError(new FieldError("policyDTO", "premium", "Premium is required"));
        bindingResult.addError(new FieldError("policyDTO", "coverageType", "Coverage type is required"));

        MethodArgumentNotValidException ex =
            new MethodArgumentNotValidException(dummyMethodParameter(), bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Validation failed", response.getBody().getMessage());
        List<String> errors = response.getBody().getErrors();
        assertEquals(2, errors.size());
        assertTrue(errors.contains("Premium is required"));
        assertTrue(errors.contains("Coverage type is required"));
    }

    @Test
    public void handleValidationErrors_WithNoFieldErrors_ReturnsEmptyErrorList() throws Exception {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "policyDTO");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(
            new MethodArgumentNotValidException(dummyMethodParameter(), bindingResult));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getErrors().isEmpty());
    }

    @Test
    public void handleMessageNotReadable_Returns400() {
        ResponseEntity<ApiResponseDTO<?>> response = handler.handleMessageNotReadable(
            new HttpMessageNotReadableException("Unexpected end of JSON input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Malformed request body", response.getBody().getMessage());
    }

    @Test
    public void handleIllegalArgument_Returns400WithExceptionMessage() {
        ResponseEntity<ApiResponseDTO<?>> response = handler.handleIllegalArgument(
            new IllegalArgumentException("Effective date must be before expiration date"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Effective date must be before expiration date", response.getBody().getMessage());
        assertEquals(Integer.valueOf(400), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // 500
    // --------------------------------------------------------

    @Test
    public void handleGenericException_Returns500AndHidesInternalMessage() {
        ResponseEntity<ApiResponseDTO<?>> response = handler.handleGenericException(
            new IllegalStateException("JDBC connection pool exhausted"), webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getMessage().contains("JDBC"));
        assertEquals(Integer.valueOf(500), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    /** MethodArgumentNotValidException requires a MethodParameter; any method signature works. */
    private MethodParameter dummyMethodParameter() throws NoSuchMethodException {
        Method method = GlobalExceptionHandlerTest.class.getDeclaredMethod("dummyHandlerMethod", String.class);
        return new MethodParameter(method, 0);
    }

    @SuppressWarnings("unused")
    private void dummyHandlerMethod(String body) {
        // Reflection target only
    }
}
