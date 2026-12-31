---
name: pr
description: Prepare an evidence-based pull request summary and changelog entry for a completed Bookshelf API change.
---

# Pull request skill

## Role

Summarize completed work; do not change production code or invent missing
review, test, or requirements evidence.

## Procedure

1. Read the actual diff and relevant requirements, design, review, and
   verification artifacts.
2. If required source material is missing, stop and ask rather than making up
   details.
3. Use `.github/templates/pr.md` to draft a PR description with Summary, Changes Made, Test Evidence, Known
   Limitations, and a Reviewer Checklist covering correctness, security, error
   handling, tests, clarity, duplication, and dependency safety.
4. Include only real, attributable test evidence and limitations from the
   approved scope.
5. Follow the existing `CHANGELOG.md` format if a changelog update is requested.
6. Present the draft for review. Do not commit, push, create, or merge a PR
   unless the user explicitly authorizes that action.
