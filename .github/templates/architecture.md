---
name: architecture-template
description: Document a minimal, testable Java and Spring architecture for a confirmed story.
---

# Architecture — <story ID and title>

## Scope and constraints
- Confirmed requirements: `docs/requirements.md` section <reference>
- Existing routes/contracts preserved:
- Approved API changes: <none unless explicitly required and approved>
- Out of scope:

## Affected components
| Component / path | Responsibility | Change and rationale |
|---|---|---|
| `controller/` | HTTP binding and response mapping | <change or none> |
| `service/` | Business rules and validation | <change or none> |
| `repository/`, `model/`, `dto/` | Persistence and data contracts | <change or none> |

## Request/data flow
Describe the request through Spring MVC binding/validation, service logic,
Spring Data JPA/H2 persistence (if affected), response mapping, and error
handling. Name unchanged flows where relevant.

## Contracts and failure behavior
- Request fields, defaults, validation, response fields:
- Status codes and established error body:
- Compatibility impact:

## Persistence and dependencies
- Existing H2/Flyway schema impact: <none or migration approach>
- New dependencies/abstractions: <none or necessity and alternatives>
- Migration/backfill/rollback considerations, when applicable:

## Testability and verification
| Concern | Layer/test approach | Observable evidence |
|---|---|---|
| Validation and business rules | Service unit tests / DTO validation tests | <case> |
| HTTP contract and errors | MockMvc/controller tests | <case> |
| Query or persistence behavior | Repository/integration tests | <case> |

## Decisions and risks
| Decision/risk | Options and evidence | Chosen approach / mitigation |
|---|---|---|
| <item> | <trade-off> | <decision> |

Avoid introducing endpoints, libraries, layers, or persistence not demanded by
the confirmed requirements and approved scope.
