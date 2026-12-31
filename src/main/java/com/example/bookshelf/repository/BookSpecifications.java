package com.example.bookshelf.repository;

import com.example.bookshelf.model.Book;
import com.example.bookshelf.model.ReadingStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for building JPA Specifications for Book entity queries.
 * Encapsulates filtering logic for dynamic queries.
 */
public class BookSpecifications {

    /**
     * Filter books by title (case-insensitive partial match).
     *
     * @param title Title search term
     * @return Specification for title filter
     */
    public static Specification<Book> titleContains(String title) {
        return (root, query, criteriaBuilder) -> {
            if (title == null || title.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("title")),
                    "%" + title.toLowerCase() + "%"
            );
        };
    }

    /**
     * Filter books by author (case-insensitive partial match).
     *
     * @param author Author search term
     * @return Specification for author filter
     */
    public static Specification<Book> authorContains(String author) {
        return (root, query, criteriaBuilder) -> {
            if (author == null || author.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("author")),
                    "%" + author.toLowerCase() + "%"
            );
        };
    }

    /**
     * Filter books by reading status (exact match).
     *
     * @param status Reading status
     * @return Specification for status filter
     */
    public static Specification<Book> statusEquals(ReadingStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    /**
     * Filter books by categories (case-insensitive, matches any category in list - OR logic).
     *
     * @param categories List of category search terms
     * @return Specification for category filter
     */
    public static Specification<Book> categoryIn(List<String> categories) {
        return (root, query, criteriaBuilder) -> {
            if (categories == null || categories.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            // Join with categories collection
            Join<Object, Object> categoryJoin = root.join("categories");

            // Convert all search terms to lowercase for case-insensitive matching
            List<String> lowerCategories = categories.stream()
                    .map(String::toLowerCase)
                    .toList();

            // Build OR predicate: LOWER(category) IN (lowercase search terms)
            return criteriaBuilder.lower(categoryJoin.as(String.class)).in(lowerCategories);
        };
    }

    /**
     * Combine multiple specifications with AND logic.
     *
     * @param specs Array of specifications to combine
     * @return Combined specification with AND logic
     */
    @SafeVarargs
    public static Specification<Book> combineWithAnd(Specification<Book>... specs) {
        if (specs == null || specs.length == 0) {
            return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        }

        Specification<Book> combined = Specification.where(specs[0]);
        for (int i = 1; i < specs.length; i++) {
            combined = combined.and(specs[i]);
        }
        return combined;
    }
}
