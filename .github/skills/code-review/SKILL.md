---
name: code-review
description: Perform a skeptical, evidence-based review of Bookshelf API changes before verification and PR preparation.
---

# Code review skill

1. Read the applicable requirements, design-review decisions, tests, and
   complete change diff before reporting findings.
2. Use `.github/templates/code-review.md` for the evidence and checklist
   structure. Lead with actionable findings ordered by severity. For each, identify the
   affected file/area, risk, and recommended fix.
3. Explicitly assess correctness, security/secrets, error handling, test
   coverage, clarity, duplication, and dependency safety. State pass, fail, or
   needs-human-confirmation for every area.
4. Run `python .github/skills/code-review/scripts/osv_audit.py` for resolved
   Maven dependencies. Exit 1 means vulnerable coordinates; exit 2 means the
   audit could not run and needs human follow-up. Report the actual output.
5. Cite code or tests for design-review decisions marked `accepted` or
   `fixed`.
6. Record dated findings in `docs/review.md`, preserving prior material. Do
   not modify implementation code in the review step unless explicitly asked.
7. If any area fails, report a blocked review and the rework needed; do not
   silently approve.
