---
name: design-review
description: Review a proposed Bookshelf API architecture against confirmed requirements before implementation.
---

# Design review skill

1. Read the applicable sections of `docs/requirements.md` and
   `docs/architecture.md`.
2. Check for scope gaps, unvalidated input, missing errors, untestable logic,
   unnecessary components/dependencies, and mismatches with acceptance
   criteria.
3. Use `.github/templates/design-review.md` to structure the assessment.
   Record each finding in `docs/design-review.md` as risk, decision
   (`accepted`, `deferred`, or `fixed`), and tracking location.
4. Update `docs/architecture.md` only when a reviewed decision changes the
   design; preserve existing story material.
5. For each `accepted` or `fixed` decision, keep enough detail for later
   code-review and verification steps to cite the implementing code or test.

Review only; do not implement features. Do not invent acceptance criteria.
