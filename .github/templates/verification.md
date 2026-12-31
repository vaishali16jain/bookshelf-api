---
name: verification-template
description: Trace Bookshelf API acceptance criteria to executed checks and evidence.
---

# Verification — <story ID and title>

**Date / environment:** <date, OS, JDK, Maven, local or CI>
**Requirement and implementation references:** <paths/sections>

## Acceptance-criteria traceability
| Criterion / edge case | Automated check and source | Command actually run | Result / evidence |
|---|---|---|---|
| AC-1: <behavior> | `<test class/method>` | `<exact command>` | <pass/fail/not run and output> |

## Build and test results
| Check | Exact command | Actual result (include counts and failures) |
|---|---|---|
| Focused tests | `mvn --batch-mode -Dtest=<Class> test` | <observed result> |
| Full test suite | `mvn --batch-mode test` | <observed result> |
| Other relevant checks | <command> | <observed result or not run> |

## Documentation and contract cross-check
- Routes, request/response fields, errors, and persistence match implementation:
- Confirmed design decisions have code/test evidence:
- Documentation gaps or discrepancies:

## Outcome
- Status: <verified / blocked / partial>
- Failures and required rework:
- Checks not run or unavailable:

Never infer success from a build artifact or claim a check passed unless it was
run in this verification. Do not implement fixes in this role.
