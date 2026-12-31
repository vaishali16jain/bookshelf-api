---
applyTo: ".github/workflows/**/*.yml"
---

# GitHub Actions

- Use least-privilege workflow permissions, explicit timeouts, and the
  repository's Java 17 / Maven build.
- Never put credentials in workflow files. Use GitHub Actions secrets only
  when a requirement needs them; do not add secrets merely to enable CI.
- Do not add workflows that publish, deploy, push, or create/merge pull
  requests without explicit user authorization.
- Keep CI checks deterministic and limited to checks the repository can run.
- Include workflow changes in the path filters that trigger the relevant
  checks.
