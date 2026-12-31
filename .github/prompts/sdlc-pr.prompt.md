---
description: Draft an evidence-based pull request description and changelog entry for a completed story.
---

Use `.github/agents/pr-agent.md` and `.github/skills/pr/SKILL.md` for story
${input:storyId}.

Use `.github/templates/pr.md` as the PR description structure.
Inspect the actual diff and completed SDLC docs. Draft the required PR sections
and update `CHANGELOG.md` only if requested and supported by the evidence.
Present the result for review. Do not commit, push, create, or merge a PR
without explicit user authorization.
