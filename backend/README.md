# Backend

Spring Boot API for the ProtectYou Claims Workbench. Run and test instructions are in the [root README](../README.md).

The API implements [`../openapi/claims-workbench.yaml`](../openapi/claims-workbench.yaml):

- `controller` HTTP endpoints
- `service` lifecycle, SLA, concurrency, and audit rules
- `repository` Spring Data JPA access to SQLite

Windows:

```bat
mvnw.cmd spring-boot:run
mvnw.cmd test
```

macOS or Linux:

```bash
./mvnw spring-boot:run
./mvnw test
```

The API listens on `http://127.0.0.1:18421`. Call it with an `X-Adjuster-Id` header such as `adj-uk-1`. That id must match the claim assignee, except for unassigned claims. A missing document `category` returns `400`. Stored files can be downloaded from `GET /api/v1/claims/{claimId}/documents/{documentId}`.
