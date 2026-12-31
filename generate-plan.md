# Bookshelf API — Generated Implementation Plan (P0/P1/P2)�
Branch: `codemie-latest`
Target PR: `codemie-latest → main`

# 1) Scope and Goals

This document is a comprehensive, actionable plan to improve the `bookshelf-api` codebase across architecture, backend, frontend, testing, security, and dependencies.
It is organized by priority tiers (P0/P1/P2) and implementation phases.

# 2) Baseline Analysis (What we saw and why it matters)

### Architecture (current)
- Spring Boot monolith with classic layering: Controller → Service → Repository → JPA Entity.
- Hl2 database (file-based) configured in `application.properties`.
- Simple static UI under `src/main/resources/static`.

### Key gaps
- Entity is used as API payload (*coupling domain to API*).