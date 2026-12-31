"""Audit resolved Maven dependencies against the OSV vulnerability database.

Usage from the repository root:
    python .github/skills/code-review/scripts/osv_audit.py

Exit codes: 0 = no known vulnerabilities; 1 = vulnerable coordinates;
2 = the audit could not run.
"""

from __future__ import annotations

import json
import os
import re
import subprocess
import sys
import urllib.error
import urllib.request
from collections import Counter
from pathlib import Path

OSV_BATCH_URL = "https://api.osv.dev/v1/querybatch"
SCOPES = {"compile", "runtime", "test", "provided", "system"}
DEPENDENCY_LINE = re.compile(
    r"^(?P<group>[^:\s]+):(?P<artifact>[^:\s]+):(?P<kind>[^:\s]+):"
    r"(?:(?P<classifier>[^:\s]+):)?(?P<version>[^:\s]+):(?P<scope>[^:\s]+)$"
)


def parse_dependencies(lines: list[str]) -> list[tuple[str, str, str, str]]:
    """Extract unique group, artifact, version, scope tuples from Maven output."""
    dependencies = set()
    for line in lines:
        candidate = line.strip()
        if candidate.startswith("[INFO]"):
            candidate = candidate[len("[INFO]") :].strip()
        match = DEPENDENCY_LINE.fullmatch(candidate)
        if match and match.group("scope") in SCOPES:
            dependencies.add(
                (
                    match.group("group"),
                    match.group("artifact"),
                    match.group("version"),
                    match.group("scope"),
                )
            )
    return sorted(dependencies)


def resolve_dependencies(project_dir: Path) -> list[tuple[str, str, str, str]]:
    output_file = project_dir / "target" / "osv-deps.txt"
    output_file.parent.mkdir(parents=True, exist_ok=True)
    try:
        result = subprocess.run(
            [
                "mvn",
                "-q",
                "-B",
                "dependency:list",
                f"-DoutputFile={output_file}",
                "-DexcludeTransitive=false",
            ],
            cwd=project_dir,
            capture_output=True,
            text=True,
            check=False,
        )
    except OSError as error:
        raise RuntimeError(f"Could not start Maven: {error}") from error

    if result.returncode:
        raise RuntimeError((result.stdout + result.stderr).strip() or "Maven dependency:list failed")
    try:
        return parse_dependencies(output_file.read_text(encoding="utf-8").splitlines())
    except OSError as error:
        raise RuntimeError(f"Could not read Maven dependency output: {error}") from error


def query_osv(dependencies: list[tuple[str, str, str, str]]) -> list[dict]:
    queries = [
        {
            "package": {"ecosystem": "Maven", "name": f"{group}:{artifact}"},
            "version": version,
        }
        for group, artifact, version, _scope in dependencies
    ]
    request = urllib.request.Request(
        OSV_BATCH_URL,
        data=json.dumps({"queries": queries}).encode("utf-8"),
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=60) as response:
        payload = json.load(response)
    results = payload.get("results")
    if not isinstance(results, list) or len(results) != len(dependencies):
        raise RuntimeError("OSV returned an unexpected batch response")
    return results


def main() -> int:
    project_dir = Path(os.environ.get("GITHUB_WORKSPACE", Path.cwd())).resolve()
    try:
        dependencies = resolve_dependencies(project_dir)
        if not dependencies:
            raise RuntimeError("No resolved Maven dependencies; audit could not run")
        results = query_osv(dependencies)
    except (RuntimeError, OSError, urllib.error.URLError, json.JSONDecodeError) as error:
        print(f"Audit could not run: {error}", file=sys.stderr)
        return 2

    vulnerable = [
        (dependency, [item.get("id", "unknown") for item in result.get("vulns", [])])
        for dependency, result in zip(dependencies, results)
        if result.get("vulns")
    ]
    scopes = Counter(scope for *_prefix, scope in dependencies)
    print(f"Audited {len(dependencies)} resolved coordinates ({dict(scopes)}) against OSV.")
    if not vulnerable:
        print("Result: 0 vulnerable coordinates.")
        return 0

    print(f"Result: {len(vulnerable)} vulnerable coordinate(s):")
    for (group, artifact, version, scope), identifiers in vulnerable:
        print(f"  {group}:{artifact}:{version} ({scope}) -> {', '.join(identifiers)}")
    return 1


if __name__ == "__main__":
    try:
        sys.exit(main())
    except Exception as error:  # Keep infrastructure/parser failures distinct from vulnerability findings.
        print(f"Audit could not run: {type(error).__name__}: {error}", file=sys.stderr)
        sys.exit(2)
