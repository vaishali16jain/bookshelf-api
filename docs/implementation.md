# Implementation Documentation

## US-103 — Enhanced bookshelf with status, sorting, pagination, and categories

**Implementation Date:** 2026-11-27  
**Status:** ✅ Complete  
**Tests:** 55 passing (0 failures, 0 errors)

---

## Overview

This document captures the as-built implementation decisions and details for US-103, which added reading status tracking, advanced filtering, sorting, pagination, and categories to the Bookshelf API.

---

## Implementation Decisions

### 1. Service Layer Introduction

**Decision:** Introduced `BookService` layer between controller and repository.

**Rationale:**
- Keeps controllers thin (HTTP concerns only)
- Centralizes business logic and validation
- Makes logic unit-testable without Spring context
- Follows separation of concerns principle

**Outcome:** All validation, filtering, sorting, and pagination logic lives in `BookService`, making it easy to test and maintain.

---

### 2. Flyway for Database Migration

**Decision:** Used Flyway for versioned database migrations instead of Hibernate's DDL auto-generation.

**Rationale:**
- Provides explicit migration history (V1, V2, ...)
- Allows careful control over schema changes
- Enables data backfilling (setting defaults for existing records)
- Production-ready approach (Hibernate DDL auto is not recommended for production)

**Implementation:**
- V1: Baseline schema (US-101)
- V2: Added `status`, `created_at`, `book_categories` table
- Changed `spring.jpa.hibernate.ddl-auto` from `update` to `validate`

**Outcome:** Clean migration path, explicit schema versioning, safe upgrades.

---

### 3. Dynamic Filtering via Specifications

**Decision:** Used Spring Data JPA `Specification` API for building dynamic queries.

**Rationale:**
- Supports optional filters (any combination of title, author, status, category)
- Avoids explosion of repository methods (would need 2^4 = 16 methods for all combinations)
- Type-safe query construction
- Composable with AND/OR logic

**Implementation:**
- `BookSpecifications` utility class with static methods
- Each filter returns `Specification<Book>`
- `combineWithAnd()` combines multiple specs
- Repository extends `JpaSpecificationExecutor<Book>`

**Outcome:** Flexible, maintainable query building without query string concatenation.

---

### 4. Category Filter - IN Clause for OR Logic

**Decision:** Implemented multiple category filters (`?category=Fiction&category=History`) using SQL `IN` clause.

**Rationale:**
- Simpler than complex `Specification` with OR predicates
- More efficient query plan
- Easy to understand and maintain

**Implementation:**
```java
// JOIN book_categories WHERE LOWER(category) IN (lowercase_list)
categoryJoin.as(String.class).in(lowerCategories)
```

**Outcome:** Clean OR logic for categories, straightforward implementation.

---

### 5. Eager Fetching for Categories

**Decision:** Set `@ElementCollection(fetch = FetchType.EAGER)` on categories field.

**Rationale:**
- Avoids `LazyInitializationException` when serializing responses outside transaction
- Categories collection is small (typically 1-5 items per book)
- Negligible performance impact for this use case

**Alternative Considered:** Keep lazy loading and add `@Transactional(readOnly = true)` to controller methods.

**Outcome:** Simpler solution, no serialization issues.

---

### 6. Manual DTO Mapping

**Decision:** Used manual mapping (`BookResponse.fromEntity(Book)`) instead of MapStruct or ModelMapper.

**Rationale:**
- Simple entity with few fields
- No complex nested mapping needed
- Avoids additional dependency
- Clear and explicit mapping logic

**Outcome:** Minimal boilerplate, easy to understand and debug.

---

### 7. H2 Index Limitation

**Decision:** Created simple index on `category` column instead of function-based index on `LOWER(category)`.

**Rationale:**
- H2 doesn't support function-based indexes
- Case-insensitive matching still works via JPQL `LOWER()` function
- Acceptable performance for < 1000 books
- Future production deployment can use PostgreSQL with function-based indexes

**SQL:**
```sql
CREATE INDEX idx_book_categories_category ON book_categories(category);
-- NOT: CREATE INDEX ... ON book_categories(LOWER(category));  -- H2 doesn't support
```

**Outcome:** Works for current scale, documented limitation for future.

---

### 8. Validation Layering

**Decision:** The service keeps defensive validation for direct/non-HTTP callers, while the controller boundary validates HTTP request DTOs with Jakarta Bean Validation.

**Rationale:**
- Consistent validation regardless of entry point
- Easier to test (no HTTP context needed)
- Reusable if other controllers or services need same logic
- Follows single responsibility principle

**Implementation:**
- Request constraints use `@Valid` on create, update, and status request DTOs
- Business validation methods remain in `BookService`
- Throw `IllegalArgumentException` with exact error message
- `GlobalExceptionHandler` maps to HTTP status codes

**Outcome:** Clean separation, testable validation, consistent error messages.

### 8a. Validated Request DTOs

**Decision:** Use dedicated Java request records for create, update, and status-only mutation bodies, with `@Valid` and Jakarta Bean Validation constraints at the HTTP boundary.

**Validation:** Create requires non-blank title and author (maximum 255 characters); supplied status is case-insensitively restricted to the three existing enum values; supplied category entries must be non-blank and at most 50 characters. Update fields remain optional, title remains immutable, and the service's existing checks remain for non-HTTP callers.

**Compatibility:** The request JSON property names, endpoint paths, status defaults, category defaults, response fields, pagination format, and persistence model are unchanged. Validation and malformed-JSON failures use the existing generic 400 response.

---

### 9. Error Message Standardization

**Decision:** Exact error messages per requirements: `"please check the request payload"` for 400, `"no book present"` for 404.

**Rationale:**
- Requirements specified exact messages
- Consistent error responses across all endpoints
- Easy to test

**Implementation:**
- `GlobalExceptionHandler` with `@RestControllerAdvice`
- Handles `IllegalArgumentException` globally
- Distinguishes between validation errors (400) and not-found errors (404) based on message

**Outcome:** Consistent error handling, single source of truth for error responses.

---

### 10. Paginated Response Format

**Decision:** Wrapped paginated results in `PagedResponse<T>` DTO instead of returning Spring's `Page<T>` directly.

**Rationale:**
- Decouples API contract from Spring internals
- Allows future changes without breaking clients
- Clear, documented response structure

**Breaking Change:** `GET /books` changed from flat array to paginated object. Documented in CHANGELOG with migration notes.

**Outcome:** Future-proof API contract, explicit pagination metadata.

---

## Technical Details

### Dependencies Added

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

### Configuration Changes

```properties
# Changed from 'update' to 'validate'
spring.jpa.hibernate.ddl-auto=validate

# Flyway configuration
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.flyway.baseline-version=0
```

### Database Schema Changes

**book table:**
- Added `status VARCHAR(10) NOT NULL DEFAULT 'UNREAD'`
- Added `created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`

**New table:**
```sql
CREATE TABLE book_categories (
    book_id VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE
);
CREATE INDEX idx_book_categories_category ON book_categories(category);
```

---

## Code Statistics

- **New Classes:** 10 (BookService, DTOs, Specifications, ExceptionHandler, ReadingStatus)
- **Modified Classes:** 2 (BookController, Book entity)
- **Lines of Code:** ~1,200 (production) + ~700 (tests)
- **Test Coverage:** 55 tests
  - BookServiceTest: 17 tests
  - BookControllerTest: 28 tests
  - BookSpecificationsTest: 7 tests
  - ReadingStatusTest: 3 tests

---

## Performance Considerations

### Pagination
- Default page size: 20 (reasonable default)
- Max page size: 100 (prevents unbounded queries)
- Page number clamping prevents negative values

### Filtering
- Specifications build efficient JPA Criteria queries
- Indexes on `category` column for filtering performance
- Case-insensitive matching uses `LOWER()` function (supported by H2)

### Eager Fetching
- Categories loaded eagerly (acceptable for small collections)
- Avoids N+1 queries for category lists
- Performance impact negligible for typical book counts (< 1000)

---

## Testing Approach

### Unit Tests
- **ReadingStatusTest:** Enum contract and parsing
- **BookSpecificationsTest:** Query logic without HTTP layer
- **BookServiceTest:** Business logic with mocked repository

### Integration Tests
- **BookControllerTest:** Full HTTP request/response cycle with MockMvc
- Tests all endpoints, query params, error scenarios
- Verifies pagination metadata, filtering, sorting

### Test Data
- Tests use in-memory H2 database
- `@Transactional` on test classes ensures rollback between tests
- Each test creates its own test data via helper methods

---

## Deviations from Architecture

No significant deviations. Implementation followed the architecture design closely:
- ✅ Service layer introduced as planned
- ✅ Specifications used for dynamic filtering
- ✅ Flyway migrations implemented as designed
- ✅ DTOs created for response objects
- ✅ Error handling centralized in GlobalExceptionHandler

**Minor Adjustments:**
- Changed from function-based index to simple index (H2 limitation, documented)
- Added eager fetching for categories (not in original design, pragmatic fix)
- Used `ArrayList` for categories instead of generic `List` (avoid immutability issues)

---

## Known Limitations

### 1. Status Sort Order
- **Limitation:** Sorting by `status` uses alphabetical order (`READ`, `READING`, `UNREAD`)
- **Impact:** Not intuitive (expected: `UNREAD` → `READING` → `READ`)
- **Workaround:** Use default title sort or sort by other fields
- **Future:** Can implement custom comparator if users request it

### 2. Category Index Performance
- **Limitation:** No function-based index on `LOWER(category)` (H2 limitation)
- **Impact:** May degrade with 1000+ books and many categories
- **Workaround:** Acceptable for current scale (< 1000 books)
- **Future:** PostgreSQL supports function-based indexes for production

### 3. Breaking Change
- **Limitation:** `GET /books` response format changed (flat array → paginated object)
- **Impact:** Existing US-101 clients will break
- **Mitigation:** Documented in CHANGELOG with migration notes
- **Rationale:** Essential for scalability, worth the breaking change

---

## Future Enhancements

### Not Implemented (Deferred)
- **Performance test with 1000+ books:** Would verify scalability, but current testing validates logic
- **Functional/UI tests:** No UI changes in US-103, so deferred
- **Custom status sort order:** Can add if users request it
- **Search by ISBN/metadata:** Future story (US-104+)

### Production Readiness Gaps
- Use PostgreSQL instead of H2 (function-based indexes, production database)
- Add authentication/authorization (not in US-103 scope)
- Add logging (SLF4J/Logback with structured logging)
- Add monitoring/metrics (Spring Actuator)
- Add API documentation (OpenAPI/Swagger)

---

## Lessons Learned

### What Went Well
- ✅ Flyway migration approach worked smoothly
- ✅ Specifications API provided flexible filtering without query explosion
- ✅ Service layer kept controllers thin and testable
- ✅ Comprehensive test suite (55 tests) caught issues early
- ✅ Phased implementation (7 phases) made progress manageable

### Challenges Overcome
- 🔧 H2 function-based index limitation → Simple index workaround
- 🔧 Lazy initialization exception → Eager fetching solution
- 🔧 Immutable List from `List.of()` → Manual `ArrayList` creation
- 🔧 Duplicate BookRepository → Moved to separate package

### Best Practices Applied
- ✅ Test-driven development (write tests, verify functionality)
- ✅ Single responsibility principle (service/controller separation)
- ✅ Explicit error handling (GlobalExceptionHandler)
- ✅ Documentation-first approach (requirements → architecture → implementation)
- ✅ Versioned migrations (Flyway V1, V2)

---

## Maintenance Notes

### Adding New Fields
1. Create Flyway migration (`V3__add_new_field.sql`)
2. Update `Book` entity with new field and annotations
3. Update `BookService` validation if needed
4. Update `BookResponse` DTO to include field
5. Add tests for new field
6. Update CHANGELOG and API documentation

### Adding New Filters
1. Add method to `BookSpecifications` returning `Specification<Book>`
2. Add parameter to `BookService.findBooks()`
3. Add `@RequestParam` to `BookController.getBooks()`
4. Add tests for new filter
5. Update API documentation

### Common Maintenance Tasks
- **Update dependencies:** `mvn versions:display-dependency-updates`
- **Run tests:** `mvn test`
- **Check coverage:** Use IDE coverage tools or JaCoCo plugin
- **Database migrations:** Add new `V{n}__description.sql` files, never modify existing ones

---

## References

- [Architecture Design](./architecture.md)
- [Requirements](./requirements.md)
- [Design Review](./design-review.md)
- [Implementation Plan](./impl-plan.md)
- [CHANGELOG](../CHANGELOG.md)
