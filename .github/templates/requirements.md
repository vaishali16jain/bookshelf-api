---
name: requirements-template
description: Capture confirmed, testable requirements for a Bookshelf API story.
---

# Requirements — <story ID and title>

## User need
As a <user>, I want <capability>, so that <benefit>.

## Scope
- In scope:
- Explicitly out of scope:
- Existing behavior and compatibility constraints:

## Clarifications and assumptions
- Confirmed answers:
- Unresolved questions (stop before treating assumptions as requirements):

## Acceptance criteria
Write observable input, output, and HTTP status expectations. Include validation,
empty/not-found behavior, and relevant combinations.

| ID | Given / When | Then (response, status, or persisted behavior) |
|---|---|---|
| AC-1 | <precondition and request> | <specific expected result> |

## Data and validation
- Required/optional request fields and defaults:
- Length, format, enum, and collection constraints:
- Error response shape and exact message, if specified:

## API and compatibility
- Existing routes and request/response fields that must remain unchanged:
- Approved route changes, if any (otherwise state “none”):

## Non-functional requirements
- Persistence/restart expectations:
- Performance, security, and operational constraints:

## Verification notes
- Acceptance criterion → suggested automated check:
- Keep implementation choices (classes, dependencies, schema) out of this
  requirements artifact unless they are explicitly user requirements.
