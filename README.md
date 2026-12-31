# Bookshelf API — Agentic SDLC Capstone

A Java/Spring Boot REST API for managing a personal book collection with reading status tracking, filtering, sorting, pagination, and categorization.

**Current Implementation:** US-103 (Enhanced bookshelf with status, sorting, pagination, and categories)

Books are stored in a local file-based H2 database under `data/` and remain
available after the application restarts. Database schema is managed by Flyway migrations.

Open `http://localhost:8080/` in a browser to use the bookshelf UI.

## Features

- 📚 **Book Management**: Create, read, update books with title, author, status, and categories
- 🏷️ **Reading Status**: Track books as `UNREAD`, `READING`, or `READ`
- 🔍 **Advanced Filtering**: Filter by title, author, status, and categories (with AND/OR logic)
- 🔄 **Sorting**: Sort by title, author, createdAt, or status (ascending/descending)
- 📄 **Pagination**: Efficient pagination with metadata (page, size, totalElements, totalPages)
- 🗂️ **Categories**: Organize books with multiple categories, case-insensitive matching
- ⏱️ **Timestamps**: Auto-tracked creation timestamps for all books
- ✅ **Comprehensive Testing**: 55 automated tests covering all features

## Quick Start

### Run the application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### API Examples

**Create a book with status and categories:**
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

**Get all books (paginated):**
```bash
curl http://localhost:8080/books
# Returns: {"content": [...], "page": 0, "size": 20, "totalElements": N, "totalPages": M}
```

**Filter and sort:**
```bash
# Filter by status
curl "http://localhost:8080/books?status=READ"

# Filter by category (case-insensitive)
curl "http://localhost:8080/books?category=Fiction"

# Multiple filters with sorting
curl "http://localhost:8080/books?status=READ&category=Fiction&sortBy=author&order=desc"

# Pagination
curl "http://localhost:8080/books?page=0&size=10"
```

**Update book status:**
```bash
curl -X PATCH http://localhost:8080/books/{id}/status \
  -H "Content-Type: application/json" \
  -d '{"status": "READ"}'
```

**Update book details:**
```bash
curl -X PUT http://localhost:8080/books/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "author": "Updated Author",
    "status": "READ",
    "categories": ["Fiction", "Classic"]
  }'
```

**Get all categories:**
```bash
curl http://localhost:8080/books/categories
# Returns: ["Fiction", "History", "Science Fiction"]
```

## Run the tests

```bash
# All tests (unit + integration + functional)
mvn test

# Specific test class
mvn test -Dtest=BookControllerTest
mvn test -Dtest=BookServiceTest
```

**Test Coverage:** 55 tests covering all endpoints, business logic, validation, and error handling.

## API Endpoints

### Books

| Method | Endpoint | Description | Query Params |
|--------|----------|-------------|--------------|
| `GET` | `/books` | List books (paginated) | `title`, `author`, `status`, `category`, `sortBy`, `order`, `page`, `size` |
| `POST` | `/books` | Create a new book | - |
| `PUT` | `/books/{id}` | Update book details | - |
| `PATCH` | `/books/{id}/status` | Update only status | - |

### Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/books/categories` | Get all unique categories (sorted) |

### Request/Response Examples

See [CHANGELOG.md](./CHANGELOG.md) for detailed API documentation and migration notes.

## Project Structure

```
bookshelf-api/
├── src/main/java/com/example/bookshelf/
│   ├── controller/     # REST API endpoints
│   ├── service/        # Business logic layer
│   ├── repository/     # Data access (JPA)
│   ├── model/          # Entity classes (Book, ReadingStatus)
│   ├── dto/            # Response DTOs (BookResponse, PagedResponse)
│   └── exception/      # Global exception handling
├── src/main/resources/
│   ├── db/migration/   # Flyway database migrations
│   ├── static/         # UI assets
│   └── application.properties
├── src/test/java/      # 55 comprehensive tests
├── docs/               # Architecture, requirements, design docs
└── pom.xml             # Maven dependencies
```

## Technology Stack

- **Framework**: Spring Boot 3.3.0
- **Language**: Java 17
- **Database**: H2 (file-based, embedded)
- **Migrations**: Flyway
- **Testing**: JUnit 5, Spring MockMvc
- **Build**: Maven


## Run the tests

```bash
# All tests (unit + integration + functional/UI)
mvn test

# Integration tests only (BookControllerTest, MockMvc)
mvn test -Dtest=BookControllerTest

# Functional/automation tests only (BookApiFunctionalTest, REST Assured + Selenium, TestNG)
mvn test -Dtest=BookApiFunctionalTest
```

## What's already here
- `src/` — the prototype implementation of US-101 (intentionally minimal,
  with a known validation gap left in on purpose — see `docs/design-review.md`)
- `docs/requirements.md` — US-101 written up as your baseline story
- `docs/architecture.md`, `design-review.md`, `impl-plan.md` — stubs, each
  with the exact Copilot Chat prompt to run to fill them in
- `.github/copilot-instructions.md` — rules applied to every Copilot session
- `.github/agents/` — six role-specific instruction files, one per SDLC
  step: requirements, architect, reviewer (design + code review), planner,
  QA, PR
- `.github/skills/` — reusable requirements, architecture, implementation,
  review, verification, and PR guidance
- `.github/prompts/` — reusable prompts for individual SDLC steps and the
  gated end-to-end workflow
- `.github/templates/` — substantive, reusable structures for
  [requirements](.github/templates/requirements.md),
  [architecture](.github/templates/architecture.md),
  [implementation plans](.github/templates/plan.md),
  [design reviews](.github/templates/design-review.md),
  [code reviews](.github/templates/code-review.md),
  [verification](.github/templates/verification.md), and
  [PR descriptions](.github/templates/pr.md); matching skills and prompts
  reference these templates
- `.github/instructions/` — scoped Java, documentation, and workflow guidance
- `.github/workflows/` — Maven build/test CI and Copilot asset checks

## Safe Git staging

Before committing, review `git status --short` and stage only the paths
intended for that commit. Avoid blanket commands such as `git add -A` or
`git add .`; they can include unrelated or sensitive files.

For example, stage specific reviewed files with:

```bash
git add README.md .github/templates/requirements.md
```

## Next steps
1. Bring in a real requirement change (e.g. "add a read/unread status and
   let users filter by it") and run it through all 8 steps using the
   agents in `.github/agents/`, in order:
   requirements → architecture → design review → planning → implementation
   → code review → verify → PR.
2. Each agent file tells you what prompt to give it — start with:
   ```
   #file:.github/agents/requirements-agent.md
   #file:docs/requirements.md
   ```
