package com.example.waitlist.api.advice;

import com.example.waitlist.exception.ApiError;
import com.example.waitlist.exception.ApiException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;

/** Maps application and request errors to consistent HTTP error responses. */
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse("Request validation failed");
        return ResponseEntity.badRequest().body(new ApiError("INVALID_REQUEST", message));
    }
    /**
     * Converts an application exception using its declared status and error code.
     *
     * @param ex application error to map
     * @return HTTP response with the mapped status and error body
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApi(ApiException ex) {
        return ResponseEntity.status(ex.status()).body(new ApiError(ex.code(), ex.getMessage()));
    }

    /**
     * Converts bean-validation failures into a 400 response with the first field message.
     *
     * @param ex validation failure to map
     * @return HTTP 400 response with an API error body
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().findFirst()
                .map(error -> error.getDefaultMessage()).orElse("Request validation failed");
        return ResponseEntity.badRequest().body(new ApiError("INVALID_REQUEST", message));
    }

    /**
     * Converts unreadable or malformed request bodies into a consistent 400 response.
     *
     * @param ex request parsing failure to map
     * @return HTTP 400 response with an API error body
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ApiError("INVALID_REQUEST", "Request body is missing or malformed"));
    }

    /**
     * Converts invalid-argument failures into a consistent 400 response.
     *
     * @param ex invalid argument failure to map
     * @return HTTP 400 response with an API error body
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiError("INVALID_REQUEST", ex.getMessage()));
    }
}
