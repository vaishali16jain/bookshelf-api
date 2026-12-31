package com.example.bookshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Validated request body for creating a book.
 */
public record BookCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String author,
        @Pattern(regexp = "(?i)(UNREAD|READING|READ)") String status,
        List<@NotBlank @Size(max = 50) String> categories) {
}
