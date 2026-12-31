---
name: pull-request-template
description: Prepare a truthful, reviewable pull request summary for a completed Bookshelf API change.
---

# PR — <story ID and title>

## Summary
<Two or three sentences describing the user need and delivered behavior.>

## Changes made
- `<path>` — <why it changed; based on the actual diff>

## Verification evidence
- `<exact command>` — <actual output/result, including counts and failures>
- <Unavailable or unrun checks explicitly labeled; no inferred passes>

## Known limitations
- <accepted/deferred findings and scope exclusions, or “None identified.”>

## Reviewer checklist
- [ ] Requirements and API compatibility checked.
- [ ] Input validation, error handling, and security reviewed.
- [ ] Relevant tests and their actual results reviewed.
- [ ] Code clarity, duplication, and dependency safety reviewed.
- [ ] Documentation and migration implications checked.

## Review notes
- Risks, follow-ups, and linked artifacts:

Prepare the draft from the actual diff and completed evidence only. This
template does not authorize staging, committing, pushing, or creating/merging a
pull request.
