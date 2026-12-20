# ProtectYou Claims UI

Angular workbench for ProtectYou adjusters. It calls only the API in [`../openapi/claims-workbench.yaml`](../openapi/claims-workbench.yaml). Full run instructions are in the [root README](../README.md).

Start the backend on `http://127.0.0.1:18421`, then:

```bash
npm install
npm start
npm test
```

The UI listens on `http://127.0.0.1:18422` and proxies `/api` to the backend. `npm test` needs Chrome.

TanStack Query holds caseload, exposure, claim detail, notes, events, documents, and messages. Filters, forms, and the conflict banner stay in component signals. The caseload assignee filter defaults to the acting adjuster. Writes send `If-Match`. A `VERSION_CONFLICT` reloads the claim. Open on a document fetches the stored file with `X-Adjuster-Id`.
