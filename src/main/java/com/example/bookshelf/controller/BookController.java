package com.example.bookshelf.controller;

import com.example.bookshelf.dto.BookResponse;
import com.example.bookshelf.dto.PagedResponse;
import com.example.bookshelf.dto.BookCreateRequest;
import com.example.bookshelf.dto.BookStatusRequest;
import com.example.bookshelf.dto.BookUpdateRequest;
import com.example.bookshelf.model.Book;
import com.example.bookshelf.model.ReadingStatus;
import com.example.bookshelf.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

/**
 * REST controller for Book API endpoints.
 * Phase 4: API Layer implementation with filtering, sorting, pagination, and enhanced CRUD.
 */
@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * Task 4.1: Get books with filtering, sorting, and pagination.
     * Enhanced GET /books endpoint.
     *
     * @param title Title filter (optional, partial match, case-insensitive)
     * @param author Author filter (optional, partial match, case-insensitive)
     * @param status Status filter (optional, exact match)
     * @param category Category filters (optional, OR logic, case-insensitive)
     * @param sortBy Sort field (optional, default: title)
     * @param order Sort order (optional, default: asc)
     * @param page Page number (optional, default: 0)
     * @param size Page size (optional, default: 20, max: 100)
     * @return Paginated response with books matching filters
     */
    @GetMapping
    public ResponseEntity<PagedResponse<BookResponse>> getBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) List<String> category,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String order,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        // Parse status enum (case-insensitive)
        ReadingStatus statusEnum = null;
        if (status != null && !status.isBlank()) {
            try {
                statusEnum = parseStatus(status);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("please check the request payload");
            }
        }

        // Call service
        Page<Book> bookPage = bookService.findBooks(title, author, statusEnum, category, sortBy, order, page, size);

        // Map to PagedResponse<BookResponse>
        PagedResponse<BookResponse> response = new PagedResponse<>(bookPage, BookResponse::fromEntity);

        return ResponseEntity.ok(response);
    }

    /**
     * Task 4.2: Update only the status of a book.
     * New PATCH /books/{id}/status endpoint.
     *
     * @param id Book ID
     * @param body Request body with status field
     * @return Updated book
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<BookResponse> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody BookStatusRequest body) {

        // Call service
        Book updatedBook = bookService.updateStatus(id, parseStatus(body.status()));

        // Map to response
        BookResponse response = BookResponse.fromEntity(updatedBook);

        return ResponseEntity.ok(response);
    }

    /**
     * Task 4.3: Update book's author, status, and/or categories.
     * Enhanced PUT /books/{id} endpoint.
     *
     * @param id Book ID
     * @param body Request body with optional author, status, categories fields
     * @return Updated book
     */
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable String id,
            @Valid @RequestBody BookUpdateRequest body) {

        // Call service
        Book updatedBook = bookService.updateBook(
                id,
                body.author(),
                body.status() == null ? null : parseStatus(body.status()),
                body.categories());

        // Map to response
        BookResponse response = BookResponse.fromEntity(updatedBook);

        return ResponseEntity.ok(response);
    }

    /**
     * Task 4.4: Create a new book with optional status and categories.
     * Enhanced POST /books endpoint.
     *
     * @param body Request body with title, author, optional status and categories
     * @return Created book
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createBook(@Valid @RequestBody BookCreateRequest body) {

        // Call service
        Book createdBook = bookService.createBook(
                body.title(),
                body.author(),
                body.status() == null ? null : parseStatus(body.status()),
                body.categories());

        // Map to response
        return BookResponse.fromEntity(createdBook);
    }

    /**
     * US-102: Delete a book by ID.
     *
     * @param id Book ID
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable String id) {
        bookService.deleteBook(id);
    }

    /**
     * Task 4.5: Get all unique categories.
     * New GET /categories endpoint.
     *
     * @return List of unique category strings, sorted
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = bookService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    private ReadingStatus parseStatus(String status) {
        return ReadingStatus.valueOf(status.toUpperCase(Locale.ROOT));
    }
}
