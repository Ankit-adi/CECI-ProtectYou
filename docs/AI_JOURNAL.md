# AI Journal

## Entry 1: Phase 1 — Layout and API contract

- Prompt / intent: Agree the take-home slice, lock the stack, and publish an OpenAPI contract before application code. The brief required options and a wait before significant decisions.
- What AI proposed: Build in the cloned `CECI-ProtectYou` repo. Offered FastAPI with Vite React, Express with Vite React, and Next.js. Proposed SQLite, REST, and TanStack Query. Drafted a caseload, claim detail, status change, document metadata, and local repairer messages. Cut auth, real file storage, live repairer delivery, dashboards, and notifications.
- What I accepted / rejected / changed, and why: Accepted building in `CECI-ProtectYou` rather than the empty cloud project. Rejected FastAPI, Express, and Next.js, and changed the stack to Java Spring Boot, SQLite, and Angular/TypeScript, because that is the stack I wanted for this assessment. Accepted SQLite, REST with OpenAPI as the source of truth, and TanStack Query for Angular. Accepted the proposed 3-hour slice and the Phase 1 plan. Domain rules were still open and were decided in Phase 1b.
- Where AI was wrong or weak (and how I caught it): The first stack options did not match the Java and Angular stack I wanted, so I overrode them. The journal format named in `claude.md` was missing, so the first entries used a different shape. Phase 1 also treated documents as metadata only.
- Time impact (faster/slower than doing it manually): Faster for listing options and drafting the contract. Slower than a solo start because each stack choice waited for a decision.

## Entry 2: Phase 1b — ADRs and revised OpenAPI

- Prompt / intent: Record the stack decisions and revise the OpenAPI contract for the adjuster workflow before implementation. Markets, claimant visibility, reserve updates, SLA pause, approval rights, rejection reason, lifecycle, and local repairer messages had to be confirmed.
- What AI proposed: ADRs for Spring Boot, SQLite, Angular, TanStack Query, and REST. A revised OpenAPI draft with the six markets, claimant on the claim, reserve updates, a 72-hour SLA that pauses in `ADDITIONAL_INFO_REQUIRED`, assignee-only approve or reject, a required rejection reason, and local repairer messages. Document upload became a local file rather than metadata only.
- What I accepted / rejected / changed, and why: Set the markets to UK, IE, DE, FR, NL, and ES. Required the claimant in the UI, not claim data alone. Required reserve updates on day one. Accepted a 72-hour SLA and changed the pause rule so the clock pauses in `ADDITIONAL_INFO_REQUIRED`. Limited approve and reject to the assigned adjuster, and required a reason for rejection. Replaced the Phase 1 statuses with the new lifecycle. Kept repairer messages local. Accepted the ADRs and the revised OpenAPI draft after confirming the assumptions. Chose the Maven wrapper and Spring Data JPA for the backend.
- Where AI was wrong or weak (and how I caught it): The first contract did not yet match the domain answers, so it was revised before coding. The journal format was still missing. OpenAPI review also needed nullable repairer and empty security cleanup before the spec was ready to implement.
- Time impact (faster/slower than doing it manually): Faster for turning the answers into ADRs and a single contract. The extra revision pass cost time, and that pass avoided implementing the wrong lifecycle.

## Entry 3: Phase 2 — Backend API

- Prompt / intent: Implement the Spring Boot API against the approved OpenAPI contract, with layered code, about 20 seeded claims, validation, explicit errors, optimistic concurrency, audit events, and tests.
- What AI proposed: Maven wrapper, Spring Data JPA, SQLite, controllers and services, 20 seeded claims, `ETag` / `If-Match`, and audit events. Unit tests for status transitions and integration tests for the main API paths. Cut the Angular UI, batch upload, auth, virus scanning, live repairer delivery, and FX conversion.
- What I accepted / rejected / changed, and why: Accepted. Maven wrapper, JPA, and the current API slice are fine. The backend stayed a single service because the slice did not need more deployable units.
- Where AI was wrong or weak (and how I caught it): The later review found gaps the Phase 2 tests did not catch: any known adjuster can read or change another adjuster’s claim, a missing document category returns 500, paused SLA age is wrong for seeded claims, and default sort does not match the contract. Those were found by reading the code and calling the API, not by the original test run.
- Time impact (faster/slower than doing it manually): Faster for scaffolding, seed data, and the first test suite. The uncovered paths mean the first green test run overstated how complete the API was.

## Entry 4: Phase 3 — Angular frontend

- Prompt / intent: Build the Angular UI against the approved API: sortable and filterable caseload, visible exposure, claim detail with timeline, documents, notes, and status change, loading/empty/error states, 409 handling, and component tests. Explain state management before coding.
- What AI proposed: TanStack Query for server state and Angular signals for filters, forms, and the conflict banner. Caseload and claim detail, including reserve and repairer messages. Writes send `If-Match`. A version conflict reloads the claim. Angular 19 uses `@tanstack/angular-query-experimental` because the stable package needs a later Angular version.
- What I accepted / rejected / changed, and why: Accepted. TanStack Query, signals, and the current Angular workbench slice are fine. The UI stayed on the approved API and did not add auth or a second state library.
- Where AI was wrong or weak (and how I caught it): The acting-adjuster dropdown could show the first adjuster after a switch even when the caseload had changed. That showed up in the browser check and was fixed by marking the selected option. The review also found that the claim screen offers actions the API refuses, paused claims can read as SLA on track, and uploaded files cannot be downloaded. The Windows run later failed because the README led with `./mvnw`, which Command Prompt cannot execute.
- Time impact (faster/slower than doing it manually): Faster for the screens, API client, and component tests. Browser checking and the later review were necessary because the first UI pass missed the adjuster dropdown and several refused actions.
