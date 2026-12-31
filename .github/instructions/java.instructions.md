---
applyTo: "src/**/*.java"
---

# Java and Spring Boot

- Target Java 17 and the Spring Boot conventions already used in this project.
- Keep HTTP concerns in controllers, business rules in services, data access in
  repositories, and request/response shapes in DTOs where the existing design
  does so.
- Validate request data at the boundary and return errors using the existing
  exception-handling conventions. Do not change response shapes or status
  codes without an approved requirement.
- Prefer focused tests under the matching `src/test/java` package. Cover
  success, invalid input, and not-found behavior affected by a change.
- Avoid adding persistence, dependencies, or new layers unless explicitly
  called for by approved requirements and the implementation plan.
- Run relevant tests with Maven after edits; do not claim checks passed unless
  they were actually run.
