# Bookshelf API — Copilot Instructions

This repository is a Java 17 / Spring Boot application built with Maven. Keep
changes aligned with the checked-in requirements and the existing API; this is
not authorization to broaden product scope.

## Project rules

- Prefer clear, idiomatic Java and the smallest change that satisfies an
  approved requirement.
- Do not invent requirements. Ask when behavior or acceptance criteria are
  ambiguous.
- Do not add endpoints, dependencies, abstractions, or persistence unless
  required by the approved requirements and implementation plan.
- Keep relevant `docs/` artifacts consistent with behavior and code. Existing
  artifacts use root-level paths such as `docs/requirements.md`,
  `docs/architecture.md`, `docs/design-review.md`, and `docs/impl-plan.md`;
  preserve that convention unless the user asks to change it.
- Preserve unrelated edits and untracked files. Inspect `git status` before
  editing or staging; never discard work, force-push, or amend a published
  commit.
- Do not use destructive Git operations such as `reset --hard`, `clean -f`,
  `checkout --`, `restore` of working-tree files, forced branch deletion, or
  dropping/clearing a stash unless the user explicitly requests it. Never dump
  the process environment or print credential variables.
- Never read, print, copy, or commit `.env` or `.env.*` files (except a
  deliberately checked-in example template). Do not expose credentials in
  logs, prompts, docs, or test output.
- Do not commit, push, create/merge a PR, or change branches unless the user
  explicitly requests that specific action.

## Build and test

- Run the application: `mvn spring-boot:run`
- Run all tests: `mvn --batch-mode test`
- Run a focused test class: `mvn --batch-mode -Dtest=BookControllerTest test`
- Check dependency vulnerabilities: `python .github/skills/code-review/scripts/osv_audit.py`
  (0 = no known vulnerabilities; 1 = vulnerable coordinates; 2 = audit could
  not run and needs human follow-up).
- Use JDK 17 and Maven. Do not assume Claude Code hooks, Node.js, Xvfb, or
  Claude-specific MCP services are available.

## Reusable Copilot assets

- Custom role agents: `.github/agents/*-agent.md` (the existing role files
  are reused; do not create duplicates).
- Reusable skills: `.github/skills/`.
- Task prompts: `.github/prompts/`.
- SDLC artifact templates: `.github/templates/` (requirements, architecture,
  plan, design review, code review, verification, and PR); use the matching
  template as a structure guide while preserving the established root-level
  `docs/` artifact paths.
- Path-scoped rules: `.github/instructions/`.
- CI: `.github/workflows/`.

Start a multi-step SDLC run with `.github/prompts/sdlc-orchestrate.prompt.md`.
The specialist prompts use the existing role guidance and pause at human
approval gates; a prompt is guidance, not approval to proceed.
