# Viva guide - where to change what

## How a request flows
React component -> `api.js` (axios, cookie + CSRF header) -> Spring Security filter chain (session, role check)
-> **Controller** (HTTP + `@Valid`) -> **Service** (business rules, `@Transactional`) -> **Repository** (Spring Data JPA)
-> **Entity** -> MySQL. Failures are converted to JSON by `GlobalExceptionHandler`.

## How login works (Google OAuth + RBAC)
1. Sign-in page links to `/oauth2/authorization/google` (Spring Security starts the OAuth2 authorization-code flow).
2. Google authenticates the person and redirects to `/login/oauth2/code/google`.
3. `CustomOidcUserService` reads the verified email, looks it up in `app_user`, and grants `ROLE_ADMIN` or `ROLE_ALUMNI`.
   Not found -> login fails -> `/signin?error=unregistered_user`.
4. `SecurityConfig` protects `/api/admin/**` (ADMIN) and `/api/alumni/**` (ALUMNI). React route guards (`App.jsx`) are only for UX.
5. Session cookie (JSESSIONID) keeps the user signed in; CSRF token travels in the `XSRF-TOKEN` cookie / `X-XSRF-TOKEN` header.

## Change map
| I want to... | Change |
|---|---|
| Add a field to education (e.g. `grade`) | `alter_` SQL (new column) -> `AlumniEducation` entity -> `EducationRequest` / `EducationResponse` -> `EducationService.apply` + `Mappers` -> `EducationSection.jsx` form + table, `validators.js` |
| Change phone-number rule | `ContactUpdateRequest` / `CreateAlumniRequest` regex + `PHONE_RE` in `validators.js` |
| Add a business rule (e.g. max 5 organisations) | `WorkHistoryService.add` (throw `BadRequestException` / `ConflictException`) |
| Add a new REST endpoint | method in a controller -> service method -> repository query; permit by path in `SecurityConfig` |
| Add a new role (e.g. `STAFF`) | `Role` enum, `ck_app_user_role` check in SQL, `SecurityConfig` matchers, `App.jsx` routes |
| Make an admin / alumnus | insert a row in `app_user` (email + role); alumni also need an `alumni` row (admin screen does both) |
| Change which pages a role sees | `Protected` + routes in `App.jsx`, `homeFor()` |
| Change error wording / status codes | `GlobalExceptionHandler`, exception classes |
| Change DB name / credentials | `backend/src/main/resources/application.yml` or env vars |
| Change the drop-down data | Admin -> Organisations tab, or `insert_alumni_erp.sql` |
| Change look and feel | `frontend/src/styles.css` (CSS variables at the top) |

## Likely questions
- **Why DTO records instead of returning entities?** Avoid leaking internals/lazy-loading errors, control the JSON contract.
- **Why `ddl-auto: validate`?** The SQL scripts own the schema; Hibernate only checks entities match.
- **Why `open-in-view: false`?** Lazy loading happens only inside service transactions; mapping to DTOs is done there.
- **How is one alumnus prevented from editing another's data?** Controllers never take an alumnus id; the service resolves
  the Alumni from the signed-in email and looks records up with `findByIdAndAlumniId`.
- **Why 409 vs 400 vs 404?** 400 = invalid input, 409 = valid input that conflicts with existing data, 404 = does not exist for this user.
- **Why CHECK/UNIQUE in the DB when the service validates?** Defence in depth: concurrent requests or direct SQL cannot break rules.
- **Why is `leaving_date` nullable?** NULL = currently working there; no redundant flag.
- **Why a drop-down?** Normalised master data; no spelling variants; admin controls the list.
