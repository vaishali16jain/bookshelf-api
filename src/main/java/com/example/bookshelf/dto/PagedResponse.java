package com.example.bookshelf.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Generic paginated response wrapper.
 * Encapsulates content and pagination metadata.
 *
 * @param <T> Type of content items
 */
public class PagedResponse<T> {
    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    /**
     * Construct from Spring's Page object with mapping function.
     *
     * @param springPage Spring Data Page object
     * @param mapper Function to map entity to DTO
     * @param <E> Entity type
     */
    public <E> PagedResponse(Page<E> springPage, Function<E, T> mapper) {
        this.content = springPage.getContent().stream()
                .map(mapper)
                .collect(Collectors.toList());
        this.page = springPage.getNumber();
        this.size = springPage.getSize();
        this.totalElements = springPage.getTotalElements();
        this.totalPages = springPage.getTotalPages();
    }

    /**
     * Direct constructor (used when content is already mapped).
     *
     * @param content List of items
     * @param page Current page number (zero-indexed)
     * @param size Page size
     * @param totalElements Total number of items across all pages
     * @param totalPages Total number of pages
     */
    public PagedResponse(List<T> content, int page, int size, long totalElements, int totalPages) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    public List<T> getContent() { return content; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return totalPages; }
}
