package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @Before
    public void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
    }

    @Test
    public void handleResourceNotFound() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Policy", "id", 99L);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleResourceNotFound(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
    }

    @Test
    public void handleUnauthorized_customException() {
        UnauthorizedException ex = new UnauthorizedException("Not allowed");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleUnauthorized(ex, webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    public void handleUnauthorized_accessDenied() {
        AccessDeniedException ex = new AccessDeniedException("Access denied");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleUnauthorized(ex, webRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    public void handleBadCredentials() {
        BadCredentialsException ex = new BadCredentialsException("Wrong password");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleBadCredentials(ex, webRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    public void handleValidationErrors() throws Exception {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "obj");
        bindingResult.addError(new FieldError("obj", "email", "Email is required"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void handleMessageNotReadable() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException(
                "Malformed JSON", new MockHttpInputMessage(new byte[0]));

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleMessageNotReadable(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void handleIllegalArgument() {
        IllegalArgumentException ex = new IllegalArgumentException("Bad value");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleIllegalArgument(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void handleGenericException() {
        Exception ex = new Exception("Unexpected");
        org.springframework.web.context.request.WebRequest req = mock(WebRequest.class);
        org.mockito.Mockito.when(req.getDescription(false)).thenReturn("test request");

        ResponseEntity<ApiResponseDTO<?>> response = handler.handleGenericException(ex, req);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void unauthorizedException_twoArgConstructor() {
        UnauthorizedException ex = new UnauthorizedException("delete", "policy");
        assertTrue(ex.getMessage().contains("delete"));
        assertTrue(ex.getMessage().contains("policy"));
    }
}
