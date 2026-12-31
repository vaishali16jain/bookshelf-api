# Implementation Plan

## US-103 — Enhanced bookshelf with status, sorting, pagination, and categories

**Input:** `docs/architecture.md` (US-103 section), `docs/design-review.md` (US-103, APPROVED)  
**Output:** Ordered, dependency-aware task list for implementation

### Task Breakdown

Tasks are ordered by dependency: foundational pieces (models, enums, DTOs) → data layer (migration, repository) → business layer (service) → API layer (controller) → error handling → tests → documentation.

---

#### **Phase 1: Foundation (Models, Enums, DTOs)**

**Task 1.1: Create ReadingStatus enum**
- **Description:** Create `model/ReadingStatus.java` enum with values `UNREAD`, `READING`, `READ`
- **Dependencies:** [no deps]
- **Deliverable:** Enum file with three values
- **Notes:** Foundation for Book entity; used across service/controller/repository

**Task 1.2: Update Book entity with new fields**
- **Description:** 
  - Add `status` field: `@Enumerated(EnumType.STRING)`, `@Column(nullable = false)`, default `UNREAD`
  - Add `categories` field: `@ElementCollection`, `@CollectionTable(name = "book_categories")`, `List<String>` or `Set<String>`
  - Add `createdAt` field: `@CreatedDate`, `@Column(nullable = false, updatable = false)`, `LocalDateTime`
  - Add getters/setters for all new fields
- **Dependencies:** Task 1.1 (ReadingStatus enum)
- **Deliverable:** Updated `Book.java` with three new fields
- **Notes:** Requires `@EntityListeners(AuditingEntityListener.class)` on class for `@CreatedDate`

**Task 1.3: Enable JPA Auditing**
- **Description:** Add `@EnableJpaAuditing` annotation to `BookshelfApplication.java` or create separate `@Configuration` class
- **Dependencies:** Task 1.2 (Book entity with @CreatedDate)
- **Deliverable:** JPA Auditing enabled in Spring context
- **Notes:** Required for automatic `createdAt` population

**Task 1.4: Create PagedResponse DTO**
- **Description:** 
  - Create `dto/PagedResponse.java` generic class
  - Fields: `List<T> content`, `int page`, `int size`, `long totalElements`, `int totalPages`
  - Constructor accepting Spring's `Page<T>` and mapping function
  - Getters for all fields
- **Dependencies:** [no deps]
- **Deliverable:** Generic DTO for paginated responses
- **Notes:** Used by controller to wrap paginated book results

**Task 1.5: Create/Update BookResponse DTO**
- **Description:** 
  - Create or update `dto/BookResponse.java` (if exists)
  - Fields: `Long id`, `String title`, `String author`, `ReadingStatus status`, `List<String> categories`, `LocalDateTime createdAt`
  - Static factory method: `fromEntity(Book book)` for entity → DTO mapping
  - Getters for all fields
- **Dependencies:** Task 1.1 (ReadingStatus enum)
- **Deliverable:** DTO representing Book in API responses
- **Notes:** Manual mapping (no MapStruct/ModelMapper per design review deferral)

---

#### **Phase 2: Data Layer (Migration, Repository)**

**Task 2.1: Add Flyway dependency**
- **Description:** Add `spring-boot-starter-flyway` to `pom.xml` dependencies section
- **Dependencies:** [no deps]
- **Deliverable:** Flyway on classpath
- **Notes:** Enables versioned database migrations

**Task 2.2: Create Flyway migration script V2__add_us103_fields.sql**
- **Description:** 
  - Create `src/main/resources/db/migration/V2__add_us103_fields.sql`
  - Add `status` column: `ALTER TABLE book ADD COLUMN status VARCHAR(10) NOT NULL DEFAULT 'UNREAD';`
  - Add `created_at` column: `ALTER TABLE book ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;`
  - Create `book_categories` table: `CREATE TABLE book_categories (book_id BIGINT NOT NULL, category VARCHAR(50) NOT NULL, FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE);`
  - Add index: `CREATE INDEX idx_book_categories_lower_category ON book_categories(LOWER(category));`
  - Backfill existing records (if needed): `UPDATE book SET status = 'UNREAD', created_at = CURRENT_TIMESTAMP WHERE status IS NULL;`
- **Dependencies:** Task 2.1 (Flyway dependency)
- **Deliverable:** Migration script file
- **Notes:** Runs automatically on application startup; ensure H2 syntax compatibility

**Task 2.3: Update BookRepository with pagination support**
- **Description:** 
  - Modify `repository/BookRepository.java` to extend `JpaSpecificationExecutor<Book>` (in addition to existing `JpaRepository<Book, Long>`)
  - Add method: `Page<Book> findAll(Specification<Book> spec, Pageable pageable);` (inherited from JpaSpecificationExecutor)
- **Dependencies:** Task 1.2 (Book entity updated)
- **Deliverable:** Repository supporting dynamic filtering and pagination
- **Notes:** `JpaSpecificationExecutor` provides `findAll(Specification, Pageable)` out of the box

**Task 2.4: Create BookSpecifications utility class**
- **Description:** 
  - Create `repository/BookSpecifications.java` utility class with static methods returning `Specification<Book>`
  - Methods:
    - `titleContains(String title)` → case-insensitive `LIKE` on title
    - `authorContains(String author)` → case-insensitive `LIKE` on author
    - `statusEquals(ReadingStatus status)` → exact match on status
    - `categoryIn(List<String> categories)` → join `book_categories`, `LOWER(category) IN (...)` for OR logic
  - Method: `combineWithAnd(Specification<Book>... specs)` → combines multiple specs with AND
- **Dependencies:** Task 1.1 (ReadingStatus enum), Task 1.2 (Book entity)
- **Deliverable:** Reusable query specifications for filtering
- **Notes:** Encapsulates JPA Criteria API logic; testable in isolation

**Task 2.5: Add custom query for distinct categories**
- **Description:** 
  - Add method to `BookRepository`: `@Query("SELECT DISTINCT bc FROM Book b JOIN b.categories bc ORDER BY LOWER(bc)")` → `List<String> findAllDistinctCategories();`
  - Alternative: use native query if JPQL doesn't support `LOWER()` in `ORDER BY`
- **Dependencies:** Task 1.2 (Book entity with categories), Task 2.3 (Repository updated)
- **Deliverable:** Repository method returning all unique categories, sorted case-insensitively
- **Notes:** Used by `GET /categories` endpoint

---

#### **Phase 3: Business Layer (Service)**

**Task 3.1: Create or update BookService with filtering, sorting, pagination**
- **Description:** 
  - Create `service/BookService.java` (if doesn't exist) or update existing
  - Method: `Page<Book> findBooks(String title, String author, ReadingStatus status, List<String> categories, String sortBy, String order, int page, int size)`
    - Validate and clamp `page` (negative → 0), `size` (clamp to [1, 100], default 20)
    - Build `Specification<Book>` using `BookSpecifications` utility, combining filters with AND
    - Build `Pageable` from `page`, `size`, `sortBy` (default "title"), `order` (default "asc")
    - Call `bookRepository.findAll(specification, pageable)`
    - Return `Page<Book>`
  - Validation: `sortBy` must be in `["title", "author", "createdAt", "status"]`, default to "title" if invalid
  - Validation: `order` must be "asc" or "desc" (case-insensitive), default to "asc" if invalid
- **Dependencies:** Task 2.3 (Repository with Specification support), Task 2.4 (BookSpecifications)
- **Deliverable:** Service method for filtered, sorted, paginated book retrieval
- **Notes:** Core business logic for `GET /books` endpoint

**Task 3.2: Add BookService.updateStatus method**
- **Description:** 
  - Method: `Book updateStatus(Long id, ReadingStatus status)`
  - Fetch book by id, throw `BookNotFoundException` if not found
  - Update `book.setStatus(status)`, save via repository
  - Return updated book
- **Dependencies:** Task 1.1 (ReadingStatus enum), existing repository
- **Deliverable:** Service method for status-only updates
- **Notes:** Used by `PATCH /books/{id}/status` endpoint

**Task 3.3: Update BookService.updateBook to accept status and categories**
- **Description:** 
  - Modify existing `updateBook(Long id, ...)` method (or create if doesn't exist)
  - Accept parameters: `Long id`, `String author`, `ReadingStatus status`, `List<String> categories`
  - Validate categories: each 1-50 chars, non-blank, throw `InvalidBookException` if invalid
  - Fetch book, update fields (`author`, `status`, `categories`), save
  - `title` remains immutable (do not update)
  - Return updated book
- **Dependencies:** Task 1.1 (ReadingStatus enum), Task 1.2 (Book entity with categories)
- **Deliverable:** Service method for multi-field updates via `PUT /books/{id}`
- **Notes:** Category validation happens here (service layer per design review)

**Task 3.4: Update BookService.createBook to accept status and categories**
- **Description:** 
  - Modify existing `createBook(...)` method
  - Accept parameters: `String title`, `String author`, `ReadingStatus status`, `List<String> categories`
  - Default `status` to `UNREAD` if null
  - Default `categories` to empty list if null
  - Validate categories: each 1-50 chars, non-blank, throw `InvalidBookException` if invalid
  - Existing validation: title/author required, max 255 chars, duplicate check
  - Save and return book
- **Dependencies:** Task 1.1 (ReadingStatus enum), Task 1.2 (Book entity)
- **Deliverable:** Service method for creating books with new fields
- **Notes:** Extends US-102 `POST /books` with optional fields

**Task 3.5: Add BookService.getAllCategories method**
- **Description:** 
  - Method: `List<String> getAllCategories()`
  - Call `bookRepository.findAllDistinctCategories()`
  - Return sorted list of unique categories
- **Dependencies:** Task 2.5 (Repository method for distinct categories)
- **Deliverable:** Service method for category list retrieval
- **Notes:** Used by `GET /categories` endpoint

---

#### **Phase 4: API Layer (Controller)**

**Task 4.1: Update BookController.getBooks with new parameters**
- **Description:** 
  - Modify `GET /books` endpoint signature
  - Add `@RequestParam` parameters: `String title`, `String author`, `String status`, `List<String> category`, `String sortBy`, `String order`, `Integer page`, `Integer size` (all optional)
  - Parse `status` string → `ReadingStatus` enum (case-insensitive via `ReadingStatus.valueOf(status.toUpperCase())`), catch `IllegalArgumentException` and throw `InvalidBookException`
  - Call `bookService.findBooks(title, author, statusEnum, category, sortBy, order, page, size)`
  - Map `Page<Book>` → `PagedResponse<BookResponse>` using `BookResponse.fromEntity` for each book
  - Return `ResponseEntity<PagedResponse<BookResponse>>` with `200 OK`
- **Dependencies:** Task 3.1 (BookService.findBooks), Task 1.4 (PagedResponse), Task 1.5 (BookResponse)
- **Deliverable:** Enhanced `GET /books` endpoint with filtering, sorting, pagination
- **Notes:** Breaking change from US-101; response format changes to paginated structure

**Task 4.2: Add BookController.updateStatus endpoint**
- **Description:** 
  - Create `PATCH /books/{id}/status` endpoint
  - Accept `@PathVariable String id`, `@Valid @RequestBody BookStatusRequest` with a `status` field
  - Validate status through Jakarta Bean Validation and parse the accepted string case-insensitively
  - Call `bookService.updateStatus(id, status)`
  - Map `Book` → `BookResponse`
  - Return `ResponseEntity<BookResponse>` with `200 OK`
- **Dependencies:** Task 3.2 (BookService.updateStatus), Task 1.5 (BookResponse)
- **Deliverable:** New endpoint for status-only updates
- **Notes:** Request body: `{"status": "READ"}`

**Task 4.3: Update BookController.updateBook to accept status and categories**
- **Description:** 
  - Modify existing `PUT /books/{id}` endpoint (if exists, or create)
  - Accept `@Valid @RequestBody BookUpdateRequest` with fields: `author`, `status`, `categories` (optional)
  - Validate supplied fields through Jakarta Bean Validation; parse status case-insensitively
  - Call `bookService.updateBook(id, author, status, categories)`
  - Map `Book` → `BookResponse`
  - Return `ResponseEntity<BookResponse>` with `200 OK`
- **Dependencies:** Task 3.3 (BookService.updateBook), Task 1.5 (BookResponse)
- **Deliverable:** Enhanced `PUT /books/{id}` with status and categories support
- **Notes:** `title` remains immutable

**Task 4.4: Update BookController.createBook to accept status and categories**
- **Description:** 
  - Modify existing `POST /books` endpoint
  - Bind `@Valid @RequestBody BookCreateRequest` with required `title`/`author` and optional `status`/`categories`
  - Validate request fields through Jakarta Bean Validation; parse status case-insensitively
  - Call `bookService.createBook(title, author, status, categories)`
  - Map `Book` → `BookResponse`
  - Return `ResponseEntity<BookResponse>` with `201 Created`
- **Dependencies:** Task 3.4 (BookService.createBook), Task 1.5 (BookResponse)
- **Deliverable:** Enhanced `POST /books` with optional status and categories
- **Notes:** Backward compatible; existing clients can omit new fields

**Task 4.5: Add BookController.getAllCategories endpoint**
- **Description:** 
  - Create `GET /categories` endpoint
  - Call `bookService.getAllCategories()`
  - Return `ResponseEntity<List<String>>` with `200 OK`
- **Dependencies:** Task 3.5 (BookService.getAllCategories)
- **Deliverable:** New endpoint returning unique categories
- **Notes:** Returns `[]` if no books have categories

---

#### **Phase 5: Error Handling**

**Task 5.1: Update GlobalExceptionHandler for enum parsing errors**
- **Description:** 
  - Add `@ExceptionHandler(IllegalArgumentException.class)` method
  - Check if exception is from enum parsing (message contains "No enum constant")
  - Return `ResponseEntity` with `400 Bad Request`, body `{"message": "please check the request payload"}`
  - Preserve existing exception handlers
- **Dependencies:** [no deps] (GlobalExceptionHandler exists from US-102)
- **Deliverable:** Handler for invalid enum values returning exact error message per requirements
- **Notes:** Catches `ReadingStatus.valueOf()` failures

**Task 5.2: Verify InvalidBookException handler returns correct message**
- **Description:** 
  - Ensure existing `InvalidBookException` handler (from US-102) returns `{"message": "please check the request payload"}`
  - If not, update handler to return exact message
- **Dependencies:** [no deps]
- **Deliverable:** Consistent error messages for validation failures
- **Notes:** Used for category validation failures

---

#### **Phase 6: Testing**

**Task 6.1: Unit tests for ReadingStatus enum**
- **Description:** 
  - Create `BookServiceTest` or `ReadingStatusTest`
  - Test case-insensitive parsing: `ReadingStatus.valueOf("read".toUpperCase())` → `READ`
  - Test invalid value throws `IllegalArgumentException`
- **Dependencies:** Task 1.1 (ReadingStatus enum)
- **Deliverable:** Unit tests for enum
- **Notes:** Simple tests; validates enum contract

**Task 6.2: Unit tests for BookSpecifications**
- **Description:** 
  - Create `BookSpecificationsTest`
  - Test each specification method: `titleContains`, `authorContains`, `statusEquals`, `categoryIn`
  - Verify case-insensitive matching for title/author/category
  - Verify AND combination of specs
- **Dependencies:** Task 2.4 (BookSpecifications)
- **Deliverable:** Unit tests for query specifications
- **Notes:** May require in-memory H2 or use JPA metamodel mocking

**Task 6.3: Unit tests for BookService filtering, sorting, pagination**
- **Description:** 
  - Create or update `BookServiceTest`
  - Mock `bookRepository.findAll(Specification, Pageable)`
  - Test `findBooks` method:
    - Valid filters applied (verify Specification built correctly)
    - Sort parameter validation (invalid → default "title")
    - Order parameter validation (invalid → default "asc")
    - Page/size clamping (negative page → 0, size > 100 → 100)
    - Multiple category filters (OR logic)
  - Verify `Pageable` constructed with correct page, size, sort
- **Dependencies:** Task 3.1 (BookService.findBooks)
- **Deliverable:** Unit tests for service filtering/sorting/pagination logic
- **Notes:** Core business logic tests; most critical for correctness

**Task 6.4: Unit tests for BookService status and category updates**
- **Description:** 
  - Update `BookServiceTest`
  - Test `updateStatus`: valid status, invalid id (throws BookNotFoundException)
  - Test `updateBook`: valid author/status/categories, category validation (1-50 chars, non-blank)
  - Test `createBook`: defaults (status=UNREAD, categories=[]), category validation
  - Test `getAllCategories`: distinct, sorted case-insensitively
- **Dependencies:** Task 3.2, 3.3, 3.4, 3.5 (BookService methods)
- **Deliverable:** Unit tests for new service methods
- **Notes:** Validation logic must be thoroughly tested

**Task 6.5: Integration tests for BookController endpoints**
- **Description:** 
  - Create or update `BookControllerTest` (MockMvc)
  - Test `GET /books`:
    - No params → page 0, size 20, sorted by title asc (breaking change verified)
    - With filters: title, author, status, category (single and multiple)
    - With sorting: sortBy=author, order=desc
    - With pagination: page=1, size=10
    - Combined: filters + sorting + pagination
    - Invalid status → 400
    - Response structure: `{content, page, size, totalElements, totalPages}`
  - Test `PATCH /books/{id}/status`:
    - Valid status → 200, updated book
    - Invalid status → 400
    - Invalid id → 404
  - Test `PUT /books/{id}`:
    - Update author → 200
    - Update status → 200
    - Update categories → 200
    - Combined updates → 200
    - Invalid category (blank, >50 chars) → 400
    - Invalid id → 404
  - Test `POST /books`:
    - With status and categories → 201
    - Without status (default UNREAD) → 201
    - Without categories (default []) → 201
    - Invalid status → 400
    - Invalid categories → 400
  - Test `GET /categories`:
    - Returns unique categories, sorted
    - Empty when no books have categories
- **Dependencies:** Task 4.1, 4.2, 4.3, 4.4, 4.5 (Controller endpoints)
- **Deliverable:** Integration tests for all enhanced/new endpoints
- **Notes:** Use MockMvc; verify request/response contracts

**Task 6.6: Integration tests for database migration**
- **Description:** 
  - Create test to verify Flyway migration runs successfully
  - Start application with H2 database
  - Verify `book` table has `status`, `created_at` columns
  - Verify `book_categories` table exists with foreign key
  - Verify index `idx_book_categories_lower_category` exists
  - Insert test book, verify defaults applied
- **Dependencies:** Task 2.2 (Flyway migration script)
- **Deliverable:** Test validating migration correctness
- **Notes:** Can be manual test or automated with `@Sql` test annotation

**Task 6.7: Performance test for category filtering**
- **Description:** 
  - Create test with 1000+ books, various categories
  - Execute `GET /books?category=Fiction` and measure response time
  - Verify query uses index (check query plan or logs)
  - Assert response time < acceptable threshold (e.g., 500ms)
- **Dependencies:** Task 2.2 (migration with index), Task 4.1 (GET /books endpoint)
- **Deliverable:** Performance test validating category filter efficiency with large dataset
- **Notes:** Validates non-functional requirement (1000+ books performant); may be manual test

**Task 6.8: Functional/UI tests for US-103 features**
- **Description:** 
  - Update or create functional tests (REST Assured + Selenium, TestNG)
  - Scenarios:
    - Create book with status and categories, verify via UI
    - Filter books by status in UI
    - Sort books by author/createdAt in UI
    - Paginate through book list
    - Update book status via PATCH, verify in GET
    - View all categories via GET /categories
  - Verify UI displays new fields correctly
- **Dependencies:** All implementation tasks complete
- **Deliverable:** End-to-end functional tests covering US-103 features
- **Notes:** Extends existing `BookApiFunctionalTest` from US-102

---

#### **Phase 7: Documentation**

**Task 7.1: Update CHANGELOG.md with US-103 entry**
- **Description:** 
  - Add `## [Unreleased] — US-103: Enhanced bookshelf` section
  - Document added features:
    - Reading status tracking (UNREAD/READING/READ)
    - Sorting by title, author, createdAt, status
    - Pagination (page, size, metadata)
    - Categories (array field, GET /categories endpoint)
    - Timestamps (createdAt auto-populated)
  - Document breaking change: `GET /books` response format now paginated `{content, page, size, ...}` instead of flat array `[...]`
  - Migration notes: Existing clients must update to handle paginated response
  - Document known limitation: Sorting by status is alphabetical (READ, READING, UNREAD), not logical order
- **Dependencies:** All implementation tasks complete
- **Deliverable:** CHANGELOG entry documenting US-103 changes and breaking change
- **Notes:** Critical for communicating API changes to consumers

**Task 7.2: Update README.md with new API examples**
- **Description:** 
  - Add examples for new query parameters:
    ```bash
    curl "localhost:8080/books?status=READ&sortBy=author&order=desc&page=0&size=10"
    curl -X POST localhost:8080/books -H "Content-Type: application/json" \
      -d '{"title":"Dune","author":"Frank Herbert","status":"UNREAD","categories":["Fiction","Science Fiction"]}'
    curl -X PATCH localhost:8080/books/1/status -H "Content-Type: application/json" \
      -d '{"status":"READ"}'
    curl localhost:8080/categories
    ```
  - Document response format change (paginated structure)
- **Dependencies:** All implementation tasks complete
- **Deliverable:** Updated README with US-103 API usage examples
- **Notes:** Helps onboarding and testing

**Task 7.3: Update docs/implementation.md with implementation notes**
- **Description:** 
  - Create or update `docs/implementation.md`
  - Document implementation decisions:
    - Flyway used for migration
    - Service layer handles all validation
    - IN clause used for multiple category filters
    - Manual DTO mapping (no MapStruct)
    - JPA Auditing for createdAt
  - Document any deviations from architecture (if any)
- **Dependencies:** All implementation tasks complete
- **Deliverable:** Implementation documentation
- **Notes:** Captures as-built decisions for future reference

---

### Task Dependency Summary

**Foundation tasks (1.x)** have no dependencies; build models first.  
**Data layer (2.x)** depends on foundation; build repository capabilities.  
**Service layer (3.x)** depends on data layer; encapsulates business logic.  
**API layer (4.x)** depends on service layer; exposes HTTP endpoints.  
**Error handling (5.x)** can be done anytime; enhances API layer.  
**Testing (6.x)** depends on all implementation phases; validates correctness.  
**Documentation (7.x)** depends on completion; communicates changes.

### Critical Path

1. Task 1.1 (ReadingStatus) → Task 1.2 (Book entity) → Task 1.3 (JPA Auditing)
2. Task 2.1 (Flyway dependency) → Task 2.2 (migration script)
3. Task 1.2 → Task 2.3 (Repository) → Task 2.4 (Specifications) → Task 3.1 (Service filtering) → Task 4.1 (Controller GET /books)
4. All implementation → Task 6.x (tests) → Task 7.x (documentation)

### Estimated Effort

- **Phase 1 (Foundation):** 5 tasks, ~2-3 hours
- **Phase 2 (Data Layer):** 5 tasks, ~3-4 hours
- **Phase 3 (Business Layer):** 5 tasks, ~4-5 hours
- **Phase 4 (API Layer):** 5 tasks, ~3-4 hours
- **Phase 5 (Error Handling):** 2 tasks, ~1 hour
- **Phase 6 (Testing):** 8 tasks, ~6-8 hours
- **Phase 7 (Documentation):** 3 tasks, ~1-2 hours

**Total estimated effort:** ~20-27 hours

### Request Validation Follow-up

The completed API layer uses `BookCreateRequest`, `BookUpdateRequest`, and `BookStatusRequest` records with `@Valid` and Jakarta Bean Validation. Validation errors and unreadable JSON map to the existing generic 400 response. This is an internal binding/validation change only: endpoint paths, US-103 fields, response DTOs, pagination behavior, and persistence remain unchanged.

### Risks and Blockers

- **Blocker:** Task 2.2 (Flyway migration) must be correct on first run; test thoroughly in local H2 before committing
- **Risk:** Category filtering performance depends on index (Task 2.2); verify with Task 6.7 (performance test)
- **Risk:** Breaking change (Task 4.1) may require UI updates not in scope; verify UI handles paginated response
- **Dependency:** JPA Auditing (Task 1.3) must be enabled before testing createdAt population

### Next Steps

1. Begin implementation with Phase 1 (Foundation tasks 1.1-1.5)
2. Commit after each phase completes
3. Run tests after each phase to catch issues early
4. Update CHANGELOG before final commit
