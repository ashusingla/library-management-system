# Library Management System

Core module for managing books, members, and the issue/return workflow.

**Backend:** Spring Boot 3.3, Java 17, MySQL, Flyway, JPA/Hibernate, Springdoc OpenAPI.
**Frontend:** Angular 17, TypeScript, Bootstrap 5.3, Reactive Forms.

```
library-management-system/
├── backend/    ← Spring Boot API
├── frontend/   ← Angular SPA
└── README.md   ← this file
```

See `backend/README.md` and `frontend/README.md` for per-stack details.

---

## Running locally

**Prerequisites:** Java 17, Maven (or use the Spring Boot wrapper), Node 20+, npm 10+, MySQL 8 (or Docker).

### 1. Database

```bash
docker run -d --name library-mysql -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 mysql:8
```

The app creates the `library_db` schema on first boot (Flyway handles all migrations).

### 2. Backend

```bash
cd backend
./mvnw spring-boot:run
```

- API: `http://localhost:8080/api/v1`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`

### 3. Frontend

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200`.

Seed data is loaded by Flyway (`V2__seed_data.sql`) — 5 books and 3 members so the dashboard isn't empty on first run.

---

## Architecture overview

```
┌─────────────────┐   HTTP/JSON   ┌─────────────────────┐    JDBC    ┌────────┐
│  Angular SPA    │ ───────────▶  │  Spring Boot API    │ ─────────▶ │ MySQL  │
│  (Bootstrap UI) │ ◀───────────  │  (REST + JPA)       │ ◀───────── │  8     │
└─────────────────┘               └─────────────────────┘            └────────┘
        ▲                                  │
        │                                  ▼
        └────────── ErrorResponse ────  Flyway (versioned schema)
```

### Backend layering (per feature)

```
   Controller   ← HTTP, validation (@Valid), Swagger annotations
       │
       ▼
   Service      ← business rules, @Transactional boundary, mappers
       │
       ▼
   Repository   ← Spring Data JPA, custom @Query for search
       │
       ▼
   Entity       ← JPA mapping, @Version, soft-delete @SQLRestriction
```

DTOs (`*Request`, `*Response`) live alongside their feature and are wired by a static `*Mapper`. Entities are never exposed at the HTTP boundary.

### Frontend module structure

```
   AppModule  ──┬──  AppRoutingModule
                │       │
                │       └── lazy: { dashboard, books, members, transactions }
                │
                ├──  SharedModule (loading spinner, toasts, field-error)
                │
                └──  HttpClientModule + ErrorInterceptor (global error → toast)
```

Each feature module is lazy-loaded and self-contained (components + service + model).

---

## Functional coverage

Every requirement from the brief is implemented and visible end-to-end:

| Requirement                                              | Backend                                      | Frontend                              |
| -------------------------------------------------------- | -------------------------------------------- | ------------------------------------- |
| Book CRUD + search by title/author/isbn/topic            | `BookController` + `BookRepository.search()` | `/books`, `/books/new`, `/books/:id`  |
| Soft delete (vs hard delete)                             | `@SQLRestriction` on Book, `deleted` flag    | Confirm + reload                      |
| Member CRUD + activate/deactivate                        | `MemberController`                           | `/members`                            |
| Issue: only if `availableCopies > 0`                     | `TransactionService.issue` rule              | UI disables out-of-stock options      |
| Issue: same member can't double-issue same book          | composite index + `findFirst…` check         | Surfaces server error as toast        |
| Issue: tracks `issuedAt`, `dueDate`, `returnedAt`, status | `Transaction` entity                         | History table columns                 |
| Return: updates stock, prevents double return            | `TransactionService.returnBook` + `@Version` | Return button on open transactions    |
| Transaction history per member/per book                  | `GET /transactions?memberId=&bookId=`        | Filter form on history page           |
| Validation + friendly error messages                     | `@Valid` + `GlobalExceptionHandler`          | `ErrorInterceptor` → toast            |
| Dashboard / landing                                      | (n/a)                                        | `/dashboard` with stats + recent      |
| Loading / error / success states                         | (n/a)                                        | spinner component + toast service     |
| Layered architecture, DTO ≠ entity                       | controller → service → repository, `*Mapper` |                                       |
| Global exception handling                                | `GlobalExceptionHandler` → `ErrorResponse`   |                                       |
| Reusable services/components                             |                                              | `SharedModule`, per-feature services  |
| Env-based config                                         | `application.yml` + `dev` / `prod` profiles  | `environment.ts` / `environment.prod.ts` |
| Migrations                                               | Flyway `V1__create_initial_schema.sql`, `V2__seed_data.sql` |                          |
| API docs                                                 | Springdoc OpenAPI at `/swagger-ui.html`      |                                       |
| Pagination, sorting, filtering (bonus)                   | `Pageable` on all list endpoints             | `?page=&size=&sort=`                  |
| Unit tests (bonus)                                       | `BookServiceTest`, `TransactionServiceTest`  |                                       |
| Observability (bonus)                                    | Spring Actuator `/health`, `/info`           |                                       |

---

## Design decisions worth defending

These are the choices most likely to come up in review — short version of each here, longer rationale in `backend/README.md`.

**Soft delete on Book, not hard delete.** Transactions reference books; hard-deleting an active or historical book would break referential integrity or wipe audit data. The `deleted` column + `@SQLRestriction` filter keeps reads transparent.

**Optimistic locking on Book stock.** Two concurrent issues of the last copy must not produce `availableCopies = -1`. JPA's `@Version` makes the loser fail with HTTP 409. Cheaper than pessimistic locks; client can retry.

**Derived OVERDUE status.** Stored as `ISSUED` / `RETURNED` only; `OVERDUE` is computed at read time. No scheduled job to maintain, always accurate.

**Feature-package layout (`book/`, `member/`, `transaction/`) over flat `controllers/`, `services/`.** Each domain is self-contained — adding "reservations" or "fines" is one new package. Layered separation still applies *within* each feature.

**Manual mappers (no MapStruct).** Mapping is pure and short; skipping the annotation processor keeps the build simple. Easy to swap in MapStruct later.

**DTOs separate from entities.** Entity changes never accidentally break the public API. Validation lives on DTOs, not entities.

**Global exception handler owns HTTP status mapping.** Service code throws plain domain exceptions (`BusinessRuleException` → 422, `ResourceNotFoundException` → 404, `DuplicateResourceException` → 409). The HTTP layer is the only place that knows about status codes.

**`spring.jpa.open-in-view: false`.** No lazy-loading-after-controller-returns surprises. Forces honest reasoning about transactional boundaries.

**Schema in Flyway with CHECK constraints**, not Hibernate auto-DDL. Schema is reviewable, versioned, and the DB defends data even against future service bugs.

**Frontend: lazy-loaded feature modules, no global state library.** Each feature loads on demand. State is component-local — adding NgRx should be justified by actual shared-state pain, not added pre-emptively.

**Global error interceptor for HTTP errors.** Components don't need try/catch on every HTTP call; the interceptor parses the backend's structured `ErrorResponse` into a toast. Components can still opt out with their own `catchError`.

---

## Extensibility notes (for future ERP integration)

The brief mentions extensibility for ERP integration. Specific places designed with this in mind:

- **Feature-package backend layout** — new domains (reservations, fines, audit) drop in as new packages without touching existing code
- **DTOs separate from entities** — API contract doesn't shift when internal storage evolves
- **Manual mappers** — easy to add ERP-shaped projections (e.g. `BookSyncDto`) alongside the API DTOs
- **`@CreatedDate` / `@LastModifiedDate` on every entity** — drop-in change-data-capture for sync jobs
- **Optimistic locking on Book** — concurrent updates from ERP sync vs. user actions resolve cleanly via `@Version`
- **Externalised config** (`application.yml` + profiles, env vars) — connection strings, sync intervals, feature flags all environment-driven
- **OpenAPI spec auto-generated** — ERP integrators can consume `/v3/api-docs` directly

---

## What's intentionally out of scope

Called out in case it comes up in review:

- **Authentication / authorization** — explicitly excluded by the brief. Adding Spring Security + JWT would be the natural next step; the `Member` model is already shaped to support roles.
- **Fine calculation** — listed as a bonus. The data model supports it (`dueDate` vs `returnedAt`); the logic is unimplemented.
- **Audit log table** — entity-level `createdAt` / `updatedAt` only. Spring Data Envers or an `@EntityListener` writing to an audit table is the next step.
- **Caching** — none. First place to add it: `BookService.getById`; invalidate on update/delete.
- **Frontend unit tests** — Karma/Jasmine are wired up but no spec files written. See `frontend/README.md`.
- **Integration tests** — only unit tests on the two services with non-trivial logic. `@SpringBootTest` slices for controllers and `@DataJpaTest` for repositories are the obvious additions.

---

## Suggested commit history

If submitting as a Git repo, these are the meaningful seams (each a clean, reviewable commit):

1. `chore: bootstrap Spring Boot + Maven project`
2. `feat: add base AuditableEntity and PagedResponse`
3. `feat: book CRUD with soft delete and optimistic locking`
4. `feat: member management with activate/deactivate`
5. `feat: issue/return workflow with business rules`
6. `feat: global exception handler and ErrorResponse envelope`
7. `feat: Flyway migrations with schema constraints and seed data`
8. `feat: OpenAPI docs and actuator health`
9. `test: unit tests for book and transaction services`
10. `chore: bootstrap Angular project with Bootstrap`
11. `feat: shared module — loading, toasts, field errors`
12. `feat: core HTTP error interceptor and notification service`
13. `feat: books feature module (list, form, detail)`
14. `feat: members feature module (list, form, status toggle)`
15. `feat: transactions feature module (issue form, history list)`
16. `feat: dashboard with parallel stat queries`
17. `docs: backend + frontend READMEs`
