package com.example.bookshelf.dto;

import com.example.bookshelf.model.Book;
import com.example.bookshelf.model.ReadingStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for Book responses.
 * Represents a book in API responses with all fields.
 */
public class BookResponse {
    private final String id;
    private final String title;
    private final String author;
    private final ReadingStatus status;
    private final List<String> categories;
    private final LocalDateTime createdAt;

    private BookResponse(String id, String title, String author, ReadingStatus status,
                         List<String> categories, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.status = status;
        this.categories = categories;
        this.createdAt = createdAt;
    }

    /**
     * Create BookResponse from Book entity.
     *
     * @param book Book entity
     * @return BookResponse DTO
     */
    public static BookResponse fromEntity(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getStatus(),
                book.getCategories(),
                book.getCreatedAt()
        );
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public ReadingStatus getStatus() { return status; }
    public List<String> getCategories() { return categories; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
