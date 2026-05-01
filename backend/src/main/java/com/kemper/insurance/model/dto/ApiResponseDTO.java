package com.kemper.insurance.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generic API response wrapper used by all REST endpoints.
 *
 * LEGACY NOTE: Hand-rolled wrapper class.
 * Migration suggestion: Spring Boot 3.x can use ProblemDetail (RFC 7807)
 * for error responses via ErrorResponse / ProblemDetail, and a simpler
 * generic wrapper or even plain response bodies for success.
 *
 * LEGACY NOTE: No Lombok — verbose builder/getters/setters.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponseDTO<T> {

    private boolean success;
    private String message;
    private T data;
    private String timestamp;
    private List<String> errors;
    private Integer statusCode;

    // --------------------------------------------------------
    // Constructors
    // --------------------------------------------------------

    public ApiResponseDTO() {
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    private ApiResponseDTO(boolean success, String message, T data) {
        this();
        this.success = success;
        this.message = message;
        this.data    = data;
    }

    // --------------------------------------------------------
    // Factory methods (replaces builder pattern)
    // LEGACY: Hand-rolled statics rather than Lombok @Builder.
    // --------------------------------------------------------

    public static <T> ApiResponseDTO<T> success(T data) {
        return new ApiResponseDTO<>(true, "Success", data);
    }

    public static <T> ApiResponseDTO<T> success(String message, T data) {
        return new ApiResponseDTO<>(true, message, data);
    }

    public static <T> ApiResponseDTO<T> error(String message) {
        ApiResponseDTO<T> response = new ApiResponseDTO<>();
        response.success = false;
        response.message = message;
        return response;
    }

    public static <T> ApiResponseDTO<T> error(String message, List<String> errors) {
        ApiResponseDTO<T> response = new ApiResponseDTO<>();
        response.success = false;
        response.message = message;
        response.errors  = errors;
        return response;
    }

    public static <T> ApiResponseDTO<T> error(String message, int statusCode) {
        ApiResponseDTO<T> response = new ApiResponseDTO<>();
        response.success    = false;
        response.message    = message;
        response.statusCode = statusCode;
        return response;
    }

    // --------------------------------------------------------
    // LEGACY: Manual getters/setters
    // --------------------------------------------------------

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }

    public Integer getStatusCode() { return statusCode; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
}
