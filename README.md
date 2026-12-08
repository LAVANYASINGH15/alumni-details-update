# Alumni Details Update (Topic 8.3) · Academic-ERP

Alumni sign in with Google and update their **contact information**, **educational qualifications**, and
**organisations worked / working for** (chosen from a drop-down). An administrator registers alumni and
maintains the organisation list.

| Layer | Technology |
|---|---|
| Front-end | React 18 + Vite, React Router, Axios |
| Back-end | Spring Boot 3.3 (Java 17), Spring MVC, Spring Data JPA / Hibernate, Bean Validation |
| Security | Spring Security, Google OAuth2 / OIDC login, role-based access (ADMIN, ALUMNI), CSRF protection |
| Database | MySQL 8 (scripts in `database/`) |

## Project layout
```
backend/    Spring Boot app  (controller -> service -> repository -> model, dto, exception, security, config)
frontend/   React app        (pages, components, api.js, validators.js)
database/   create_alumni_erp.sql, alter_alumni_erp.sql, insert_alumni_erp.sql
docs/       DB design PDF generator + the generated PDF, VIVA_GUIDE.md
```

## 1. Database
1. Open `database/insert_alumni_erp.sql` and **replace the placeholder emails** with your real Gmail accounts:
   `admin.demo@gmail.com` (admin) and `alumni.one@gmail.com` (normal user). Use two different accounts.
2. Run, in order:
   ```bash
   mysql -u root -p < database/create_alumni_erp.sql
   mysql -u root -p < database/alter_alumni_erp.sql
   mysql -u root -p < database/insert_alumni_erp.sql
   ```

## 2. Google OAuth client
Google Cloud Console -> APIs & Services -> Credentials -> *Create credentials* -> **OAuth client ID** -> Web application.
- Authorised JavaScript origin: `http://localhost:5173`
- Authorised redirect URI: `http://localhost:5173/login/oauth2/code/google`
- OAuth consent screen: keep it in *Testing* and add both Gmail accounts under **Test users**.

## 3. Run
```bash
# terminal 1 - back-end (http://localhost:8080)
export GOOGLE_CLIENT_ID=...  GOOGLE_CLIENT_SECRET=...  DB_USER=root  DB_PASSWORD=...
cd backend && mvn spring-boot:run

# terminal 2 - front-end (http://localhost:5173)
cd frontend && npm install && npm run dev
```
Always browse through **http://localhost:5173**. Vite forwards `/api`, `/oauth2` and `/login/oauth2` to Spring Boot,
so the session cookie is same-origin and the Google redirect URI matches.

Tests: `cd backend && mvn test`.

## 4. REST API
| Method & path | Role | Purpose |
|---|---|---|
| `GET /api/me` | any | who is signed in, role |
| `GET /api/organisations` | any | drop-down values |
| `GET /api/alumni/me` | ALUMNI | own profile with education and organisations |
| `PUT /api/alumni/me/contact` | ALUMNI | update contact number |
| `GET/POST /api/alumni/me/education`, `PUT/DELETE .../education/{id}` | ALUMNI | qualifications |
| `GET/POST /api/alumni/me/organisations`, `PUT/DELETE .../organisations/{id}` | ALUMNI | organisations worked for |
| `GET/POST /api/admin/alumni`, `GET/DELETE /api/admin/alumni/{id}` | ADMIN | register / view / remove alumni |
| `POST /api/admin/organisations`, `PUT/DELETE .../{id}` | ADMIN | manage organisation list |
| `POST /api/auth/logout` | any | sign out |

Errors are always JSON: `{ timestamp, status, error, message, fieldErrors, path }`.

## 5. Demo script

**Normal flow** (alumni account): sign in -> change contact number -> add a qualification -> edit it -> add an
organisation from the drop-down (tick "I currently work here") -> edit it -> delete it -> sign out.
**Admin account:** register an alumnus -> view their profile -> add an organisation -> try to delete an organisation in use -> sign out.

**Exception flow** (all handled, none returns 500):

| Try this | Result |
|---|---|
| Contact number `12345` or `abc` | 400, message under the field |
| Passing year before joining year / in the future | 400, message under the field |
| Same qualification twice | 409 "already in your profile" |
| Leaving date before joining date | 400, message under the field |
| Same organisation + position + joining date twice | 409 |
| Add organisation with nothing selected | 400 "Select an organisation" |
| Admin: duplicate organisation name | 409 |
| Admin: delete an organisation alumni still use | 409 with count |
| Admin: register an email / roll number that exists | 409 |
| Sign in with a Google account not in `app_user` | back to sign-in page with "not registered" |
| Alumni opens `/admin` in the browser | redirected to `/alumni` |
| Alumni calls `/api/admin/alumni` | 403 JSON |
| Call any `/api/*` while signed out | 401 JSON |
| Edit / delete another alumnus's record id | 404 (records are looked up per signed-in owner) |
| Stop MySQL, then save | "Something went wrong on our side" (500 handled generically, details only in the server log) |

See `docs/VIVA_GUIDE.md` for the "where do I change X?" map.
