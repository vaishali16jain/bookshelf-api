
# Architecture

- Framework: Spring Boot with `spring-boot-starter-web`
- Persistence: Spring Data JPA with an embedded file-based H2 database
- Storage location: `./data/bookshelf`
- Endpoints: `GET /books`, `POST /books`

## US-103 — Enhanced bookshelf with status, sorting, pagination, and categories

### Affected Components

**Book Entity (`model/Book.java`)**
- Add `status` field: enum (`ReadingStatus.UNREAD`, `ReadingStatus.READING`, `ReadingStatus.READ`)
- Add `categories` field: `@ElementCollection` with `List<String>` or `Set<String>` mapped to a join table
- Add `createdAt` field: `LocalDateTime` with `@CreatedDate` annotation (requires `@EnableJpaAuditing`)
- Enum definition: new `model/ReadingStatus.java` enum with `UNREAD`, `READING`, `READ` values

**Repository Layer (`repository/BookRepository.java`)**
- Extend existing interface to support Spring Data JPA's `Pageable` parameter
- Add query methods or specifications for filtering by:
  - `status` (exact match)
  - `category` (case-insensitive membership check in the categories collection)
  - Combined filters with existing `title` and `author` filters
- Leverage Spring Data JPA's `Specification` API or derived query methods for dynamic filtering
- Repository methods return `Page<Book>` instead of `List<Book>` for paginated results

**Service Layer (`service/BookService.java` - new or enhanced)**
- Encapsulate business logic for:
  - **Filtering**: Build dynamic queries combining `title`, `author`, `status`, and `category` filters
  - **Sorting**: Map `sortBy` parameter to entity fields; default to `title` ascending
  - **Pagination**: Construct `Pageable` object from `page`, `size`, `sortBy`, `order` parameters with validation (clamp size to max 100, treat negative page as 0)
  - **Status updates**: Validate status enum values (case-insensitive parsing via `ReadingStatus.valueOf(value.toUpperCase())`)
  - **Category validation**: Ensure each category is 1-50 chars, non-blank (validation happens in service layer before persistence)
  - **Get unique categories**: Query distinct categories across all books, sorted alphabetically (case-insensitive)
- If service layer does not exist yet, introduce it here to keep controller thin and logic testable
- **Validation strategy**: HTTP request DTOs use Jakarta Bean Validation through `@Valid` for request-shape constraints (required title/author, status values, and category elements). `BookService` retains defensive business validation for calls outside the HTTP boundary. The controller maps valid status strings case-insensitively before calling the service.

**Controller Layer (`controller/BookController.java`)**
- Modify `GET /books` signature:
  - Accept query params: `title`, `author`, `status`, `category` (repeatable), `sortBy`, `order`, `page`, `size`
  - Delegate filtering/sorting/pagination to service layer
  - Return `PagedResponse` DTO instead of `List<Book>`
- Add `PUT /books/{id}` endpoint (if not present) to accept `author`, `status`, `categories` updates
- Add `PATCH /books/{id}/status` endpoint to update only `status` field
- Add `GET /categories` endpoint returning `List<String>` of unique categories
- Modify `POST /books` to accept optional `status` and `categories` fields in request body
- Validation: bind request bodies to dedicated DTOs and use `@Valid` with Jakarta Bean Validation; preserve the existing JSON fields and response contract

**Response DTOs (new `dto/` package or inline)**
- `PagedResponse<T>`: wraps `content`, `page`, `size`, `totalElements`, `totalPages`
  - Maps from Spring's `Page<Book>` returned by repository
  - Can be generic or specific (`BookPageResponse`)
- `BookResponse`: includes all fields (`id`, `title`, `author`, `status`, `categories`, `createdAt`)

**Exception Handling (`exception/GlobalExceptionHandler.java`)**
- Handle invalid enum values (e.g., `IllegalArgumentException` from enum parsing) → `400 Bad Request` with message `"please check the request payload"` (exact match per requirements)
- Handle invalid category validation (via custom `InvalidBookException`) → `400 Bad Request` with message `"please check the request payload"`
- Existing handlers for `404 Not Found` remain unchanged (message: `"no book present"`)

**Configuration**
- Enable JPA Auditing: add `@EnableJpaAuditing` to main application class or configuration class to auto-populate `createdAt`

**Database Migration (`src/main/resources/db/migration/V2__add_us103_fields.sql` - Flyway)**
- Add `status` column to `book` table: `VARCHAR(10) NOT NULL DEFAULT 'UNREAD'`
- Add `created_at` column to `book` table: `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`
- Create `book_categories` join table: `book_id BIGINT`, `category VARCHAR(50)`, foreign key to `book(id)`
- Add index on `book_categories.category` for case-insensitive filtering performance: `CREATE INDEX idx_book_categories_lower_category ON book_categories(LOWER(category))`
- Backfill existing books: set `status = 'UNREAD'` and `created_at = CURRENT_TIMESTAMP` for all existing records (defaults handle new inserts, but explicit backfill ensures consistency)
- **Migration tool**: Use Flyway (add `spring-boot-starter-flyway` dependency to `pom.xml`)

### Data Flow

**Example: `GET /books?author=Herbert&status=READ&category=Fiction&sortBy=createdAt&order=desc&page=0&size=10`**

1. **Controller** receives request, extracts query params (`author`, `status`, `category`, `sortBy`, `order`, `page`, `size`)
2. **Controller** validates and parses:
   - `status` → `ReadingStatus` enum (case-insensitive)
   - `sortBy`, `order` → validated against allowed values
   - `page`, `size` → clamped/defaulted as per requirements
3. **Controller** calls `bookService.findBooks(filters, pageable)`
4. **Service** constructs:
   - `Specification<Book>` or dynamic query combining:
     - `author` contains "Herbert" (case-insensitive)
     - `status` equals `READ`
     - `categories` contains "Fiction" (case-insensitive) - **Implementation note**: For multiple category filters, use `IN` clause on join table: `JOIN book_categories bc ON b.id = bc.book_id WHERE LOWER(bc.category) IN (:categories)` to handle OR logic efficiently
   - `Pageable` object: page 0, size 10, sort by `createdAt` descending
5. **Service** calls `bookRepository.findAll(specification, pageable)` → returns `Page<Book>`
6. **Service** returns `Page<Book>` to controller
7. **Controller** maps `Page<Book>` → `PagedResponse<BookResponse>` DTO
8. **Controller** responds `200 OK` with JSON body containing `content`, `page`, `size`, `totalElements`, `totalPages`

**Example: `PATCH /books/{id}/status` with `{"status": "READ"}`**

1. **Controller** receives request, extracts `{id}` and request body
2. **Controller** validates `status` value (enum, case-insensitive) → parse to `ReadingStatus.READ`
3. **Controller** calls `bookService.updateStatus(id, status)`
4. **Service** fetches book by `id` from repository
   - If not found → throw `BookNotFoundException` → `404 Not Found`
5. **Service** updates `book.setStatus(status)` and saves via repository
6. **Service** returns updated `Book` entity
7. **Controller** maps `Book` → `BookResponse` DTO
8. **Controller** responds `200 OK` with updated book JSON

**Example: `GET /categories`**

1. **Controller** receives request (no params)
2. **Controller** calls `bookService.getAllCategories()`
3. **Service** queries repository for distinct categories across all books (custom query: `SELECT DISTINCT category FROM book_categories ORDER BY LOWER(category)` or via JPA Criteria API)
4. **Service** returns `List<String>` of unique categories, sorted case-insensitively
5. **Controller** responds `200 OK` with JSON array `["Fiction", "History", "Science"]`

### Component Responsibilities

- **Book entity**: Data model with JPA annotations; no business logic
- **ReadingStatus enum**: Defines allowed status values
- **BookRepository**: Data access; leverages Spring Data JPA for query generation and pagination
- **BookService** (new or enhanced): Business logic for filtering, sorting, pagination, validation, and category aggregation. Keeps controller thin and logic testable in isolation.
- **BookController**: HTTP request/response handling; delegates to service; maps entities to DTOs
- **PagedResponse DTO**: Encapsulates paginated response format
- **BookResponse DTO**: Serializes book entity with all fields for API consumers
- **GlobalExceptionHandler**: Centralized error handling for validation failures and not-found cases

### Design Decisions

1. **Service layer introduction**: If not present, introduce `BookService` to encapsulate filtering, sorting, pagination, and validation logic. This keeps `BookController` focused on HTTP concerns and makes business logic unit-testable without Spring context.

2. **Pagination via Spring Data JPA `Pageable`**: Leverage built-in `Pageable` abstraction instead of manual offset/limit logic. Repository methods return `Page<Book>`, which includes pagination metadata.

3. **Dynamic filtering via Specifications**: Use Spring Data JPA `Specification` to build dynamic queries combining multiple optional filters. Alternative: derived query methods for each filter combination (not scalable with 4+ filter dimensions).

4. **Categories as `@ElementCollection`**: Store categories in a separate join table (`book_categories`) managed by JPA. Alternative: JSON column or delimited string in `categories` field (less queryable, not normalized).

5. **Enum for `status`**: Type-safe, enforced at compile-time and database level. Alternative: string with validation (more error-prone).

6. **Case-insensitive category matching**: Query using `LOWER(category) IN (LOWER(:param1), LOWER(:param2), ...)` for multiple category filters (OR logic). Single category uses `LOWER(category) = LOWER(:param)`. Category storage preserves original case. Database index on `LOWER(category)` ensures performance with 1000+ books.

7. **DTO for paginated response**: Decouple API contract from Spring's `Page<T>` structure. Allows future changes without breaking clients.

8. **`createdAt` via JPA Auditing**: Use `@CreatedDate` and `@EnableJpaAuditing` to auto-populate timestamp on insert. Alternative: manual `@PrePersist` hook (more boilerplate).

9. **Backward compatibility**: `GET /books` with no params defaults to paginated response (page 0, size 20). This is a **breaking change** if US-101 clients expect all books unpaginated. **Decision**: Accept breaking change and document in CHANGELOG with migration notes. Versioning (`/v2/books`) adds unnecessary complexity for a learning project.

10. **Data migration via Flyway**: Use Flyway for schema versioning and data migration. Add columns with defaults, create join table, add performance index, and backfill existing records. Ensures zero-downtime upgrade path and repeatable deployments.

### Testability

- **Service layer**: Unit tests with mocked repository can verify filtering logic, pagination construction, validation rules, and category aggregation without database or HTTP context.
- **Repository layer**: Integration tests with in-memory H2 can verify query correctness, case-insensitive matching, and pagination accuracy.
- **Controller layer**: Integration tests with MockMvc can verify endpoint behavior, parameter parsing, DTO mapping, and error responses.
- **End-to-end**: Functional tests (REST Assured, Selenium) can verify combined queries, pagination metadata, and UI interactions.

### Risks and Mitigations

1. **Breaking change** ✅ **ACCEPTED**: Paginated response format differs from US-101's flat array. If existing clients depend on `GET /books` returning `[...]` directly, they will break.
   - **Decision**: Accept breaking change; document in CHANGELOG with migration notes
   - **Tracking**: Add CHANGELOG entry in implementation phase
   
2. **Category query performance** ✅ **MITIGATED**: Filtering by category with case-insensitive matching on a join table could cause performance issues with 1000+ books.
   - **Decision**: Add database index on `LOWER(category)` in Flyway migration script
   - **Tracking**: Included in migration script (see Database Migration section)

3. **Sorting by `status` enum** ✅ **ACCEPTED**: Database stores enum as string. String sort is alphabetical (`READ`, `READING`, `UNREAD`), not logical order (`UNREAD` → `READING` → `READ`).
   - **Decision**: Accept alphabetical sort for US-103; defer custom sort order to future story if users complain
   - **Tracking**: Document as known limitation in CHANGELOG

4. **Multiple category filter semantics** ✅ **CLARIFIED**: OR condition between `category` params (`?category=Fiction&category=History` → books with Fiction OR History) requires efficient query.
   - **Decision**: Use `IN` clause on join table: `WHERE LOWER(bc.category) IN (:categories)` instead of complex `Specification` with `OR` predicates
   - **Tracking**: Documented in Data Flow section

5. **Migration** ✅ **RESOLVED**: Existing books in database (from US-101) need default `status` (`UNREAD`), empty `categories`, and backfilled `createdAt`.
   - **Decision**: Flyway migration script with column defaults, join table creation, index, and explicit backfill
   - **Tracking**: See Database Migration section above

## Request DTO and Validation Amendment

- `POST /books`, `PUT /books/{id}`, and `PATCH /books/{id}/status` bind to dedicated request DTOs rather than untyped maps.
- Jakarta Bean Validation checks title/author lengths and required text on create, optional update text when present, allowed case-insensitive status strings, and each category element (non-blank, at most 50 characters).
- Invalid DTOs and malformed JSON retain the established `400 Bad Request` body: `{"message":"please check the request payload"}`.
- DTO conversion does not change endpoint paths, request field names, response DTOs, or `GET /books` pagination/metadata. `BookResponse` continues to include `id`, `title`, `author`, `status`, `categories`, and `createdAt`.
- `BookService` validation remains as a guard for non-HTTP callers; request validation is performed at the controller boundary.
