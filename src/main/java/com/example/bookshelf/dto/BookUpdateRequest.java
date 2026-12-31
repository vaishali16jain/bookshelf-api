package com.example.bookshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Validated optional fields for updating a book. Title remains immutable.
 */
public record BookUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String author,
        @Pattern(regexp = "(?i)(UNREAD|READING|READ)") String status,
        List<@NotBlank @Size(max = 50) String> categories) {
}
