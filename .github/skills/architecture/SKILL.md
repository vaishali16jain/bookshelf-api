---
name: architecture
description: Design the smallest architecture that satisfies confirmed Bookshelf API requirements.
---

# Architecture skill

## Gate

Before editing, verify that the relevant `docs/requirements.md` content exists
and the user explicitly confirmed or corrected it in the conversation. If not,
stop and ask.

## Procedure

1. Read the requirements and inspect the existing Java/Spring Boot code and
   `pom.xml`.
2. Base the proposal strictly on confirmed requirements. Prefer existing
   components and dependencies; add a layer, dependency, or persistence only
   when required and justified.
3. Use `.github/templates/architecture.md` to document affected components, responsibility, data flow, route/request/
   response/status behavior, constraints, testability, and risks.
4. Update only the relevant architecture section in `docs/architecture.md`,
   preserving prior material.
5. Call out any architecture decision that needs design review.

Do not implement code or create requirements in this role.
