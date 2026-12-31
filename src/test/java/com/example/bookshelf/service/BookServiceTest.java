package com.example.bookshelf.service;

import com.example.bookshelf.model.Book;
import com.example.bookshelf.model.ReadingStatus;
import com.example.bookshelf.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for BookService.
 * Tests Phase 3 business layer implementation.
 */
@SpringBootTest
@Transactional
class BookServiceTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    @Test
    void testCreateBook_WithDefaults() {
        // Task 3.4: Create book with defaults
        Book book = bookService.createBook("Test Title", "Test Author", null, null);

        assertNotNull(book.getId());
        assertEquals("Test Title", book.getTitle());
        assertEquals("Test Author", book.getAuthor());
        assertEquals(ReadingStatus.UNREAD, book.getStatus());
        assertTrue(book.getCategories().isEmpty());
        assertNotNull(book.getCreatedAt());
    }

    @Test
    void testCreateBook_WithStatusAndCategories() {
        // Task 3.4: Create book with status and categories
        Book book = bookService.createBook(
                "Dune",
                "Frank Herbert",
                ReadingStatus.READING,
                List.of("Fiction", "Science Fiction")
        );

        assertEquals(ReadingStatus.READING, book.getStatus());
        assertEquals(2, book.getCategories().size());
        assertTrue(book.getCategories().contains("Fiction"));
        assertTrue(book.getCategories().contains("Science Fiction"));
    }

    @Test
    void testCreateBook_ValidationFailure_BlankTitle() {
        // Task 3.4: Validation - blank title
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            bookService.createBook("", "Author", null, null);
        });
        assertEquals("please check the request payload", exception.getMessage());
    }

    @Test
    void testCreateBook_ValidationFailure_CategoryTooLong() {
        // Task 3.4: Validation - category > 50 chars
        String longCategory = "a".repeat(51);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            bookService.createBook("Title", "Author", null, List.of(longCategory));
        });
        assertEquals("please check the request payload", exception.getMessage());
    }

    @Test
    void testUpdateStatus() {
        // Task 3.2: Update status only
        Book book = bookService.createBook("Title", "Author", ReadingStatus.UNREAD, null);
        String bookId = book.getId();

        Book updated = bookService.updateStatus(bookId, ReadingStatus.READ);

        assertEquals(ReadingStatus.READ, updated.getStatus());
        assertEquals("Title", updated.getTitle());
        assertEquals("Author", updated.getAuthor());
    }

    @Test
    void testUpdateStatus_BookNotFound() {
        // Task 3.2: Update status - book not found
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            bookService.updateStatus("non-existent-id", ReadingStatus.READ);
        });
        assertEquals("no book present", exception.getMessage());
    }

    @Test
    void testUpdateBook_Author() {
        // Task 3.3: Update author
        Book book = bookService.createBook("Title", "Original Author", null, null);
        String bookId = book.getId();

        Book updated = bookService.updateBook(bookId, "Updated Author", null, null);

        assertEquals("Updated Author", updated.getAuthor());
        assertEquals("Title", updated.getTitle());
    }

    @Test
    void testUpdateBook_StatusAndCategories() {
        // Task 3.3: Update status and categories
        Book book = bookService.createBook("Title", "Author", ReadingStatus.UNREAD, List.of("Old"));
        String bookId = book.getId();

        Book updated = bookService.updateBook(
                bookId,
                null,
                ReadingStatus.READ,
                List.of("New", "Categories")
        );

        assertEquals(ReadingStatus.READ, updated.getStatus());
        assertEquals(2, updated.getCategories().size());
        assertTrue(updated.getCategories().contains("New"));
        assertTrue(updated.getCategories().contains("Categories"));
        assertEquals("Author", updated.getAuthor()); // unchanged
    }

    @Test
    void testFindBooks_NoFilters_DefaultPagination() {
        // Task 3.1: Find books with defaults
        bookService.createBook("Book A", "Author A", null, null);
        bookService.createBook("Book B", "Author B", null, null);

        Page<Book> page = bookService.findBooks(null, null, null, null, null, null, null, null);

        assertEquals(2, page.getTotalElements());
        assertEquals(0, page.getNumber()); // page 0
        assertEquals(20, page.getSize()); // default size
        assertEquals("Book A", page.getContent().get(0).getTitle()); // sorted by title asc
    }

    @Test
    void testFindBooks_FilterByStatus() {
        // Task 3.1: Filter by status
        bookService.createBook("Book 1", "Author", ReadingStatus.READ, null);
        bookService.createBook("Book 2", "Author", ReadingStatus.UNREAD, null);
        bookService.createBook("Book 3", "Author", ReadingStatus.READ, null);

        Page<Book> page = bookService.findBooks(null, null, ReadingStatus.READ, null, null, null, 0, 10);

        assertEquals(2, page.getTotalElements());
        assertEquals(ReadingStatus.READ, page.getContent().get(0).getStatus());
    }

    @Test
    void testFindBooks_FilterByCategory() {
        // Task 3.1: Filter by category (case-insensitive)
        bookService.createBook("Book 1", "Author", null, List.of("Fiction"));
        bookService.createBook("Book 2", "Author", null, List.of("History"));
        bookService.createBook("Book 3", "Author", null, List.of("Fiction", "Adventure"));

        Page<Book> page = bookService.findBooks(null, null, null, List.of("fiction"), null, null, 0, 10);

        assertEquals(2, page.getTotalElements()); // Book 1 and Book 3
    }

    @Test
    void testFindBooks_SortByAuthorDesc() {
        // Task 3.1: Sort by author descending
        bookService.createBook("Book 1", "Alpha", null, null);
        bookService.createBook("Book 2", "Zulu", null, null);
        bookService.createBook("Book 3", "Beta", null, null);

        Page<Book> page = bookService.findBooks(null, null, null, null, "author", "desc", 0, 10);

        assertEquals("Zulu", page.getContent().get(0).getAuthor());
        assertEquals("Beta", page.getContent().get(1).getAuthor());
        assertEquals("Alpha", page.getContent().get(2).getAuthor());
    }

    @Test
    void testFindBooks_Pagination() {
        // Task 3.1: Pagination
        for (int i = 1; i <= 25; i++) {
            bookService.createBook("Book " + i, "Author", null, null);
        }

        Page<Book> page0 = bookService.findBooks(null, null, null, null, null, null, 0, 10);
        Page<Book> page1 = bookService.findBooks(null, null, null, null, null, null, 1, 10);

        assertEquals(25, page0.getTotalElements());
        assertEquals(3, page0.getTotalPages());
        assertEquals(10, page0.getSize());
        assertEquals(0, page0.getNumber());
        assertEquals(10, page0.getContent().size());

        assertEquals(1, page1.getNumber());
        assertEquals(10, page1.getContent().size());
        assertNotEquals(page0.getContent().get(0).getId(), page1.getContent().get(0).getId());
    }

    @Test
    void testFindBooks_SizeClamping() {
        // Task 3.1: Size clamping - size > 100 should clamp to 100
        bookService.createBook("Book", "Author", null, null);

        Page<Book> page = bookService.findBooks(null, null, null, null, null, null, 0, 500);

        assertEquals(100, page.getSize()); // clamped to max 100
    }

    @Test
    void testFindBooks_InvalidSortByDefaultsToTitle() {
        // Task 3.1: Invalid sortBy defaults to title
        bookService.createBook("Zebra Book", "Author", null, null);
        bookService.createBook("Alpha Book", "Author", null, null);

        Page<Book> page = bookService.findBooks(null, null, null, null, "invalidField", null, 0, 10);

        // Should sort by title (default)
        assertEquals("Alpha Book", page.getContent().get(0).getTitle());
    }

    @Test
    void testGetAllCategories() {
        // Task 3.5: Get all categories
        bookService.createBook("Book 1", "Author", null, List.of("Fiction", "Adventure"));
        bookService.createBook("Book 2", "Author", null, List.of("History"));
        bookService.createBook("Book 3", "Author", null, List.of("Fiction")); // duplicate

        List<String> categories = bookService.getAllCategories();

        assertEquals(3, categories.size());
        assertTrue(categories.contains("Fiction"));
        assertTrue(categories.contains("Adventure"));
        assertTrue(categories.contains("History"));
        // Should be sorted alphabetically
        assertEquals("Adventure", categories.get(0));
    }

    @Test
    void testGetAllCategories_Empty() {
        // Task 3.5: Get categories when none exist
        List<String> categories = bookService.getAllCategories();
        assertTrue(categories.isEmpty());
    }
}
