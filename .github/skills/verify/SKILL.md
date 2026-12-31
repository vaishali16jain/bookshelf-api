---
name: verify
description: Verify Bookshelf API changes against acceptance criteria and report real code, test, and documentation evidence.
---

# Verification skill

1. Read the applicable requirements, architecture, design-review decisions,
   implementation plan, review findings, and changed files.
2. Use `.github/templates/verification.md` to map each acceptance criterion
   and named edge case to one or more checks.
   Add or update tests only when needed for coverage; do not implement feature
   fixes during verification.
3. Run relevant unit and API/integration tests with Maven. Run UI or functional
   tests only when present and relevant to the change.
4. Cross-check documented routes/components and decisions against the code and
   tests. Check that documentation matches the implemented behavior.
5. Record exact commands and observed results in `docs/verify.md`. Never claim
   a check passed unless it was run; identify OS, JDK, and local/CI context
   when reporting counts.
6. Report every failed or unverified item. If any check fails, mark
   verification blocked and identify the needed rework; do not conceal
   failures or fix implementation defects in this step.
