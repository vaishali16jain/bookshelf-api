# Code Review

## Copilot Asset and Request DTO Changes — 2026-12-31

### Findings

#### Medium — Requested templates are absent — RESOLVED

At the initial review, the requested templates were absent. Added seven
substantive SDLC templates under `.github/templates/` for requirements,
architecture, implementation planning, design review, code review,
verification, and PR preparation. The asset workflow checks the expected set.

#### Medium — Dependency audit could not run

The OSV audit exited with code 2: `Audit could not run: Could not start Maven:
[WinError 2] The system cannot find the file specified`. Dependency safety
remains unverified until Maven is available and the audit is rerun.

#### Low — README recommends a blanket commit — RESOLVED

The README now recommends reviewing `git status` and staging only explicitly
selected paths, avoiding `git add -A` and `git add .`.

#### Low — Documented test counts are stale — RESOLVED

Updated `README.md` and `docs/implementation.md` to report the verified 55
tests; the implementation breakdown is 17 service, 28 controller, 7
specification, and 3 status tests.

### Checklist

| Area | Status | Evidence |
|---|---|---|
| Correctness | Pass | `BookController` binds the create/update/status DTOs and preserves pagination; `BookControllerTest` covers default/invalid inputs and malformed JSON. |
| Security and secrets | Needs human confirmation | Reviewed workflows use read-only repository permissions and contain no credentials. A separate staged analytics artifact was excluded from this review and should be reviewed before any commit. |
| Error handling | Pass | `GlobalExceptionHandler` maps DTO validation and malformed JSON to the established 400 response; controller tests assert its message. |
| Test coverage | Pass | `BookControllerTest` covers valid mutations, invalid status/categories, missing required title/status, malformed JSON, and not-found behavior. Audit parser tests pass (3 tests). |
| Clarity | Pass | Copilot assets are separated by purpose and role guidance lives in `.github/agents/*-agent.md`. |
| Duplication | Pass | Shared requirements are centralized in skill/role guidance; scoped instructions are limited to documentation, Java, and workflows. |
| Dependency safety | Needs human confirmation | The OSV audit could not resolve Maven dependencies because Maven was unavailable in this environment. |

### Review Status

**Blocked.** The templates, README staging guidance, and documented test counts
are resolved. Dependency safety still needs the OSV audit to run successfully;
the separate staged analytics artifact remains outside this review and must be
reviewed before any commit.
