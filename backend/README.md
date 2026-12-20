# Backend

Spring Boot API for the ProtectYou Claims Workbench.

Implements [`../openapi/claims-workbench.yaml`](../openapi/claims-workbench.yaml) with a layered structure:

- `controller` HTTP endpoints
- `service` lifecycle, SLA, concurrency, and audit rules
- `repository` Spring Data JPA access to SQLite

## Run

```bash
cd backend
./mvnw spring-boot:run
```

The API listens on `http://127.0.0.1:18421`.

Seeded adjuster ids: `adj-uk-1`, `adj-ie-1`, `adj-de-1`, `adj-fr-1`, `adj-nl-1`, `adj-es-1`.

Example:

```bash
curl -H "X-Adjuster-Id: adj-uk-1" http://127.0.0.1:18421/api/v1/claims
```

## Test

```bash
./mvnw test
```
