# Bookshelf API — Implementation Plan (P0/P1/P2)

Repo: `https://github.com/vaishali16jain/bookshelf-api.git` 
Baseline branch: `codemie-latest`
Default branch: `main` (repo setting)
Epic (Jira): `Scrum-3 – Bookshelf`
Created Jira stories: `SCRUM-25`, `SCRUM-26`, `SCRUM-27`, `SCRUM-28`


# 1) Goals

This plan covers the identified enhancement backlog across P0/P1/P2 (tiered priority)with a focus on:
- Stronger API contracts (DTOs + Bean Validation)
- Correct HTTP semantics for updates (PUT over PATCH)
- Data integrity via DB-level uniqueness + appropriate status codes
- Deterministic, CI-friendly tests (esp. DB isolation and UI test phasing)
- Baseline security for write operations (spring-security)
- API documentation, pagination, observability, and CI automation (later Phases)

Non-goals (unless it becomes necessary to fulfill an item below):
- Major UI redesign or complex frontend framework introduction
- Architectural re-write (e.g. microservices)
