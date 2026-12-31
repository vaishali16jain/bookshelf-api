---
name: planner
description: Turn reviewed Bookshelf API architecture into a dependency-ordered, executable implementation plan.
---

# Planner skill

## Gate

Read the relevant `docs/architecture.md` and `docs/design-review.md`. If the
design is unresolved or the required inputs are missing, report that before
planning.

## Procedure

1. Use `.github/templates/plan.md` to break approved work into small,
   independently verifiable tasks.
2. Give each task an ID, priority (`P1` required, `P2` supporting, `P3`
   optional), explicit dependencies, blocker, and affected files.
3. Order foundational work before dependent implementation; place tests after
   the code they exercise.
4. Record the plan in `docs/impl-plan.md`, preserving previous sections.
5. Present the plan and stop for explicit user approval before implementation.

Do not design beyond the architecture or write code in this role.
