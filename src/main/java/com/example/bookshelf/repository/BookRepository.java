package com.example.bookshelf.repository;

import com.example.bookshelf.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Book entity.
 * Supports dynamic filtering via JpaSpecificationExecutor and pagination via JpaRepository.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, String>, JpaSpecificationExecutor<Book> {

    /** US-102: duplicate detection on create (title + author, case-insensitive). */
    boolean existsByTitleIgnoreCaseAndAuthorIgnoreCase(String title, String author);

    /**
     * Find all distinct categories across all books, sorted alphabetically (case-insensitive).
     *
     * @return List of unique category strings
     */
    @Query("SELECT DISTINCT c FROM Book b JOIN b.categories c ORDER BY LOWER(c)")
    List<String> findAllDistinctCategories();
}
