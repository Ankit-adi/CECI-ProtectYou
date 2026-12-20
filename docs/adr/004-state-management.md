# ADR 004: State management

- Status: Accepted
- Date: 2026-12-20

## Context

Most workbench data is server state: caseload, claim detail, exposure, documents, and events. Filters and open panels are local UI state.

## Options

1. **TanStack Query for Angular** — cache, refetch, and mutation handling for server data.
2. **HttpClient plus signals** — fewer libraries, more manual loading and cache logic.
3. **NgRx** — strong global store, extra boilerplate for this slice.

## Decision

Use **TanStack Query for Angular** for server state. Keep filters, dialogs, and form drafts in component state.

## Consequences

- After a status, reserve, note, or upload mutation, the claim and caseload queries are invalidated.
- A `409` conflict reloads the claim before the adjuster retries.
- TanStack Query for Angular is less mature than the React package; the slice stays small enough to manage that risk.
