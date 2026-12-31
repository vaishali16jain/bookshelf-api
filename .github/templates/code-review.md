---
name: code-review-template
description: Record evidence-based findings for a Bookshelf API implementation review.
---

# Code Review — <story ID and title>

**Date:** <YYYY-MM-DD>
**Diff reviewed:** <base/head or change summary>
**Requirements / design:** <references>

## Findings
Order findings by severity. Cite the changed file/line and the requirement,
test, or concrete failure. State impact and a recommended correction.

| ID / severity | File and evidence | Risk / criterion | Recommended action |
|---|---|---|---|
| CR-1 / <critical-high-medium-low> | `<path>:<line>` | <impact> | <fix> |

## Checklist
| Area | Result (pass / fail / needs confirmation) | Evidence / finding |
|---|---|---|
| Correctness and requirements | <result> | <diff/tests> |
| Security and secret handling | <result> | <evidence; never print secret values> |
| Input validation and error handling | <result> | <evidence> |
| Test coverage and edge cases | <result> | <commands/tests> |
| Code clarity and duplication | <result> | <evidence> |
| Dependency safety | <result> | OSV command and exact observed output |

## Outcome
- Status: <approved / blocked>
- Required rework or explicit human waivers:
- Unverified checks:

Do not silently approve failed areas or modify implementation code during
review. Report only findings supported by inspected evidence.
