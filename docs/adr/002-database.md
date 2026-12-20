# ADR 002: Database

- Status: Accepted
- Date: 2026-12-20

## Context

The assessment needs seeded claims, transactional status/reserve/audit writes, and a local run with little setup.

## Options

1. **SQLite** — file database, no extra service, enough for a 3-hour slice.
2. **Postgres** — closer to production concurrency, needs Docker or a local server.
3. **In-memory store** — fastest to start, weak persistence and restart story.

## Decision

Use **SQLite**.

## Consequences

- One local file holds claims, reserves, documents, notes, and events.
- Writes that change a claim and append an audit event share one transaction.
- SQLite write concurrency is limited; claim updates still use version checks.
