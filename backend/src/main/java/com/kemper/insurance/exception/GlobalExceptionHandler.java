package com.kemper.insurance.exception;

import com.kemper.insurance.model.dto.ApiResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Centralised exception handling for all REST controllers.
 *
 * LEGACY: Uses @ControllerAdvice with ResponseEntity<ApiResponseDTO<?>>.
 *
 * Migration: Spring Boot 3.x introduces ProblemDetail (RFC 7807) support
 * via ResponseEntityExceptionHandler.handleException() and ErrorResponse.
 * To adopt:
 *   1. Extend ResponseEntityExceptionHandler
 *   2. Override handleMethodArgumentNotValid() etc. to return ProblemDetail
 *   3. Enable via spring.mvc.problemdetails.enabled=true
 *
 * LEGACY: Log4j 1.x Logger.
 * Migration: SLF4J facade.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // LEGACY: Log4j 1.x — Migration: SLF4J
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle 404 - Resource Not Found.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleResourceNotFound(
            ResourceNotFoundException ex, WebRequest request) {
        logger.warn("Resource not found: " + ex.getMessage());
        ApiResponseDTO<?> response = ApiResponseDTO.error(ex.getMessage(), HttpStatus.NOT_FOUND.value());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Handle 403 - Unauthorised / Access Denied.
     */
    @ExceptionHandler({UnauthorizedException.class, AccessDeniedException.class})
    public ResponseEntity<ApiResponseDTO<?>> handleUnauthorized(
            RuntimeException ex, WebRequest request) {
        logger.warn("Access denied: " + ex.getMessage());
        ApiResponseDTO<?> response = ApiResponseDTO.error("Access denied: " + ex.getMessage(),
                                                          HttpStatus.FORBIDDEN.value());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * Handle 401 - Bad Credentials.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleBadCredentials(
            BadCredentialsException ex, WebRequest request) {
        logger.warn("Authentication failure: " + ex.getMessage());
        ApiResponseDTO<?> response = ApiResponseDTO.error("Invalid email or password",
                                                          HttpStatus.UNAUTHORIZED.value());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Handle 400 - Validation failures from @Valid annotated request bodies.
     *
     * LEGACY: Manual extraction of BindingResult field errors into a list of strings.
     * Migration: Spring Boot 3.x ProblemDetail automatically includes validation errors
     * in a structured format when using ResponseEntityExceptionHandler.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleValidationErrors(
            MethodArgumentNotValidException ex) {
        BindingResult bindingResult = ex.getBindingResult();

        // LEGACY: Stream API to collect error messages — still idiomatic in Boot 3.x
        List<String> errors = bindingResult.getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.toList());

        logger.warn("Validation failed: " + errors);
        ApiResponseDTO<?> response = ApiResponseDTO.error("Validation failed", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle 400 - Malformed JSON / unreadable request body.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleMessageNotReadable(
            HttpMessageNotReadableException ex) {
        logger.warn("Malformed request body: " + ex.getMessage());
        ApiResponseDTO<?> response = ApiResponseDTO.error("Malformed request body",
                                                          HttpStatus.BAD_REQUEST.value());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle 400 - Illegal argument (e.g., invalid enum value, bad date format).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleIllegalArgument(
            IllegalArgumentException ex) {
        logger.warn("Illegal argument: " + ex.getMessage());
        ApiResponseDTO<?> response = ApiResponseDTO.error(ex.getMessage(),
                                                          HttpStatus.BAD_REQUEST.value());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Catch-all 500 handler for unexpected exceptions.
     *
     * LEGACY: Generic catch-all that exposes a sanitised message.
     * Migration: Spring Boot's ErrorController + ProblemDetail provide more structure.
     * Never expose internal exception messages to clients in production.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<?>> handleGenericException(
            Exception ex, WebRequest request) {
        // Log the full stack trace internally
        logger.error("Unhandled exception for request [" + request.getDescription(false) + "]: "
                     + ex.getMessage(), ex);

        ApiResponseDTO<?> response = ApiResponseDTO.error(
            "An internal error occurred. Please contact support if the problem persists.",
            HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
