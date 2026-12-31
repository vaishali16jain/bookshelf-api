package com.example.bookshelf.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Global exception handler for consistent error responses.
 * Phase 5: Error Handling implementation.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, String>> handleInvalidRequest(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "please check the request payload"));
    }

    /** US-102: duplicate book (same title + author) returns 400 "record already exist". */
    @ExceptionHandler(DuplicateBookException.class)
    public ResponseEntity<Map<String, String>> handleDuplicate(DuplicateBookException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", ex.getMessage()));
    }

    /**
     * Task 5.1: Handle IllegalArgumentException (enum parsing, validation failures).
     * Returns exact error message per requirements.
     *
     * @param ex IllegalArgumentException
     * @return 400 Bad Request or 404 Not Found based on message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        String message = ex.getMessage();

        // Check if it's a "not found" error
        if ("no book present".equals(message)) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", message));
        }

        // All other IllegalArgumentExceptions are validation errors (400)
        // This includes:
        // - Invalid enum values (from ReadingStatus.valueOf())
        // - Invalid field values (blank title/author, category too long)
        // - Any validation failure from service layer
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "please check the request payload"));
    }

    /**
     * Task 5.2: Handle generic exceptions with 500 Internal Server Error.
     * Fallback for unexpected errors.
     *
     * @param ex Exception
     * @return 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception ex) {
        // Log the exception for debugging (in production, use proper logging)
        System.err.println("Unexpected error: " + ex.getMessage());
        ex.printStackTrace();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "An unexpected error occurred"));
    }
}
