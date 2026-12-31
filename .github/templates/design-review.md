---
name: design-review-template
description: Review a proposed Bookshelf API design against confirmed requirements.
---

# Design Review — <story ID and title>

**Date:** <YYYY-MM-DD>
**Reviewed architecture:** `docs/architecture.md` <section>
**Requirements:** `docs/requirements.md` <section>

## Coverage and quality checks
| Area | Evidence / requirement reference | Result and gap |
|---|---|---|
| Requirement coverage and scope | <AC IDs> | <pass / gap> |
| Routes, request validation, and compatibility | <contract> | <result> |
| Error and not-found behavior | <cases> | <result> |
| Component responsibility and data flow | <sections> | <result> |
| Security, persistence, and dependencies | <evidence> | <result> |
| Testability and performance | <checks> | <result> |

## Findings and decisions
| ID / severity | Risk and evidence | Decision (fixed / accepted / deferred) | Tracking location / follow-up |
|---|---|---|---|
| DR-1 / <level> | <specific gap and affected criterion> | <decision and rationale> | <artifact or owner> |

## Outcome
- Status: <approved / changes required / blocked>
- Conditions before planning or implementation:
- Unresolved questions:

Review the design only; do not implement features or invent acceptance criteria.
