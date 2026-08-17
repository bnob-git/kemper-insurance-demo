package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import org.junit.Before;
import org.junit.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.mock.web.MockHttpServletRequest;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for GlobalExceptionHandler.
 *
 * Each handler is invoked directly so status codes and response payloads are
 * asserted without a servlet container.
 */
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @Before
    public void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = new ServletWebRequest(new MockHttpServletRequest("GET", "/api/policies/1"));
    }

    // Target used only to build a MethodParameter for MethodArgumentNotValidException.
    @SuppressWarnings("unused")
    private void validationTarget(String argument) {
        // no-op
    }

    // --------------------------------------------------------
    // ResourceNotFoundException -> 404
    // --------------------------------------------------------

    @Test
    public void testHandleResourceNotFoundReturns404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 42L);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleResourceNotFound(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiResponseDTO<?> body = response.getBody();
        assertNotNull(body);
        assertFalse(body.isSuccess());
        assertEquals("Policy not found with id: '42'", body.getMessage());
        assertEquals(Integer.valueOf(404), body.getStatusCode());
        assertNull(body.getData());
    }

    @Test
    public void testHandleResourceNotFoundWithSimpleMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleResourceNotFound(new ResourceNotFoundException("Nothing here"), webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Nothing here", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // UnauthorizedException / AccessDeniedException -> 403
    // --------------------------------------------------------

    @Test
    public void testHandleUnauthorizedExceptionReturns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new UnauthorizedException("not your policy"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Access denied: not your policy", response.getBody().getMessage());
        assertEquals(Integer.valueOf(403), response.getBody().getStatusCode());
    }

    @Test
    public void testHandleAccessDeniedExceptionReturns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new AccessDeniedException("Access is denied"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Access denied: Access is denied", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // BadCredentialsException -> 401 with sanitised message
    // --------------------------------------------------------

    @Test
    public void testHandleBadCredentialsReturns401AndHidesDetail() {
        ResponseEntity<ApiResponseDTO<?>> response = handler.handleBadCredentials(
            new BadCredentialsException("password hash mismatch for user 7"), webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password", response.getBody().getMessage());
        assertEquals(Integer.valueOf(401), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // MethodArgumentNotValidException -> 400 with field messages
    // --------------------------------------------------------

    @Test
    public void testHandleValidationErrorsCollectsFieldMessages() throws Exception {
        MethodArgumentNotValidException ex = validationException(
            Arrays.asList("Email is required", "Password must be at least 8 characters"));

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiResponseDTO<?> body = response.getBody();
        assertFalse(body.isSuccess());
        assertEquals("Validation failed", body.getMessage());
        assertEquals(2, body.getErrors().size());
        assertTrue(body.getErrors().contains("Email is required"));
        assertTrue(body.getErrors().contains("Password must be at least 8 characters"));
    }

    @Test
    public void testHandleValidationErrorsWithNoFieldErrors() throws Exception {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleValidationErrors(validationException(java.util.Collections.<String>emptyList()));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getErrors().isEmpty());
    }

    private MethodArgumentNotValidException validationException(List<String> messages) throws Exception {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "userDTO");
        for (int i = 0; i < messages.size(); i++) {
            bindingResult.addError(new org.springframework.validation.FieldError(
                "userDTO", "field" + i, messages.get(i)));
        }
        Method method = GlobalExceptionHandlerTest.class
            .getDeclaredMethod("validationTarget", String.class);
        return new MethodArgumentNotValidException(new MethodParameter(method, 0), bindingResult);
    }

    // --------------------------------------------------------
    // HttpMessageNotReadableException -> 400
    // --------------------------------------------------------

    @Test
    public void testHandleMessageNotReadableReturns400() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException(
            "Unexpected end-of-input", new MockHttpInputMessage(new byte[0]));

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleMessageNotReadable(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Malformed request body", response.getBody().getMessage());
        assertEquals(Integer.valueOf(400), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // IllegalArgumentException -> 400 passing message through
    // --------------------------------------------------------

    @Test
    public void testHandleIllegalArgumentReturns400WithMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleIllegalArgument(new IllegalArgumentException("Email already in use"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Email already in use", response.getBody().getMessage());
    }

    @Test
    public void testHandleIllegalArgumentWithNullMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleIllegalArgument(new IllegalArgumentException());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody().getMessage());
        assertEquals(Integer.valueOf(400), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // Catch-all -> 500 without leaking internals
    // --------------------------------------------------------

    @Test
    public void testHandleGenericExceptionReturns500SanitisedMessage() {
        ResponseEntity<ApiResponseDTO<?>> response = handler.handleGenericException(
            new IllegalStateException("jdbc connection pool exhausted at 10.0.0.4"), webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ApiResponseDTO<?> body = response.getBody();
        assertFalse(body.isSuccess());
        assertEquals("An internal error occurred. Please contact support if the problem persists.",
                     body.getMessage());
        assertEquals(Integer.valueOf(500), body.getStatusCode());
        assertFalse(body.getMessage().contains("jdbc"));
    }

    @Test
    public void testHandleGenericExceptionWithNullMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleGenericException(new RuntimeException(), webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody().getMessage());
    }
}
