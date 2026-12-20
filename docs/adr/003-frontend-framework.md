# ADR 003: Frontend framework

- Status: Accepted
- Date: 2026-12-20

## Context

Adjusters need a caseload, claim detail, claimant data, status actions, notes, document upload, and exposure summary.

## Options

1. **Angular + TypeScript** — structured SPA, requested stack, more ceremony.
2. **React + Vite** — fast UI iteration, different from the requested stack.
3. **Next.js** — one app for UI and API, weaker backend/frontend separation.

## Decision

Use **Angular and TypeScript**.

## Consequences

- Frontend lives in `frontend/` and calls the OpenAPI contract.
- Claimant details appear in the workbench UI.
- Backend and frontend stay separate applications.
