---
description: Verify Bookshelf API acceptance criteria, tests, documentation, and report actual evidence.
---

Use `.github/agents/qa-agent.md` and `.github/skills/verify/SKILL.md` for story
${input:storyId}.

Use `.github/templates/verification.md` for the acceptance-criteria evidence
matrix and final verification summary.
Map criteria and edge cases to tests, run applicable Maven checks, cross-check
docs against code, and record real evidence in `docs/verify.md`. Do not fix
feature defects or claim unrun checks passed. Report blocked status for any
failure.
