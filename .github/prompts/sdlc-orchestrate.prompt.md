---
description: Run or resume the Bookshelf API SDLC steps in order, reusing existing role guidance and stopping at human approval gates.
---

Run the Bookshelf API SDLC workflow for this story: ${input:story}

Use the existing role instructions in `.github/agents/` and the matching
reusable skill in `.github/skills/`; do not create duplicate role agents.
Existing project documentation is root-level under `docs/` (not
`docs/<story-id>/`).

Sequence:
1. Requirements (`requirements-agent`, requirements skill)
2. Architecture (`architect-agent`, architecture skill)
3. Design review (`reviewer-agent`, design-review skill)
4. Implementation plan (`planner-agent`, planner skill)
5. Implementation (implementation skill)
6. Code review (`reviewer-agent`, code-review skill)
7. Verification (`qa-agent`, verify skill)
8. PR preparation (`pr-agent`, PR skill)

Before work, inspect `git status` and existing `docs/` artifacts. Preserve all
unrelated edits and untracked files. If the relevant documents already contain
work for this story, summarize what exists and ask whether to resume or rerun;
never overwrite it without an explicit answer.

Follow each skill's gate. In particular, stop for explicit confirmation of
requirements before architecture, explicit plan approval before implementation,
and explicit authorization before any commit, push, or PR creation. A review or
verification failure blocks progression unless the user explicitly waives it.
Do not assume approval from "ok", "continue", or a file's existence. Do not
commit or push as part of this prompt unless the user specifically requests it.

For each completed step, report the artifact changed, checks actually run, and
open questions. Never claim a test passed without running it.
