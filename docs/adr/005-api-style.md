# ADR 005: API style

- Status: Accepted
- Date: 2026-12-20

## Context

The brief requires backend, frontend, and API contract to stay separate. OpenAPI is the source of truth.

## Options

1. **REST resources** — claims, transitions, notes, documents, exposure. Fits OpenAPI cleanly.
2. **REST plus many action endpoints** — explicit verbs, more paths to maintain.
3. **GraphQL** — flexible reads, weaker fit for an OpenAPI-first contract.

## Decision

Use **REST**, described by OpenAPI 3. Status change is a claim transition resource. Notes and documents hang off a claim. Exposure is a read summary.

## Consequences

- Claim reads return `ETag`. Writes that change a claim require `If-Match`.
- Illegal transitions return `400`. Stale versions return `409`.
- Auth stays out of scope; callers send `X-Adjuster-Id`.
