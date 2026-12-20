# ProtectYou Claims Workbench

Take-home slice for ProtectYou Insurance. Adjusters manage a caseload of motor and property claims across the UK, Ireland, Germany, France, the Netherlands, and Spain. They review claim details, change status, update the reserve, attach documents, add notes, and record local messages to a partner repairer.

The OpenAPI contract in [`openapi/claims-workbench.yaml`](openapi/claims-workbench.yaml) is the source of truth. The Spring Boot API and the Angular UI are separate applications and both follow that contract.

## Layout

```
openapi/     API contract
backend/     Spring Boot, SQLite, Maven wrapper
frontend/    Angular, TypeScript, TanStack Query
docs/adr/    Design decisions
docs/AI_JOURNAL.md
```

## Run locally

These commands were run from the repository root on 2026-12-20 with Java 21, Node 22, and Chrome. The backend tests passed (13 tests). The frontend tests passed (9 tests). The API returned the UK caseload, and the UI served on port 18422.

Prerequisites:

- Java 21
- Node.js 20 or later, with npm
- Chrome or Chromium, required by `npm test`

Start the API first. It listens on `http://127.0.0.1:18421` and creates `backend/data/claims.db` plus `backend/data/uploads` on first start. Seed data loads only when the claims table is empty.

Windows Command Prompt cannot run `./mvnw`. Use the Windows wrapper:

```bat
cd backend
mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
cd backend
./mvnw spring-boot:run
```

In a second terminal, start the UI. It listens on `http://127.0.0.1:18422` and proxies `/api` to the backend.

```bash
cd frontend
npm install
npm start
```

Open `http://127.0.0.1:18422`. Choose an acting adjuster in the header. The UI sends that id as `X-Adjuster-Id`.

Seeded adjuster ids: `adj-uk-1`, `adj-ie-1`, `adj-de-1`, `adj-fr-1`, `adj-nl-1`, `adj-es-1`.

Check the API directly:

```bash
curl -H "X-Adjuster-Id: adj-uk-1" http://127.0.0.1:18421/api/v1/claims
```

To reload the seed data, stop the API and delete `backend/data`.

### Tests

Windows:

```bat
cd backend
mvnw.cmd test
```

macOS or Linux:

```bash
cd backend
./mvnw test
```

```bash
cd frontend
npm test
```

`npm test` runs Karma once in headless Chrome, using the `ChromeHeadlessNoSandbox` launcher in `frontend/karma.conf.js`.

## What the slice does

- Caseload for the acting adjuster, with search and filters for market, line of business, status, priority, and SLA
- Sort by SLA, priority, age, or last update
- Outstanding exposure for that adjuster, grouped by market, with no FX conversion
- Claim detail with claimant, policy, repairer, SLA, and allowed status changes
- Status transitions with `ETag` / `If-Match`. A stale version returns `409`
- Only the assigned adjuster may approve or reject. Rejection requires a reason
- Reserve updates, notes, a claim event trail, document upload up to 10 MB, and a local repairer message thread
- SLA clock of 72 hours from FNOL. The clock pauses while the claim is `ADDITIONAL_INFO_REQUIRED`

Lifecycle:

`SUBMITTED` → `ASSIGNED` → `UNDER_REVIEW` → `ADDITIONAL_INFO_REQUIRED` or `APPROVED` or `REJECTED`.  
`ADDITIONAL_INFO_REQUIRED` → `UNDER_REVIEW`.  
`APPROVED` → `SETTLED`.  
`REJECTED` or `SETTLED` → `CLOSED`.

## Design decisions

- Backend: Java 21 and Spring Boot. See [ADR 001](docs/adr/001-backend-framework.md). Persistence is Spring Data JPA, built with the Maven wrapper.
- Database: SQLite file, so the API runs without a separate database service. See [ADR 002](docs/adr/002-database.md).
- Frontend: Angular and TypeScript, kept separate from the API. See [ADR 003](docs/adr/003-frontend-framework.md).
- State: TanStack Query holds server data. Filters, forms, and the conflict banner stay in component signals. See [ADR 004](docs/adr/004-state-management.md). Angular 19 uses `@tanstack/angular-query-experimental` because the stable Angular Query package requires a later Angular version.
- API: REST described by OpenAPI 3. See [ADR 005](docs/adr/005-api-style.md). Callers identify the acting adjuster with `X-Adjuster-Id`. There is no login.

## Known gaps

These are true of the current code.

- Authentication is not implemented. Any seeded adjuster id can read another adjuster’s claims and can change reserve, notes, documents, and messages on those claims. Approve and reject are the only actions limited to the assignee.
- A document upload with no `category` currently returns `500` instead of a validation error.
- Paused claims report `ageHours` from the pause start. Seeded `ADDITIONAL_INFO_REQUIRED` claims start that pause at FNOL, so the UI can show `0h`. While paused, `breached` is false, and the claim header says the SLA is on track.
- Default caseload order is SLA breach, then due time, then priority. The contract describes breach, then priority, then age.
- `sort` values outside the contract fall back to the SLA order. Search text longer than 80 characters is accepted.
- `GET /exposure/summary` returns every market unless the caller passes `assigneeId`. The UI passes the acting adjuster.
- The claim screen still offers approve, reject, notes, reserve, upload, and messages when the API will refuse them, including closed claims and claims with no repairer.
- Uploaded files are stored on disk and listed by name. There is no download endpoint.
- Reserve amounts with more than two decimal places are rounded.
- The caseload UI has no assignee filter, although the API accepts `assigneeId`.
- Batch upload, virus scanning, object storage, live repairer delivery, FX conversion, shared-queue assignment, notifications, and manager dashboards are out of this slice.

## What I would tackle next

1. Enforce claim access from `X-Adjuster-Id`, so an adjuster can read and change only their own caseload, and return `403` otherwise.
2. Fix SLA pause accounting and show paused state on the claim header and in the SLA filter.
3. Return `400` for a missing document category, an unknown sort, and search text over 80 characters. Match the documented default sort.
4. Add a document download endpoint and hide UI actions the current adjuster cannot complete.
5. Extend tests to messages, SLA, filters, closed claims, missing `If-Match`, and the frontend API client. Stop the integration tests from depending on leftover seed state.
