---
description: Perform the structured, evidence-based Bookshelf API code review.
---

Use `.github/agents/reviewer-agent.md` and
`.github/skills/code-review/SKILL.md` to review the current implementation for
story ${input:storyId}.

Use `.github/templates/code-review.md` for findings and checklist coverage.
Inspect the full diff and relevant requirements/tests. Report every checklist
area explicitly, run the OSV dependency audit, and record dated findings in
`docs/review.md`. Do not change implementation code. A failed area blocks
verification unless the user explicitly waives it.
