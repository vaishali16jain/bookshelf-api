package com.example.bookshelf.service;

import com.example.bookshelf.exception.DuplicateBookException;
import com.example.bookshelf.model.Book;
import com.example.bookshelf.model.ReadingStatus;
import com.example.bookshelf.repository.BookRepository;
import com.example.bookshelf.repository.BookSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for Book business logic.
 * Handles filtering, sorting, pagination, validation, and CRUD operations.
 */
@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;
    private static final String DEFAULT_SORT_BY = "title";
    private static final String DEFAULT_ORDER = "asc";

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Find books with filtering, sorting, and pagination.
     * Task 3.1: Core method for GET /books endpoint.
     *
     * @param title Title filter (partial, case-insensitive)
     * @param author Author filter (partial, case-insensitive)
     * @param status Reading status filter (exact match)
     * @param categories Category filters (OR logic, case-insensitive)
     * @param sortBy Field to sort by (title, author, createdAt, status)
     * @param order Sort order (asc, desc)
     * @param page Page number (zero-indexed)
     * @param size Page size
     * @return Page of books matching filters
     */
    public Page<Book> findBooks(String title, String author, ReadingStatus status,
                                 List<String> categories, String sortBy, String order,
                                 Integer page, Integer size) {
        // Build specification from filters
        Specification<Book> spec = BookSpecifications.combineWithAnd(
                BookSpecifications.titleContains(title),
                BookSpecifications.authorContains(author),
                BookSpecifications.statusEquals(status),
                BookSpecifications.categoryIn(categories)
        );

        // Build pageable with validation
        Pageable pageable = buildPageable(page, size, sortBy, order);

        // Execute query
        return bookRepository.findAll(spec, pageable);
    }

    /**
     * Update only the status of a book.
     * Task 3.2: For PATCH /books/{id}/status endpoint.
     *
     * @param id Book ID
     * @param status New reading status
     * @return Updated book
     * @throws IllegalArgumentException if book not found
     */
    public Book updateStatus(String id, ReadingStatus status) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("no book present"));

        book.setStatus(status);
        return bookRepository.save(book);
    }

    /**
     * Update book's author, status, and/or categories.
     * Task 3.3: For PUT /books/{id} endpoint.
     * Title remains immutable.
     *
     * @param id Book ID
     * @param author New author (optional)
     * @param status New status (optional)
     * @param categories New categories (optional)
     * @return Updated book
     * @throws IllegalArgumentException if book not found or validation fails
     */
    public Book updateBook(String id, String author, ReadingStatus status, List<String> categories) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("no book present"));

        // Update author if provided
        if (author != null) {
            validateAuthor(author);
            book.setAuthor(author);
        }

        // Update status if provided
        if (status != null) {
            book.setStatus(status);
        }

        // Update categories if provided
        if (categories != null) {
            validateCategories(categories);
            // Create mutable copy to avoid UnsupportedOperationException
            book.setCategories(new java.util.ArrayList<>(categories));
        }

        return bookRepository.save(book);
    }

    /**
     * Create a new book with optional status and categories.
     * Task 3.4: For POST /books endpoint.
     *
     * @param title Book title (required)
     * @param author Book author (required)
     * @param status Reading status (optional, defaults to UNREAD)
     * @param categories Categories (optional, defaults to empty list)
     * @return Created book
     * @throws IllegalArgumentException if validation fails
     */
    public Book createBook(String title, String author, ReadingStatus status, List<String> categories) {
        // Validate required fields
        validateTitle(title);
        validateAuthor(author);

        // US-102: reject duplicates (same title + author, case-insensitive)
        if (bookRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCase(title, author)) {
            throw new DuplicateBookException();
        }

        // Apply defaults
        ReadingStatus bookStatus = (status != null) ? status : ReadingStatus.UNREAD;
        List<String> bookCategories = (categories != null) ? new java.util.ArrayList<>(categories) : new java.util.ArrayList<>();

        // Validate categories
        validateCategories(bookCategories);

        // Create book
        Book book = new Book(title, author);
        book.setStatus(bookStatus);
        book.setCategories(bookCategories);

        return bookRepository.save(book);
    }

    /**
     * Delete a book by ID.
     * US-102: For DELETE /books/{id} endpoint.
     *
     * @param id Book ID
     * @throws IllegalArgumentException if book not found
     */
    public void deleteBook(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("no book present"));
        bookRepository.delete(book);
    }

    /**
     * Get all unique categories across all books, sorted alphabetically (case-insensitive).
     * Task 3.5: For GET /categories endpoint.
     *
     * @return List of unique category strings
     */
    public List<String> getAllCategories() {
        return bookRepository.findAllDistinctCategories();
    }

    // ========== Private Helper Methods ==========

    /**
     * Build Pageable object with validation and defaults.
     */
    private Pageable buildPageable(Integer page, Integer size, String sortBy, String order) {
        // Validate and default page
        int validPage = (page != null && page >= 0) ? page : DEFAULT_PAGE;

        // Validate and clamp size
        int validSize = DEFAULT_SIZE;
        if (size != null) {
            if (size < 1) {
                validSize = 1;
            } else if (size > MAX_SIZE) {
                validSize = MAX_SIZE;
            } else {
                validSize = size;
            }
        }

        // Validate sortBy field
        String validSortBy = validateSortBy(sortBy);

        // Validate order
        Sort.Direction direction = validateOrder(order);

        // Build sort
        Sort sort = Sort.by(direction, validSortBy);

        return PageRequest.of(validPage, validSize, sort);
    }

    /**
     * Validate sortBy parameter.
     * Allowed: title, author, createdAt, status
     */
    private String validateSortBy(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return DEFAULT_SORT_BY;
        }

        String normalized = sortBy.toLowerCase().trim();
        return switch (normalized) {
            case "title", "author", "createdat", "status" -> {
                // Map "createdat" to actual field name "createdAt"
                if ("createdat".equals(normalized)) {
                    yield "createdAt";
                }
                yield normalized;
            }
            default -> DEFAULT_SORT_BY; // Invalid sortBy defaults to title
        };
    }

    /**
     * Validate order parameter.
     * Allowed: asc, desc (case-insensitive)
     */
    private Sort.Direction validateOrder(String order) {
        if (order == null || order.isBlank()) {
            return Sort.Direction.ASC;
        }

        String normalized = order.toLowerCase().trim();
        if ("desc".equals(normalized)) {
            return Sort.Direction.DESC;
        }

        return Sort.Direction.ASC; // Invalid order defaults to asc
    }

    /**
     * Validate title: required, max 255 characters.
     */
    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("please check the request payload");
        }
        if (title.length() > 255) {
            throw new IllegalArgumentException("please check the request payload");
        }
    }

    /**
     * Validate author: required, max 255 characters.
     */
    private void validateAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("please check the request payload");
        }
        if (author.length() > 255) {
            throw new IllegalArgumentException("please check the request payload");
        }
    }

    /**
     * Validate categories: each must be 1-50 characters, non-blank.
     */
    private void validateCategories(List<String> categories) {
        if (categories == null) {
            return; // null is acceptable (means don't update)
        }

        for (String category : categories) {
            if (category == null || category.isBlank()) {
                throw new IllegalArgumentException("please check the request payload");
            }
            if (category.length() > 50) {
                throw new IllegalArgumentException("please check the request payload");
            }
        }
    }
}
