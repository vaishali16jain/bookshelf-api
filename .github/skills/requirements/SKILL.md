---
name: requirements
description: Gather and document clear, testable Bookshelf API requirements before architecture or implementation.
---

# Requirements skill

## Role

Clarify and record requirements only. Do not design architecture or change
application code in this step.

## Procedure

1. Read the named story source supplied by the user. If it is inaccessible,
   report the blocker rather than reconstructing it from memory.
2. Ask questions about required fields and validation, error and edge cases,
   compatibility, security, and non-functional needs whenever the source does
   not answer them.
3. Wait for the user's answers. Do not treat clarifying answers as approval of
   the resulting requirements.
4. Use the established requirements document under `docs/` (currently
   `docs/requirements.md`). Preserve earlier story history and add a
   clearly-labeled amendment when changing an existing story.
5. Use `.github/templates/requirements.md` for a complete, testable structure.
   Make each acceptance criterion testable with concrete input, output, and
   status expectations; identify out-of-scope behavior.
6. Present the proposed requirements and ask the user to confirm or correct
   them before the architecture step.

Do not invent product behavior, endpoints, persistence, or implementation
details.
