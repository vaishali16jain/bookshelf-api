package com.example.bookshelf.controller;

import com.example.bookshelf.model.Book;
import com.example.bookshelf.model.ReadingStatus;
import com.example.bookshelf.repository.BookRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for BookController.
 * Task 6.5: Tests all enhanced/new endpoints with MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    // ========== GET /books Tests ==========

    @Test
    void testGetBooks_NoParams_ReturnsPaginatedDefaultResponse() throws Exception {
        // Create test data
        createBook("Book A", "Author A", ReadingStatus.UNREAD, List.of());
        createBook("Book B", "Author B", ReadingStatus.READ, List.of());

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Book A")); // sorted by title asc
    }

    @Test
    void testGetBooks_FilterByStatus() throws Exception {
        createBook("Book 1", "Author", ReadingStatus.READ, List.of());
        createBook("Book 2", "Author", ReadingStatus.UNREAD, List.of());
        createBook("Book 3", "Author", ReadingStatus.READ, List.of());

        mockMvc.perform(get("/books").param("status", "read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].status", everyItem(is("READ"))));
    }

    @Test
    void testGetBooks_FilterByTitle() throws Exception {
        createBook("Dune", "Herbert", ReadingStatus.UNREAD, List.of());
        createBook("1984", "Orwell", ReadingStatus.UNREAD, List.of());

        mockMvc.perform(get("/books").param("title", "dune"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Dune"));
    }

    @Test
    void testGetBooks_FilterByAuthor() throws Exception {
        createBook("Book 1", "Frank Herbert", ReadingStatus.UNREAD, List.of());
        createBook("Book 2", "George Orwell", ReadingStatus.UNREAD, List.of());

        mockMvc.perform(get("/books").param("author", "herbert"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].author").value("Frank Herbert"));
    }

    @Test
    void testGetBooks_FilterByCategory() throws Exception {
        createBook("Book 1", "Author", ReadingStatus.UNREAD, List.of("Fiction"));
        createBook("Book 2", "Author", ReadingStatus.UNREAD, List.of("History"));
        createBook("Book 3", "Author", ReadingStatus.UNREAD, List.of("Fiction", "Adventure"));

        mockMvc.perform(get("/books").param("category", "fiction"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void testGetBooks_MultipleCategoryFilters_OrLogic() throws Exception {
        createBook("Book 1", "Author", ReadingStatus.UNREAD, List.of("Fiction"));
        createBook("Book 2", "Author", ReadingStatus.UNREAD, List.of("History"));
        createBook("Book 3", "Author", ReadingStatus.UNREAD, List.of("Science"));

        mockMvc.perform(get("/books")
                        .param("category", "fiction")
                        .param("category", "history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void testGetBooks_CombinedFilters() throws Exception {
        createBook("Dune", "Frank Herbert", ReadingStatus.READ, List.of("Fiction"));
        createBook("1984", "George Orwell", ReadingStatus.READ, List.of("Fiction"));
        createBook("Sapiens", "Yuval Harari", ReadingStatus.UNREAD, List.of("History"));

        mockMvc.perform(get("/books")
                        .param("status", "READ")
                        .param("category", "Fiction"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void testGetBooks_SortByAuthorDesc() throws Exception {
        createBook("Book 1", "Alpha Author", ReadingStatus.UNREAD, List.of());
        createBook("Book 2", "Zulu Author", ReadingStatus.UNREAD, List.of());
        createBook("Book 3", "Beta Author", ReadingStatus.UNREAD, List.of());

        mockMvc.perform(get("/books")
                        .param("sortBy", "author")
                        .param("order", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].author").value("Zulu Author"))
                .andExpect(jsonPath("$.content[1].author").value("Beta Author"))
                .andExpect(jsonPath("$.content[2].author").value("Alpha Author"));
    }

    @Test
    void testGetBooks_Pagination() throws Exception {
        for (int i = 1; i <= 25; i++) {
            createBook("Book " + i, "Author", ReadingStatus.UNREAD, List.of());
        }

        // Page 0
        mockMvc.perform(get("/books").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));

        // Page 1
        mockMvc.perform(get("/books").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.page").value(1));
    }

    @Test
    void testGetBooks_InvalidStatus_Returns400() throws Exception {
        mockMvc.perform(get("/books").param("status", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    // ========== POST /books Tests ==========

    @Test
    void testCreateBook_WithStatusAndCategories() throws Exception {
        Map<String, Object> request = Map.of(
                "title", "Dune",
                "author", "Frank Herbert",
                "status", "READING",
                "categories", List.of("Fiction", "Science Fiction")
        );

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.author").value("Frank Herbert"))
                .andExpect(jsonPath("$.status").value("READING"))
                .andExpect(jsonPath("$.categories", hasSize(2)))
                .andExpect(jsonPath("$.categories", containsInAnyOrder("Fiction", "Science Fiction")))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void testCreateBook_WithoutStatusAndCategories_AppliesDefaults() throws Exception {
        Map<String, Object> request = Map.of(
                "title", "Test Book",
                "author", "Test Author"
        );

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("UNREAD"))
                .andExpect(jsonPath("$.categories", hasSize(0)));
    }

    @Test
    void testCreateBook_BlankTitle_Returns400() throws Exception {
        Map<String, Object> request = Map.of(
                "title", "",
                "author", "Author"
        );

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testCreateBook_MissingTitle_Returns400() throws Exception {
        Map<String, Object> request = Map.of("author", "Author");

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testCreateBook_MalformedJson_Returns400() throws Exception {
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testCreateBook_InvalidStatus_Returns400() throws Exception {
        Map<String, Object> request = Map.of(
                "title", "Book",
                "author", "Author",
                "status", "INVALID_STATUS"
        );

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testCreateBook_CategoryTooLong_Returns400() throws Exception {
        String longCategory = "a".repeat(51);
        Map<String, Object> request = Map.of(
                "title", "Book",
                "author", "Author",
                "categories", List.of(longCategory)
        );

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testCreateBook_BlankCategory_Returns400() throws Exception {
        Map<String, Object> request = Map.of(
                "title", "Book",
                "author", "Author",
                "categories", List.of(" ")
        );

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    // ========== PATCH /books/{id}/status Tests ==========

    @Test
    void testUpdateStatus_Success() throws Exception {
        Book book = createBook("Book", "Author", ReadingStatus.UNREAD, List.of());

        Map<String, String> request = Map.of("status", "READ");

        mockMvc.perform(patch("/books/{id}/status", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(book.getId()))
                .andExpect(jsonPath("$.status").value("READ"))
                .andExpect(jsonPath("$.title").value("Book")); // other fields unchanged
    }

    @Test
    void testUpdateStatus_InvalidStatus_Returns400() throws Exception {
        Book book = createBook("Book", "Author", ReadingStatus.UNREAD, List.of());

        Map<String, String> request = Map.of("status", "INVALID");

        mockMvc.perform(patch("/books/{id}/status", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testUpdateStatus_MissingStatus_Returns400() throws Exception {
        mockMvc.perform(patch("/books/{id}/status", "book-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testUpdateStatus_BookNotFound_Returns404() throws Exception {
        Map<String, String> request = Map.of("status", "READ");

        mockMvc.perform(patch("/books/{id}/status", "non-existent-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("no book present"));
    }

    // ========== PUT /books/{id} Tests ==========

    @Test
    void testUpdateBook_Author() throws Exception {
        Book book = createBook("Book", "Original Author", ReadingStatus.UNREAD, List.of());

        Map<String, Object> request = Map.of(
                "title", "Attempted title change",
                "author", "Updated Author"
        );

        mockMvc.perform(put("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Updated Author"))
                .andExpect(jsonPath("$.title").value("Book")); // title unchanged
    }

    @Test
    void testUpdateBook_StatusAndCategories() throws Exception {
        Book book = createBook("Book", "Author", ReadingStatus.UNREAD, List.of("Old"));

        Map<String, Object> request = Map.of(
                "status", "READ",
                "categories", List.of("New", "Categories")
        );

        mockMvc.perform(put("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READ"))
                .andExpect(jsonPath("$.categories", hasSize(2)))
                .andExpect(jsonPath("$.categories", containsInAnyOrder("New", "Categories")));
    }

    @Test
    void testUpdateBook_BlankAuthor_Returns400() throws Exception {
        Book book = createBook("Book", "Author", ReadingStatus.UNREAD, List.of());

        Map<String, Object> request = Map.of("author", "");

        mockMvc.perform(put("/books/{id}", book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("please check the request payload"));
    }

    @Test
    void testUpdateBook_BookNotFound_Returns404() throws Exception {
        Map<String, Object> request = Map.of("author", "Author");

        mockMvc.perform(put("/books/{id}", "non-existent-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("no book present"));
    }

    // ========== GET /categories Tests ==========

    @Test
    void testGetCategories_ReturnsUniqueSorted() throws Exception {
        createBook("Book 1", "Author", ReadingStatus.UNREAD, List.of("Fiction", "Adventure"));
        createBook("Book 2", "Author", ReadingStatus.UNREAD, List.of("History"));
        createBook("Book 3", "Author", ReadingStatus.UNREAD, List.of("Fiction")); // duplicate

        mockMvc.perform(get("/books/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$", containsInRelativeOrder("Adventure", "Fiction", "History")));
    }

    @Test
    void testGetCategories_Empty() throws Exception {
        mockMvc.perform(get("/books/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ========== Helper Methods ==========

    private Book createBook(String title, String author, ReadingStatus status, List<String> categories) {
        Book book = new Book(title, author);
        book.setStatus(status);
        book.setCategories(new java.util.ArrayList<>(categories));
        return bookRepository.save(book);
    }

    // ========== US-102 Tests (merged from main): delete, duplicate ==========

    @Test
    void testDeleteBook_Existing_Returns204() throws Exception {
        Book book = createBook("Dune", "Frank Herbert", ReadingStatus.UNREAD, List.of());

        mockMvc.perform(delete("/books/{id}", book.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/books"))
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void testDeleteBook_Missing_Returns404() throws Exception {
        mockMvc.perform(delete("/books/{id}", "missing-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("no book present"));
    }

    @Test
    void testCreateBook_Duplicate_Returns400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("title", "Dune", "author", "Frank Herbert"));
        mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        String dup = objectMapper.writeValueAsString(Map.of("title", "dune", "author", "frank herbert"));
        mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(dup))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("record already exist"));
    }
}
