package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for GlobalExceptionHandler.
 *
 * LEGACY: JUnit 4 — see PolicyServiceTest for JUnit 5 migration notes.
 */
@RunWith(MockitoJUnitRunner.class)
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
    public void handleUnauthorized_ForUnauthorizedException_Returns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new UnauthorizedException("delete", "Policy"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(Integer.valueOf(403), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().startsWith("Access denied: "));
    }

    @Test
    public void handleUnauthorized_ForAccessDeniedException_Returns403() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleUnauthorized(new AccessDeniedException("Denied"), webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Denied"));
    }

    // --------------------------------------------------------
    // 401
    // --------------------------------------------------------

    @Test
    public void handleBadCredentials_Returns401WithGenericMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleBadCredentials(new BadCredentialsException("Bad credentials for admin"), webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        // The raw exception message must not leak to the client
        assertEquals("Invalid email or password", response.getBody().getMessage());
        assertEquals(Integer.valueOf(401), response.getBody().getStatusCode());
    }

    // --------------------------------------------------------
    // 400
    // --------------------------------------------------------

    @Test
    public void handleValidationErrors_Returns400WithFieldMessages() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "policyDTO");
        bindingResult.addError(new FieldError("policyDTO", "premium", "Premium is required"));
        bindingResult.addError(new FieldError("policyDTO", "coverageType", "Coverage type is required"));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation failed", response.getBody().getMessage());
        assertEquals(2, response.getBody().getErrors().size());
        assertTrue(response.getBody().getErrors().contains("Premium is required"));
    }

    @Test
    public void handleValidationErrors_WithNoFieldErrors_ReturnsEmptyErrorList() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "policyDTO");

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getErrors().isEmpty());
    }

    @Test
    public void handleMessageNotReadable_Returns400() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleMessageNotReadable(new HttpMessageNotReadableException("Unexpected token"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Malformed request body", response.getBody().getMessage());
        assertEquals(Integer.valueOf(400), response.getBody().getStatusCode());
    }

    @Test
    public void handleIllegalArgument_Returns400WithExceptionMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleIllegalArgument(new IllegalArgumentException("Invalid status transition: OPEN -> SETTLED"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid status transition: OPEN -> SETTLED", response.getBody().getMessage());
    }

    // --------------------------------------------------------
    // 500
    // --------------------------------------------------------

    @Test
    public void handleGenericException_Returns500WithSanitisedMessage() {
        ResponseEntity<ApiResponseDTO<?>> response =
            handler.handleGenericException(new IllegalStateException("connection pool exhausted"), webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertFalse(response.getBody().getMessage().contains("connection pool"));
        assertEquals(Integer.valueOf(500), response.getBody().getStatusCode());
    }
}
