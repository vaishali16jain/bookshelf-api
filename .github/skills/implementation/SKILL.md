---
name: implementation
description: Implement only explicitly approved Bookshelf API plan tasks and validate the focused changes.
---

# Implementation skill

## Gate

Before editing, confirm that the user explicitly approved the applicable plan
in `docs/impl-plan.md` in the conversation. If unclear, stop and ask.

## Procedure

1. Read the applicable requirements, architecture, design review, and approved
   plan tasks; use `.github/templates/plan.md` when referring to the approved
   task structure.
2. Implement the smallest approved task in the existing Java/Spring Boot
   structure. Do not broaden API scope or add unapproved persistence,
   dependencies, or abstractions.
3. Add or update tests for changed behavior and acceptance criteria.
4. Keep directly affected `docs/` material aligned with the implementation;
   preserve unrelated docs and worktree changes.
5. Run focused Maven validation, then report exact commands, observed results,
   and remaining blockers.

Do not implement ambiguous, deferred, rejected, or unapproved work.
