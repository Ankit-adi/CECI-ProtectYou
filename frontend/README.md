# ProtectYou Claims UI

Angular workbench for ProtectYou adjusters. It talks only to the Claims Workbench API described in [`../openapi/claims-workbench.yaml`](../openapi/claims-workbench.yaml).

## Run

Start the backend first on `http://127.0.0.1:18421`, then:

```bash
cd frontend
npm install
npm start
```

The UI listens on `http://127.0.0.1:18422` and proxies `/api` to the backend.

Pick an acting adjuster in the header. The app sends that id as `X-Adjuster-Id`. Writes send `If-Match` with the claim version. A stale version shows a conflict banner and reloads the claim.

## Tests

```bash
npm test
```

## State

TanStack Query holds server state: caseload, exposure, claim detail, notes, events, documents, and messages. Filters, forms, and the conflict banner stay in component signals. Successful writes invalidate the affected queries.
