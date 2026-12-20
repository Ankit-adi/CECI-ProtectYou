# AI Journal

## Phase 1 — Layout and API contract

- Date: 2026-12-20
- Phase: 1
- Goal: Agree the 3-hour slice, lock the stack, and publish the OpenAPI contract before any application code.
- Options considered:
  - Workspace: cloned `CECI-ProtectYou` repo vs this cloud session's empty project
  - Stack: FastAPI + Vite React; Express + Vite React; Next.js only; user override Java Spring Boot + SQLite + Angular/TypeScript
  - Database: SQLite; Postgres; in-memory
  - API: REST resources; REST plus action endpoints; GraphQL
  - Frontend state: TanStack Query; plain HTTP + local state; NgRx
- Decision:
  - Build in `CECI-ProtectYou`
  - Spring Boot + SQLite + Angular/TypeScript
  - REST, OpenAPI as source of truth
  - TanStack Query for Angular server state
  - Slice: caseload, claim detail, status update with concurrency, document metadata, repairer messages
- Cuts:
  - Auth, real file storage, live repairer integrations, dashboards, market-specific rules, notifications, audit UI
- Tests: none in Phase 1. Core-path tests start with the backend in Phase 2.
- Risks:
  - SQLite write concurrency is limited; claim updates still use version checks so two adjusters cannot silently overwrite each other
  - Document attach stores metadata only
  - TanStack Query for Angular is experimental compared with React Query
- Suggested commit: `docs: add Claims Workbench layout and OpenAPI contract`
- My decision / override:

## Phase 1b — ADRs and revised OpenAPI draft

- Date: 2026-12-20
- Phase: 1b
- Goal: Record the locked stack decisions and redraft the OpenAPI contract for the adjuster workflow before any implementation.
- Options considered:
  - Backend: Spring Boot; FastAPI; Express
  - Database: SQLite; Postgres; in-memory
  - Frontend: Angular; React; Next.js
  - State: TanStack Query for Angular; HttpClient + signals; NgRx
  - API: REST; REST plus action endpoints; GraphQL
- Decision:
  - Spring Boot, SQLite, Angular/TypeScript, TanStack Query, REST
  - Markets UK, IE, DE, FR, NL, ES
  - Claimant in the UI
  - Reserve updates on day one
  - SLA pauses in `ADDITIONAL_INFO_REQUIRED`
  - Only the assigned adjuster may approve or reject
  - `REJECTED` requires a reason
  - New lifecycle replaces Phase 1 statuses
  - Repairer messages stay local
- Cuts:
  - Auth, virus scanning, object storage, live repairer delivery, FX conversion, manager dashboards, notifications
- Tests: none yet. Spec review comes before backend tests.
- Risks:
  - Document upload is now a real local file, which is a wider slice than metadata-only
  - Exposure totals stay per market because currencies differ
  - `claude.md` still omits the journal format that was described as “below”
- Suggested commit: `docs: add stack ADRs and revise Claims Workbench OpenAPI`
- My decision / override:

## Phase 2 — Backend API

- Date: 2026-12-20
- Phase: 2
- Goal: Implement the Spring Boot API against the approved OpenAPI contract, with seed data, validation, concurrency, audit events, and tests.
- Options considered:
  - Build tool: Maven wrapper vs Gradle
  - Persistence: Spring Data JPA vs JdbcTemplate
- Decision:
  - Maven wrapper and Spring Data JPA, as chosen
  - Layered controllers, services, and repositories
  - 20 seeded claims across six markets
  - `ETag` / `If-Match` on claim writes
  - Audit event on every claim change
- Cuts:
  - Angular UI
  - Batch document upload and `207` partial success
  - Auth, virus scanning, live repairer delivery, FX conversion
- Tests:
  - Unit tests for status-transition rules
  - Integration tests for list, detail, transition, conflict, validation, reserve, notes, upload, and exposure
- Risks:
  - SQLite write concurrency is limited; version checks still protect stale updates
  - Local file upload can leave an orphan file if cleanup fails after a metadata error
- Suggested commit: `feat: implement Claims Workbench Spring Boot API`
- My decision / override: Accepted. Maven wrapper, JPA, and the current API slice are fine.

## Phase 3 — Angular frontend

- Date: 2026-12-20
- Phase: 3
- Goal: Build the adjuster UI against the approved OpenAPI contract: caseload, claim detail, status change, notes, documents, messages, exposure, and stale-write handling.
- Options considered:
  - Server state: TanStack Query for Angular; HttpClient plus component signals; NgRx
  - Local state: Angular signals for filters, forms, and the conflict banner
- Decision:
  - TanStack Query holds caseload, exposure, claim detail, notes, events, documents, and messages
  - Signals hold filters, form fields, and the conflict banner
  - Writes send `If-Match`. A `VERSION_CONFLICT` reloads the claim and asks the adjuster to review and retry
  - Exposure is scoped to the acting adjuster and stays grouped by market
  - Angular 19 uses `@tanstack/angular-query-experimental` because the stable Angular Query package requires Angular 20.1 or later
- Cuts:
  - Auth
  - Batch document upload
  - Live repairer delivery
  - FX conversion
  - Manager dashboards
- Tests:
  - Component tests for the shell, caseload loading/list/empty/error states, claim detail, rejection-reason validation, and 409 reload
  - Browser check of caseload filters, claim note, stale write, mobile layout, and adjuster switch
- Risks:
  - TanStack Query for Angular remains experimental on Angular 19
  - Changing the acting adjuster reloads the page so cached queries cannot leak across adjusters
- Suggested commit: `feat: add Angular claims workbench UI`
- My decision / override: Accepted. TanStack Query, signals, and the current Angular workbench slice are fine.
