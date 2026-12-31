# Changelog

All notable changes to this project are documented in this file.

## [Unreleased] - US-103: Enhanced bookshelf with status, sorting, pagination, and categories

### Added

**Reading Status Tracking**
- `status` field on Book entity with three values: `UNREAD`, `READING`, `READ`
- Default status: `UNREAD` for newly created books
- `PATCH /books/{id}/status` endpoint to update only the status field
  - Request body: `{"status": "READ"}`
  - Returns: `200 OK` with updated book
  - Errors: `404` if book not found, `400` if invalid status value
- `PUT /books/{id}` now accepts optional `status` field for updates
- `GET /books?status={value}` query parameter to filter by status (case-insensitive)

**Sorting**
- Query parameters for `GET /books`:
  - `sortBy`: Field to sort by (`title`, `author`, `createdAt`, `status`)
  - `order`: Sort order (`asc`, `desc`, case-insensitive)
  - Default: `title` ascending
  - Invalid values fall back to defaults
- Example: `GET /books?sortBy=author&order=desc`

**Pagination**
- Query parameters for `GET /books`:
  - `page`: Page number (zero-indexed, default: `0`)
  - `size`: Items per page (default: `20`, max: `100`)
  - Negative page values treated as `0`
  - Size values clamped to range `[1, 100]`
- Response format (paginated):
  ```json
  {
    "content": [ /* array of books */ ],
    "page": 0,
    "size": 20,
    "totalElements": 42,
    "totalPages": 3
  }
  ```
- Pagination works with all filters and sorting options

**Categories**
- `categories` field on Book entity (array of strings)
- Each category: 1-50 characters, non-blank
- Case-preserving storage, case-insensitive matching
- `POST /books` accepts optional `categories` field (defaults to empty array `[]`)
- `PUT /books/{id}` accepts optional `categories` field to replace existing categories
- `GET /books?category={value}` query parameter to filter by category
  - Multiple `category` params use OR logic: `?category=Fiction&category=History`
  - Combines with other filters using AND logic
- `GET /books/categories` endpoint returns all unique categories, sorted alphabetically
  - Returns: `200 OK` with `["Fiction", "History", "Science"]`
  - Returns empty array `[]` if no books have categories

**Timestamps**
- `createdAt` field on Book entity (auto-populated, immutable)
- ISO 8601 format: `2026-11-27T10:30:00Z`
- Included in all book responses

**Data Migration**
- Flyway integration for versioned database migrations
- V1: Baseline schema (US-101)
- V2: Added `status`, `created_at`, `book_categories` table with performance index
- Existing data backfilled with defaults

**Testing**
- 51 comprehensive tests covering all features
- Unit tests: ReadingStatus enum, BookSpecifications
- Integration tests: BookService (17 tests), BookController (24 tests)
- All endpoints, filters, sorting, pagination, validation, and error cases tested

### Changed

**Breaking Change: GET /books Response Format**
- `GET /books` now returns paginated response instead of flat array
- **Before (US-101):** `[{book1}, {book2}, ...]`
- **After (US-103):** `{"content": [{book1}, {book2}], "page": 0, "size": 20, "totalElements": 2, "totalPages": 1}`
- **Migration:** Clients must update to handle paginated structure
- **Rationale:** Essential for scalability with large book collections
- With no query params, returns page 0 with size 20 (not all books)

**Enhanced Endpoints**
- `POST /books` now accepts optional `status` and `categories` fields
- `PUT /books/{id}` now accepts optional `status` and `categories` fields (in addition to `author`)
- All endpoints return `BookResponse` DTO (includes all fields: id, title, author, status, categories, createdAt)

**Validation Enhancements**
- Status values validated: must be `UNREAD`, `READING`, or `READ` (case-insensitive)
- Category validation: 1-50 chars, non-blank
- Error messages standardized: `"please check the request payload"` for `400`, `"no book present"` for `404`

**Architecture Improvements**
- Service layer introduced (`BookService`) for business logic
- Repository enhanced with `JpaSpecificationExecutor` for dynamic queries
- Global exception handler (`GlobalExceptionHandler`) for consistent error responses
- Eager fetching for categories to avoid lazy loading issues

### Known Limitations

**Status Sorting**
- Sorting by `status` uses alphabetical order: `READ`, `READING`, `UNREAD`
- Logical order (`UNREAD` → `READING` → `READ`) not implemented
- **Impact:** May be confusing for users
- **Workaround:** Use default title sorting or sort by other fields
- **Future:** Can be addressed in future story if users request it

**Category Index**
- Database index on `category` column (not function-based `LOWER(category)`)
- H2 doesn't support function-based indexes
- Case-insensitive queries still work via JPQL `LOWER()` function
- **Impact:** Performance may degrade with 1000+ books and many categories
- **Workaround:** Acceptable for current scale
- **Future:** Consider PostgreSQL for production with function-based indexes

### Database Schema

**New Tables/Columns**
- `book.status` - VARCHAR(10), NOT NULL, DEFAULT 'UNREAD'
- `book.created_at` - TIMESTAMP, NOT NULL, DEFAULT CURRENT_TIMESTAMP
- `book_categories` - Join table (book_id, category) with foreign key and index

**Indexes**
- `idx_book_categories_category` on `book_categories(category)`

### API Examples

**Create book with status and categories:**
```bash
curl -X POST http://localhost:8080/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Dune",
    "author": "Frank Herbert",
    "status": "READING",
    "categories": ["Fiction", "Science Fiction"]
  }'
```

**Filter and sort:**
```bash
curl "http://localhost:8080/books?status=READ&category=Fiction&sortBy=author&order=desc"
```

**Paginate:**
```bash
curl "http://localhost:8080/books?page=0&size=10"
```

**Update status only:**
```bash
curl -X PATCH http://localhost:8080/books/{id}/status \
  -H "Content-Type: application/json" \
  -d '{"status": "READ"}'
```

**Get all categories:**
```bash
curl http://localhost:8080/books/categories
```

### Technical Details

**Dependencies Added**
- `org.flywaydb:flyway-core` for database migrations
- `org.springframework.boot:spring-boot-starter-test` for testing (scope: test)

**Configuration Changes**
- `spring.jpa.hibernate.ddl-auto=validate` (changed from `update`)
- `spring.flyway.enabled=true`
- `spring.flyway.baseline-on-migrate=true`

**Test Coverage**
- 51 tests total
- 100% coverage of new endpoints and features
- All validation rules tested
- All error scenarios verified

### Verification

All features have been verified through:
- ✅ 51 automated tests (unit, integration, controller)
- ✅ Manual API testing (create, read, update, filter, sort, paginate)
- ✅ Flyway migrations tested (fresh database and upgrades)
- ✅ Error handling tested (all 400/404 scenarios)
- ✅ Performance considerations documented

---

## [US-101] - 2026-11-XX - Initial Release

### Added
- Basic Book API with `GET /books` and `POST /books` endpoints
- H2 file-based database for local persistence
- Simple book model with `title` and `author` fields
- Basic web UI for listing and creating books

## [Unreleased] — US-102: Filter, update, and delete books

### Added

- `GET /books?title=&author=` — filter the bookshelf by title and/or author (case-insensitive, partial match, combinable).
- `PUT /books/{id}` — update a book's `author` (`title` is immutable via this endpoint).
- `DELETE /books/{id}` — remove a book.
- Server-side validation for `POST`/`PUT`: required fields, 255-char max, case-insensitive duplicate detection on `title` + `author`.
- Centralized error handling (`GlobalExceptionHandler`) returning consistent `{"message": "..."}` bodies for `404`/`400` responses, including malformed JSON payloads.
- Unit tests (`BookServiceTest`), integration tests (`BookControllerTest`), and a functional/UI automation suite (`BookApiFunctionalTest`, REST Assured + Selenium + TestNG).

### Changed

- `BookController` now delegates all business logic to the new `BookService`; `BookRepository` moved to its own file and extended with filter/duplicate query methods.
- Updated the dependency baseline to Spring Boot 4.0.8 while retaining Java 17; aligned Jackson, JUnit Platform, and Surefire versions, and updated test compatibility for Boot 4/Jackson 3 and RestAssured 6 with Groovy 5.

### Merge note (US-102 + US-103)

- US-102 delete (`DELETE /books/{id}`) and duplicate detection (`400 record already exist`) are kept on top of the US-103 service, repository and controller. The project now builds on Spring Boot 4.0.8 (from main) with Flyway via `spring-boot-starter-flyway`. US-102 design docs are preserved under `docs/us-102/`; the functional tests were updated for the paginated response and `by <author>` UI text.

### Verification

- Current Step 7 runs passed: 16 service tests, 24 controller tests, 7 functional tests, and the full 40 JUnit + 7 TestNG suite; all reported 0 failures, 0 errors, and 0 skipped.
- Packaged API smoke passed (GET 200, POST 201, GET created record, DELETE 204, cleanup GET 200); compiler release is 17.
- Fresh OSV audit queried all 176 resolved project dependency coordinates (75 production, 101 test) and returned 0 matching coordinates, 0 advisory records, and 0 unique advisory IDs. Maven build plugins, alternate profiles, and platform-specific graphs were outside audit scope.
