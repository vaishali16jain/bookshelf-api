package com.example.bookshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Validated request body for changing only a book's reading status.
 */
public record BookStatusRequest(
        @NotBlank @Pattern(regexp = "(?i)(UNREAD|READING|READ)") String status) {
}
