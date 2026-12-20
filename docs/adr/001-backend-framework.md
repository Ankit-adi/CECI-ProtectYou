# ADR 001: Backend framework

- Status: Accepted
- Date: 2026-12-20

## Context

The workbench needs a backend that can enforce claim lifecycle rules, optimistic concurrency, and explicit errors. The API contract is the source of truth.

## Options

1. **Java Spring Boot** — strong typing, mature validation, easy SQLite/JPA fit, more setup.
2. **FastAPI** — fast to write, OpenAPI comes for free, weaker fit for the requested Java stack.
3. **Express/Fastify** — small HTTP layer, more hand-written structure and validation.

## Decision

Use **Java 21 and Spring Boot**.

## Consequences

- Backend lives in `backend/` and implements `openapi/claims-workbench.yaml`.
- Validation, not-found, conflict, and partial-failure responses stay explicit.
- Build tool and persistence library are still open until the backend phase is approved.
