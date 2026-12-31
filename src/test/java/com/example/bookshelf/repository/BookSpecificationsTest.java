package com.example.bookshelf.repository;

import com.example.bookshelf.model.Book;
import com.example.bookshelf.model.ReadingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BookSpecifications.
 * Task 6.2: Verify query specification logic.
 */
@SpringBootTest
@Transactional
class BookSpecificationsTest {

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    @Test
    void testTitleContains_CaseInsensitive() {
        createBook("Dune", "Herbert", ReadingStatus.UNREAD, List.of());
        createBook("1984", "Orwell", ReadingStatus.UNREAD, List.of());

        Specification<Book> spec = BookSpecifications.titleContains("dune");
        List<Book> results = bookRepository.findAll(spec);

        assertEquals(1, results.size());
        assertEquals("Dune", results.get(0).getTitle());
    }

    @Test
    void testAuthorContains_PartialMatch() {
        createBook("Book 1", "Frank Herbert", ReadingStatus.UNREAD, List.of());
        createBook("Book 2", "George Orwell", ReadingStatus.UNREAD, List.of());

        Specification<Book> spec = BookSpecifications.authorContains("herb");
        List<Book> results = bookRepository.findAll(spec);

        assertEquals(1, results.size());
        assertEquals("Frank Herbert", results.get(0).getAuthor());
    }

    @Test
    void testStatusEquals() {
        createBook("Book 1", "Author", ReadingStatus.READ, List.of());
        createBook("Book 2", "Author", ReadingStatus.UNREAD, List.of());

        Specification<Book> spec = BookSpecifications.statusEquals(ReadingStatus.READ);
        List<Book> results = bookRepository.findAll(spec);

        assertEquals(1, results.size());
        assertEquals(ReadingStatus.READ, results.get(0).getStatus());
    }

    @Test
    void testCategoryIn_CaseInsensitive() {
        createBook("Book 1", "Author", ReadingStatus.UNREAD, List.of("Fiction"));
        createBook("Book 2", "Author", ReadingStatus.UNREAD, List.of("History"));
        createBook("Book 3", "Author", ReadingStatus.UNREAD, List.of("Fiction", "Adventure"));

        Specification<Book> spec = BookSpecifications.categoryIn(List.of("fiction"));
        List<Book> results = bookRepository.findAll(spec);

        assertEquals(2, results.size()); // Book 1 and Book 3
    }

    @Test
    void testCategoryIn_MultipleCategories_OrLogic() {
        createBook("Book 1", "Author", ReadingStatus.UNREAD, List.of("Fiction"));
        createBook("Book 2", "Author", ReadingStatus.UNREAD, List.of("History"));
        createBook("Book 3", "Author", ReadingStatus.UNREAD, List.of("Science"));

        Specification<Book> spec = BookSpecifications.categoryIn(List.of("fiction", "history"));
        List<Book> results = bookRepository.findAll(spec);

        assertEquals(2, results.size()); // Book 1 and Book 2
    }

    @Test
    void testCombineWithAnd() {
        createBook("Dune", "Frank Herbert", ReadingStatus.READ, List.of("Fiction"));
        createBook("1984", "George Orwell", ReadingStatus.READ, List.of("Fiction"));
        createBook("Sapiens", "Yuval Harari", ReadingStatus.UNREAD, List.of("History"));

        Specification<Book> spec = BookSpecifications.combineWithAnd(
                BookSpecifications.statusEquals(ReadingStatus.READ),
                BookSpecifications.categoryIn(List.of("Fiction"))
        );
        List<Book> results = bookRepository.findAll(spec);

        assertEquals(2, results.size()); // Dune and 1984
    }

    @Test
    void testNullOrEmptyFilters_ReturnsAll() {
        createBook("Book 1", "Author", ReadingStatus.UNREAD, List.of());
        createBook("Book 2", "Author", ReadingStatus.READ, List.of());

        Specification<Book> spec = BookSpecifications.combineWithAnd(
                BookSpecifications.titleContains(null),
                BookSpecifications.authorContains(""),
                BookSpecifications.statusEquals(null),
                BookSpecifications.categoryIn(null)
        );
        List<Book> results = bookRepository.findAll(spec);

        assertEquals(2, results.size()); // All books returned
    }

    private Book createBook(String title, String author, ReadingStatus status, List<String> categories) {
        Book book = new Book(title, author);
        book.setStatus(status);
        book.setCategories(new java.util.ArrayList<>(categories));
        return bookRepository.save(book);
    }
}
