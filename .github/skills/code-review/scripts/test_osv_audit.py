"""Offline unit tests for the Maven coordinate parser used by osv_audit.py."""

import unittest

from osv_audit import parse_dependencies


class ParseDependenciesTests(unittest.TestCase):
    def test_parses_maven_dependency_list_coordinates(self):
        self.assertEqual(
            parse_dependencies(
                [
                    "org.springframework.boot:spring-boot-starter-web:jar:3.3.0:compile",
                    "com.h2database:h2:jar:2.2.224:runtime",
                    "[INFO] org.junit.jupiter:junit-jupiter:jar:5.10.2:test",
                ]
            ),
            [
                ("com.h2database", "h2", "2.2.224", "runtime"),
                (
                    "org.junit.jupiter",
                    "junit-jupiter",
                    "5.10.2",
                    "test",
                ),
                (
                    "org.springframework.boot",
                    "spring-boot-starter-web",
                    "3.3.0",
                    "compile",
                ),
            ],
        )

    def test_ignores_non_dependency_lines_and_non_resolved_scopes(self):
        self.assertEqual(
            parse_dependencies(
                [
                    "The following files have been resolved:",
                    "com.example:book:jar:1.0:omitted",
                    "broken:coordinate",
                ]
            ),
            [],
        )

    def test_deduplicates_and_accepts_classifier_coordinates(self):
        line = "org.example:fixture:jar:tests:1.2.3:test"
        self.assertEqual(
            parse_dependencies([line, line]),
            [("org.example", "fixture", "1.2.3", "test")],
        )


if __name__ == "__main__":
    unittest.main()
