package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import com.kemper.insurance.util.Constants;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for GlobalExceptionHandler.
 *
 * The handler methods are invoked directly rather than through MockMvc so that each
 * mapping (status code + body) can be asserted in isolation.
 *
 * LEGACY: JUnit 4 + Mockito runner.
 * Migration: JUnit 5 (@ExtendWith(MockitoExtension.class)); the handler itself becomes
 * a ResponseEntityExceptionHandler returning ProblemDetail (RFC 7807).
 */
@RunWith(MockitoJUnitRunner.class)
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @Before
    public void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
    }

    // --------------------------------------------------------
    // 404
    // --------------------------------------------------------

    @Test
    public void handleResourceNotFound_Returns404WithExceptionMessage() {
        ResourceNotFoundException ex =
            new ResourceNotFoundException(Constants.ENTITY_POLICY, "id", 99L);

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
            handler.handleUnauthorized(new UnauthorizedException("DELETE", "Policy"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().startsWith("Access denied: "));
        assertEquals(Integer.valueOf(403), response.getBody().getStatusCode());
    }

    @Test
    public void handleUnauthorized_WithAccessDeniedException_Returns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new AccessDeniedException("Forbidden"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Access denied: Forbidden", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // 401
    // --------------------------------------------------------

    @Test
    public void handleBadCredentials_Returns401WithGenericMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleBadCredentials(new BadCredentialsException("Bad credentials for admin@kemper.com"),
                                         webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid email or password", response.getBody().getMessage());
        assertEquals(Integer.valueOf(401), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // 400 — validation
    // --------------------------------------------------------

    @Test
    public void handleValidationErrors_Returns400WithFieldMessages() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(
            new FieldError("userDTO", "email", "Email is required"),
            new FieldError("userDTO", "role", "Role is required")
        ));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Validation failed", response.getBody().getMessage());
        assertEquals(Arrays.asList("Email is required", "Role is required"), response.getBody().getErrors());
        assertNull("statusCode is not populated by the error(message, errors) factory",
                   response.getBody().getStatusCode());
    }

    @Test
    public void handleValidationErrors_WithNoFieldErrors_ReturnsEmptyErrorList() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.emptyList());
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getErrors().isEmpty());
    }

    // --------------------------------------------------------
    // 400 — malformed body / illegal argument
    // --------------------------------------------------------

    @Test
    public void handleMessageNotReadable_Returns400WithSanitisedMessage() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException(
            "Unexpected end-of-input", new MockHttpInputMessage("{".getBytes()));

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleMessageNotReadable(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Malformed request body", response.getBody().getMessage());
        assertEquals(Integer.valueOf(400), response.getBody().getStatusCode());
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
    public void handleGenericException_Returns500WithoutLeakingInternals() {
        when(webRequest.getDescription(false)).thenReturn("uri=/api/policies");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleGenericException(
            new IllegalStateException("JDBC connection pool exhausted"), webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse("internal details must not reach the client",
                    response.getBody().getMessage().contains("JDBC"));
        assertEquals(Integer.valueOf(500), response.getBody().getStatusCode());
    }
}
