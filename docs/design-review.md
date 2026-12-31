# Design Review

## US-103 — Enhanced bookshelf with status, sorting, pagination, and categories

**Review Date:** 2026-11-27  
**Reviewer Role:** Senior Reviewer (Design Review Mode)  
**Reviewed Artifact:** `docs/architecture.md` (US-103 section)  
**Requirements Reference:** `docs/requirements.md` (US-103)

### Review Summary

The architecture design for US-103 was reviewed against requirements to identify single points of failure, missing error handling, unvalidated inputs, untestable components, and requirement gaps. The review identified 8 risks ranging from CRITICAL to LOW severity. All critical and high-severity risks have been addressed through architecture updates.

### Requirements Coverage

✅ **All requirements covered** in architecture:
- Reading status tracking (enum, default, validation, endpoints, filters)
- Sorting (parameters, fields, defaults, combinations)
- Pagination (parameters, metadata, clamping, response format)
- Categories (storage, validation, filtering, endpoint)
- Timestamps (auto-generation, immutability)
- Backward compatibility and combined queries

### Findings

#### 1. Data Migration Strategy (CRITICAL) → **FIXED**

**Risk Found:** Existing books from US-101 would fail constraints when new non-nullable fields (`status`, `createdAt`) are added. Application would not start or existing data would become inaccessible.

**Decision:** FIXED — Added Flyway migration strategy to architecture.

**Resolution:**
- Migration script specified: `V2__add_us103_fields.sql`
- Add columns with defaults: `status VARCHAR(10) NOT NULL DEFAULT 'UNREAD'`, `created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`
- Create `book_categories` join table with foreign key
- Explicit backfill for existing records
- Add `spring-boot-starter-flyway` dependency

**Tracking:** Documented in architecture (Database Migration section); implementation tracked in impl-plan.

---

#### 2. Breaking Change in Response Format (HIGH) → **ACCEPTED**

**Risk Found:** `GET /books` response format changes from flat array `[...]` to paginated object `{content: [...], page, size, totalElements, totalPages}`. Any client consuming US-101 API will break.

**Decision:** ACCEPTED — Breaking change is acceptable for a learning project. Versioning adds unnecessary complexity.

**Mitigation:**
- Document breaking change in CHANGELOG with migration notes
- Note: If this were production, would consider `/v2/books` endpoint or opt-in `paginated=true` param

**Tracking:** Add CHANGELOG entry during implementation; noted in architecture Design Decision #9.

---

#### 3. Category Query Performance (MEDIUM) → **FIXED**

**Risk Found:** Case-insensitive filtering on join table without index could cause linear scans with 1000+ books, violating non-functional requirement for responsiveness.

**Decision:** FIXED — Add database index on `LOWER(category)`.

**Resolution:**
- Migration script includes: `CREATE INDEX idx_book_categories_lower_category ON book_categories(LOWER(category))`
- Ensures efficient lookup for category filters

**Tracking:** Documented in architecture (Database Migration section and Design Decision #6).

---

#### 4. Enum Sort Order Ambiguity (MEDIUM) → **ACCEPTED**

**Risk Found:** Sorting by `status` uses alphabetical order (`READ`, `READING`, `UNREAD`), not logical progression order (`UNREAD` → `READING` → `READ`). Users might find this confusing.

**Decision:** ACCEPTED — Defer to future story if users complain.

**Rationale:**
- Alphabetical sort is consistent and predictable
- Custom sort order adds complexity (enum ordinal mapping or custom comparator)
- Minimal impact for US-103 scope
- Can be revisited in US-104+ if needed

**Tracking:** Documented as known limitation in architecture (Risks and Mitigations #3); will note in CHANGELOG.

---

#### 5. Category Validation Location Unclear (MEDIUM) → **FIXED**

**Risk Found:** Architecture was vague on where category validation (1-50 chars, non-blank) occurs. Could result in duplicated validation in controller AND service, or inconsistent validation.

**Decision:** FIXED — Clarified service layer validation strategy.

**Resolution:**
- All business validation (category length, enum parsing, field constraints) occurs in **service layer**
- Controller delegates to service; keeps controller thin
- Consistent with existing validation pattern
- Validation is unit-testable in isolation

**Tracking:** Documented in architecture (Service Layer section).

---

#### 6. Error Message Consistency (LOW) → **FIXED**

**Risk Found:** Invalid enum values throw `IllegalArgumentException`, which might be mapped to generic error message instead of requirements-specified `"please check the request payload"`.

**Decision:** FIXED — Explicit error handler specified.

**Resolution:**
- `GlobalExceptionHandler` must handle `IllegalArgumentException` from enum parsing
- Return `400 Bad Request` with exact message: `"please check the request payload"`
- Same for category validation errors (via `InvalidBookException`)
- 404 errors remain: `"no book present"`

**Tracking:** Documented in architecture (Exception Handling section).

---

#### 7. Multiple Category Filter OR Logic Complexity (LOW) → **CLARIFIED**

**Risk Found:** Implementing `?category=Fiction&category=History` with OR semantics using Spring Data JPA `Specification` with complex `OR` predicates is non-trivial and error-prone.

**Decision:** FIXED — Clarified implementation approach using `IN` clause.

**Resolution:**
- Use `IN` clause on join table: `WHERE LOWER(bc.category) IN (:categories)`
- Simpler than `Specification` with OR predicates
- More efficient query plan
- Straightforward to implement and test

**Tracking:** Documented in architecture (Data Flow section and Design Decision #6).

---

#### 8. DTO Mapping Strategy Undefined (LOW) → **DEFERRED**

**Risk Found:** Strategy for mapping `Book` entity to `BookResponse` DTO is unclear (manual mapping vs MapStruct vs ModelMapper).

**Decision:** DEFERRED — Choose during implementation.

**Rationale:**
- Small entity; manual mapping is acceptable
- Can introduce MapStruct/ModelMapper if needed
- Not critical to architecture design

**Tracking:** Note for impl-plan; developer choice during implementation.

---

## Request Validation Follow-up — 2026-12-31

**Reviewed Change:** Replace untyped mutation request maps with validated request DTOs, adapting the linked repository's DTO/Bean Validation pattern.

**Risk Found:** Binding maps in the controller relies on casts and manual validation and can turn malformed or incorrectly typed JSON into inconsistent failures.

**Decision:** FIXED — Use dedicated request records with `@Valid` and Jakarta Bean Validation, and map validation/deserialization failures to the existing 400 error body.

**Compatibility Check:** Keep `POST /books`, `PUT /books/{id}`, and `PATCH /books/{id}/status` paths and JSON names unchanged. Preserve case-insensitive status values, optional update fields, immutable title, all US-103 response fields, and paginated `GET /books` behavior. Service validation remains as a defensive guard.

**Tracking:** Reflected in `docs/architecture.md`, `docs/impl-plan.md`, and controller validation tests. No model or database migration is needed.

### Design Strengths

The following design decisions were validated as sound:

1. ✅ **Service layer introduction** — Keeps controller thin, logic testable
2. ✅ **Spring Data JPA `Pageable`** — Leverages framework abstraction correctly
3. ✅ **`@ElementCollection` for categories** — Normalized, queryable, JPA-managed
4. ✅ **JPA Auditing for `createdAt`** — Avoids boilerplate, automatic population
5. ✅ **`Specification` API for filtering** — Supports dynamic query composition
6. ✅ **DTOs for response** — Decouples API contract from entity model

### Architecture Updates Made

The following changes were made to `docs/architecture.md` based on review findings:

1. Added **Database Migration** section with Flyway script specification
2. Clarified **Service Layer validation strategy** (all validation in service)
3. Specified **IN clause approach** for multiple category filters (Data Flow)
4. Added **performance index** on `LOWER(category)` (Database Migration)
5. Updated **Exception Handling** with exact error messages per requirements
6. Expanded **Design Decision #6** with category filter implementation details
7. Added **Design Decision #10** documenting Flyway migration approach
8. Updated **Risks and Mitigations** section with resolution status for all 5 risks

### Approval Status

✅ **APPROVED** — Architecture is ready for implementation planning.

**Conditions:**
- Flyway migration script must be implemented as specified
- Service layer validation must be unit-tested
- Category query performance must be verified with 1000+ test records
- Breaking change must be documented in CHANGELOG

### Next Steps

1. Proceed to **Step 4: Planning** to create implementation plan
2. Implementation plan should include:
   - Task breakdown for Flyway migration
   - Service layer validation test cases
   - Performance test scenario with 1000+ books
   - CHANGELOG update task
