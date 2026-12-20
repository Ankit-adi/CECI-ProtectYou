# ProtectYou Claims Workbench

Take-home slice for ProtectYou Insurance. Adjusters manage a caseload of motor and property claims across six markets, review claim details, update status, attach document metadata, and message partner repairers.

The OpenAPI contract in [`openapi/claims-workbench.yaml`](openapi/claims-workbench.yaml) is the source of truth. Backend and frontend stay separate and must follow that contract.

## Current status

The Spring Boot backend and Angular frontend are implemented.

## Layout

```
openapi/     API contract (source of truth)
backend/     Spring Boot + SQLite (Phase 2)
frontend/    Angular + TypeScript + TanStack Query (Phase 3)
docs/        ADRs, cuts, and AI journal
```

## Agreed stack

- Backend: Java 21, Spring Boot, SQLite
- Frontend: Angular, TypeScript, TanStack Query
- API: REST, described by OpenAPI 3
- Persistence: SQLite

## Slice in this assessment

- Caseload list with market, line of business, status, priority, SLA, and assignee filters
- Claim detail, including claimant and policy
- Status transitions with optimistic concurrency (`ETag` / `If-Match`)
- Reserve updates and exposure summary
- Notes and claim event trail
- Local document upload
- Local repairer message thread

## Deliberately cut

- Authentication and role management
- Virus scanning and object storage
- Live partner-repairer delivery
- FX conversion across markets
- Assignment from a shared queue
- Market-specific legal rules engines
- Notifications and manager dashboards

## Run locally

```bash
# Backend
cd backend
./mvnw spring-boot:run

# Backend tests
./mvnw test
```

The API listens on `http://127.0.0.1:18421`. Call it with an `X-Adjuster-Id` header such as `adj-uk-1`.

```bash
# Frontend
cd frontend
npm install
npm start

# Frontend tests
npm test
```

The UI listens on `http://127.0.0.1:18422` and proxies `/api` to the backend. Choose an acting adjuster in the header.
