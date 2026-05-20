# Library Management System — Frontend

Angular 17 / TypeScript / Bootstrap 5.3.

## Quick start

```bash
npm install
npm start
```

Dev server runs at `http://localhost:4200` and points at the backend at `http://localhost:8080/api/v1` (configured in `src/environments/environment.ts`).

The backend's CORS config allows `http://localhost:4200` by default — no proxy needed.

## Project layout

```
src/app/
├── core/                   ← cross-cutting (interceptors, models, services)
│   ├── interceptors/       ← ErrorInterceptor — global toast on HTTP errors
│   ├── models/             ← Page<T>, ApiError (matches backend envelopes)
│   └── services/           ← NotificationService
├── shared/                 ← reusable widgets (loading spinner, toasts, field errors)
└── features/               ← lazy-loaded feature modules
    ├── dashboard/
    ├── books/              ← list, form, detail, service, models
    ├── members/             ← list, form, service, models
    └── transactions/       ← issue form, history list, service, models
```

Each feature module owns its components, services, and models — keeps related code physically close and makes lazy loading the default.

## Key choices

**Lazy-loaded feature modules.** `AppRoutingModule` only references modules via `loadChildren`, so the initial bundle stays small. Adding "reservations" tomorrow is one more entry; no code touched in existing features.

**Reactive forms everywhere.** Type-safe `FormControl`/`FormGroup` with explicit validators. The `<app-field-error>` component renders validation feedback uniformly across the app.

**Global error interceptor.** `ErrorInterceptor` parses the backend's `ErrorResponse` envelope (status, message, optional `fieldErrors`) and surfaces it as a toast — components don't need per-call error handling, but can still react via their own `catchError` if needed.

**Debounced search.** `BookListComponent` and `MemberListComponent` pipe the search input through `debounceTime(300)` + `distinctUntilChanged()` — no API hammering on every keystroke.

**Service layer doesn't subscribe.** Services return `Observable`s; components subscribe. Lets callers compose, retry, and unsubscribe predictably.

**Native confirm dialogs.** For delete and return actions. A production app would swap in an `ng-bootstrap` modal for better UX and accessibility — the call sites are localized so the swap is mechanical.

**Issue form filters to ACTIVE members and disables out-of-stock books.** Mirrors backend rules client-side so the user gets immediate feedback. Server-side rules still run (defence in depth).

## Pages

| Route                        | Component               |
| ---------------------------- | ----------------------- |
| `/dashboard`                 | Stats + recent activity |
| `/books`                     | List with search + paging |
| `/books/new`                 | Create form             |
| `/books/:id`                 | Detail view             |
| `/books/:id/edit`            | Edit form               |
| `/members`                   | List with activate/deactivate |
| `/members/new` / `:id/edit`  | Form                    |
| `/transactions`              | History with filters and return button |
| `/transactions/issue`        | Issue form              |

## Build for production

```bash
npm run build:prod
# Output: dist/library-management-frontend/
```

In `environment.prod.ts` the API base is `/api/v1` (relative) — assumes the frontend is served behind the same origin as the API (typical with a reverse proxy in front of both).

## What's deliberately NOT in scope

- Unit tests — Karma/Jasmine are wired up in `package.json` but no spec files written. Real next step: `BookListComponent` rendering, `TransactionService.issue` HTTP shape, `ErrorInterceptor` envelope parsing.
- State management library — no NgRx / Akita. State is component-local. For a single-team CRUD app of this size that's the right call; adding a global store should be justified by actual shared-state pain, not added pre-emptively.
- Auth UI — explicitly out of scope per the brief.
