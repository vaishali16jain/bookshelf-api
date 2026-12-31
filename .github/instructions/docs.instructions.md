---
applyTo: "docs/**/*.md"
---

# SDLC documentation

- Follow the existing root-level document names and structure in `docs/`;
  do not move or rewrite prior story/history sections.
- Requirements must be explicit and testable. Ask about ambiguities instead of
  silently deciding product behavior.
- Architecture, design review, implementation plan, implementation notes,
  review, verification, and PR material must agree with the approved scope and
  actual code.
- Append story/amendment material where the existing document uses history.
  Do not overwrite unrelated documentation or another story's artifacts.
- Record test evidence verbatim or with a precise command and observed result;
  never fabricate results, approvals, or test counts.
- Update `CHANGELOG.md` only for a user-visible change when the user asks for
  the SDLC close-out; do not invent release numbers or dates.
