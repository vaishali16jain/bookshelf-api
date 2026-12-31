
# Requirements

## US-101 — Add and view books

As a reader, I want to add a book and view my bookshelf via API, so that I can keep track of what I own.

### Acceptance criteria
- `POST /books` creates a book with `title` and `author`
- `GET /books` returns all books
- Responses use JSON

### Non-functional requirements
- Books must be persisted locally and remain available after an application restart.
- The prototype may use an embedded file-based database; no external database server is required.
- Single-user access is sufficient; authentication is not required at this stage.

## US-103 — Enhanced bookshelf with status, sorting, pagination, and categories

As a reader, I want to track reading status, sort and paginate my book collection, and organize books by category, so that I can manage large collections efficiently and find books by their state or topic.

### Acceptance criteria

**Reading status tracking**
- Each book has a `status` field with three possible values: `UNREAD`, `READING`, `READ`.
- When creating a book via `POST /books`, if `status` is not provided, it defaults to `UNREAD`.
- When creating a book, `status` is optional. If provided, it must be one of `UNREAD`, `READING`, or `READ` (case-insensitive). Invalid values respond `400 Bad Request` with message `"please check the request payload"`.
- `PUT /books/{id}` accepts a `status` field. The request may update `author`, `status`, or both. `title` remains immutable.
- `PATCH /books/{id}/status` updates only the `status` field of book `{id}` and returns `200 OK` with the updated book. The request body is `{"status": "READ"}` or similar.
- If `{id}` does not exist on `PATCH /books/{id}/status`, respond `404 Not Found` with message `"no book present"`.
- If the `status` value in `PATCH` is invalid, respond `400 Bad Request` with message `"please check the request payload"`.
- `GET /books?status={value}` returns only books whose `status` matches `{value}` (case-insensitive exact match). If no books match, respond `200 OK` with an empty result set.
- `status` filter can be combined with existing `title`, `author` filters (AND condition).

**Sorting**
- `GET /books` accepts optional query parameters `sortBy` and `order`.
- `sortBy` accepts: `title`, `author`, `createdAt`, `status`. If omitted or invalid, default to `title`.
- `order` accepts: `asc`, `desc` (case-insensitive). If omitted or invalid, default to `asc`.
- Example: `GET /books?sortBy=author&order=desc` returns books sorted by author descending.
- Sorting can be combined with filtering and pagination.
- When no `sortBy` is provided, results are sorted by `title` ascending by default.

**Pagination**
- `GET /books` accepts optional query parameters `page` and `size`.
- `page` is zero-indexed (default `0`). Negative values are treated as `0`.
- `size` is the number of items per page (default `20`, max `100`). Values exceeding `100` are clamped to `100`. Values below `1` are treated as `1`.
- Response format is:
  ```json
  {
    "content": [ /* array of books */ ],
    "page": 0,
    "size": 20,
    "totalElements": 42,
    "totalPages": 3
  }
  ```
- When `GET /books` is called with no `page` or `size` params, it returns page `0` with size `20` (backward-compatible behavior: no longer returns all books unpaginated).
- If the requested `page` exceeds `totalPages`, respond `200 OK` with an empty `content` array and accurate metadata.
- Pagination works with filtering and sorting: `GET /books?status=READ&sortBy=author&page=1&size=10`.

**Categories**
- Each book has a `categories` field, an array of strings (e.g., `["Fiction", "Science Fiction"]`). It may be empty.
- When creating a book via `POST /books`, `categories` is optional. If omitted, it defaults to an empty array `[]`.
- Each category string must be 1-50 characters. If any category exceeds 50 characters or is blank, respond `400 Bad Request` with message `"please check the request payload"`.
- Category matching is case-insensitive. When a book is created or updated, category strings are stored with their original case but matched case-insensitively for filters.
- `PUT /books/{id}` accepts a `categories` field. The request replaces the book's categories with the provided array.
- `GET /books?category={value}` returns books that have a category matching `{value}` (case-insensitive, exact match on at least one category in the array). If no books match, respond `200 OK` with an empty result set.
- Multiple `category` params can be combined: `GET /books?category=Fiction&category=History` returns books that have Fiction OR History (OR condition between multiple `category` params; AND condition with other filters like `title`, `author`, `status`).
- `GET /categories` returns a JSON array of all unique category strings currently assigned to any book, sorted alphabetically (case-insensitive), e.g., `["Fiction", "History", "Science"]`.
- If no books have categories, `GET /categories` returns an empty array `[]`.

**Timestamps**
- Each book has a `createdAt` field, a timestamp (ISO 8601 format, e.g., `"2026-11-27T10:30:00Z"`).
- `createdAt` is set automatically when a book is created and is immutable. It cannot be updated via `PUT /books/{id}`.
- `GET /books/{id}` and `GET /books` (list) include the `createdAt` field in the response.

**Backward compatibility and combined queries**
- Existing endpoints (`POST /books`, `PUT /books/{id}`, `DELETE /books/{id}`) remain functional with the same validation rules as US-102.
- `GET /books` with no query params returns page `0`, size `20`, sorted by `title` ascending.
- All filters (`title`, `author`, `status`, `category`), sorting (`sortBy`, `order`), and pagination (`page`, `size`) can be combined in a single request.
- Example: `GET /books?author=Herbert&status=READ&category=Fiction&sortBy=createdAt&order=desc&page=0&size=10` returns the first page (10 items) of books by Herbert, with status READ, in category Fiction, sorted by creation date descending.

### Non-functional requirements
- Same as US-101: books are persisted locally (embedded file-based database), single-user access, no authentication required.
- Pagination metadata (`totalElements`, `totalPages`) must be accurate even when filters are applied.
- Sorting must handle `null` values gracefully (though `title`, `author` are required, `status` has a default, and `createdAt` is auto-set, so nulls should not occur in practice).
- Category storage is case-preserving but matching is case-insensitive.
- The API must remain responsive with up to 1000 books in the database when using pagination and sorting.

