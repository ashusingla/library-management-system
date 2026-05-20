# Library Management System — Backend

Spring Boot 3.3 / Java 17 / MySQL / Flyway / JPA.

## Quick start

```bash
# 1. Start MySQL (any of these works)
docker run -d --name library-mysql -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 mysql:8

# 2. Run the app (creates schema via Flyway on first boot)
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.
Swagger UI: `http://localhost:8080/swagger-ui.html`.
Health: `http://localhost:8080/actuator/health`.

Default DB config (override via env vars):

| Variable      | Default                                                |
| ------------- | ------------------------------------------------------ |
| `DB_USERNAME` | `root`                                                 |
| `DB_PASSWORD` | `root`                                                 |
| DB URL        | `jdbc:mysql://localhost:3306/library_db` (auto-created) |

Profiles: `dev` (default, verbose SQL, seed data), `prod` (env-driven, quiet).

## Project layout

Feature-package layout, not a flat `controllers/services/repositories/`:

```
com.library
├── book/         ← entity, repo, service, controller, dto/, mapper
├── member/       ← same shape
├── transaction/  ← same shape (the issue/return workflow)
├── exception/    ← GlobalExceptionHandler + domain exceptions
├── common/       ← AuditableEntity, PagedResponse
└── config/       ← CORS, OpenAPI
```

Why feature-packages? Each domain is self-contained — adding a new module (reservations, fines, audit logs) is one new package, no rummaging through six flat directories. Layered separation (controller → service → repository) still applies *within* each feature.

## Key design choices (and why)

**Soft delete on Book.** Transactions reference books; hard-deleting a book would orphan history or require cascade deletes that wipe legitimate audit data. `@SQLRestriction("deleted = false")` makes every JPA read transparently filter deleted rows, so service code doesn't need to remember.

**Optimistic locking on Book.** A `@Version` field guards `availableCopies`. Two concurrent `issue()` calls on the same book will race the version check — the loser fails with HTTP 409 and the client can retry. Cheaper and simpler than pessimistic row locks.

**Issue/return atomicity.** `TransactionService.issue()` and `returnBook()` are `@Transactional` and mutate two aggregates (Book stock + Transaction row) in one commit boundary. If anything throws, both rollback together.

**Derived OVERDUE status.** Stored statuses are `ISSUED` / `RETURNED` only. `OVERDUE` is computed at read time in `TransactionMapper` by comparing `dueDate` to today. This avoids needing a scheduled job to flip statuses and means the value is always current.

**Cannot delete a book with active loans.** `BookService.delete()` checks `totalCopies - availableCopies > 0` first. Prevents accidentally erasing inventory that's still out.

**Cannot reduce `totalCopies` below issued count.** `BookService.update()` enforces this — otherwise stock math goes negative.

**Manual DTO mappers.** No MapStruct. The mapping is pure, three lines per field, and skipping the annotation processor keeps the build simple. Trade-off: more typing as the domain grows.

**`open-in-view: false`.** Disabling OSIV forces explicit transactional boundaries — lazy associations can't leak into the view layer. Required for honest reasoning about transactions.

**Flyway with explicit constraints.** Schema lives in `V1__create_initial_schema.sql`. CHECK constraints (`available_copies <= total_copies`, etc.) defend the data even if a future service bug tries to write inconsistent state. Hibernate runs in `validate` mode against the Flyway schema.

**Global exception handler.** All exceptions funnel through `GlobalExceptionHandler` into a single `ErrorResponse` envelope. Service code throws domain exceptions (`BusinessRuleException`, `DuplicateResourceException`, `ResourceNotFoundException`) without knowing about HTTP status codes — the handler owns the mapping.

## API surface

All routes prefixed with `/api/v1`. Full schema in Swagger UI.

| Verb   | Path                            | Notes                                           |
| ------ | ------------------------------- | ----------------------------------------------- |
| GET    | `/books?q=&page=&size=&sort=`   | Free-text search across title/author/isbn/category |
| GET    | `/books/{id}`                   |                                                 |
| POST   | `/books`                        | 201 Created with Location                       |
| PUT    | `/books/{id}`                   |                                                 |
| DELETE | `/books/{id}`                   | Soft delete; 422 if copies are still out        |
| GET    | `/members?q=&page=&size=`       |                                                 |
| POST   | `/members`                      |                                                 |
| PUT    | `/members/{id}`                 |                                                 |
| POST   | `/members/{id}/activate`        |                                                 |
| POST   | `/members/{id}/deactivate`      |                                                 |
| POST   | `/transactions/issue`           | Body: `{ bookId, memberId, dueDate? }`          |
| POST   | `/transactions/{id}/return`     | Idempotency rule: 422 if already returned       |
| GET    | `/transactions?memberId=&bookId=&page=&size=` | Per-member or per-book history     |

### Error envelope

Every non-2xx response:

```json
{
  "timestamp": "2026-05-18T12:34:56Z",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "No available copies for this book",
  "path": "/api/v1/transactions/issue",
  "fieldErrors": [
    { "field": "isbn", "message": "isbn is required" }
  ]
}
```

`fieldErrors` is only populated for `@Valid` failures.

## Tests

```bash
./mvnw test
```

Unit tests on the two services with non-trivial logic:

- `BookServiceTest` — create / duplicate ISBN / `availableCopies > totalCopies` / not-found
- `TransactionServiceTest` — no available copies / inactive member / duplicate active loan / default due date / already-returned

Integration tests are intentionally omitted from this submission; the test pyramid in a real project would add `@SpringBootTest` slices for controllers + `@DataJpaTest` slices for repositories.

## What's deliberately NOT in scope

- Authentication / authorization — explicitly out per the brief
- Fine calculation — listed as a bonus; the data model supports it (compute from `dueDate` vs `returnedAt`) but the logic is unimplemented
- Caching — none yet. Right place to add it would be `BookService.getById`; invalidate on update/delete
- Audit log table — only entity-level `createdAt`/`updatedAt`. Spring Data Envers or an `@EntityListener` would be the next step
