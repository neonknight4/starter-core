# Development Plan

Plan razvoja za `starter-core`. Cuva dogovorene sledece korake koji jos nisu implementirani.

---

## Zavrseno

### Auth & infrastruktura
- Login/logout (user + admin), sesija (`SessionKeys`), `AuthFilter`, `LocaleFilter`
- Onboarding flow (`must_change_password`), role-based pristup (SUPERADMIN / ADMIN / REGULAR_USER)
- i18n (sr/en), `ResourceBundleMap`, `LocaleFilter` injekcija `${i18n['key']}` u JSP
- Multilanguage setup: aktivni jezici iz tabele `app_language`, language switcher sa flag ikonama
- HTTP security headeri u `AuthFilter` (X-Content-Type-Options, X-Frame-Options, Cache-Control)
- Favicon (SVG, indigo logo motiv), modularan CSS design sistem

### User zona
- Home stranica
- Profil: avatar upload, promena emaila, promena lozinke, promena punog imena
- Onboarding flow za nove korisnike

### Admin zona
- Login, dashboard sa pregledom metrika
- Kreiranje korisnika (role-aware: admin ne moze kreirati superadmin)
- Aktivacija / deaktivacija korisnika
- Reset lozinke (admin postavlja privremenu, `must_change_password = 1`)
- Paginacija korisnicke liste (DB-level, `UserFilter`, 10/strana, numerisana navigacija)
- Filteri: pretraga po imenu/emailu, rola, status
- Edit korisnika — posebna stranica `/admin/edit-user.xhtml`, role-aware, email uniqueness
- Admin profil stranica `/admin/profile.xhtml` — ime, email, lozinka, avatar (JSF + ajax)
- PBKDF2WithHmacSHA256 zamena SHA-256 (salt + 65536 iteracija, seed fajlovi azurirani)
- `badge-superadmin` — vizuelno razlikovanje SUPERADMIN od ADMIN u listi
- Avatar u sidebar user chipu na svim admin i user stranicama
- Audit log: tabela `app_audit_log` (id, event_type, actor_id, target_user_id, ip_address, details, created_at); 10 event tipova; integrisan u LoginServlet, LogoutServlet, AdminLoginBean, AdminDashboardBean, EditUserBean; paginisani prikaz `/admin/audit-log.xhtml`; AuditLogService swallows exceptions — neuspešan log nikad ne rupa glavni flow
- Rate limiting: `RateLimitFilter` — in-memory, IP-based, 10 pokušaja / 15 min; pokriva `/login` (jedini login endpoint)
- Refaktor na feature-based (vertical slice) pakete: `user/`, `user/avatar/`, `audit/`, `auth/`, `language/`, `api/`, `api/token/`, `admin/`, `util/dao/`; stari flat paketi (`beans/`, `dao/`, `model/`, `service/`, `servlet/`) uklonjeni
- `BaseDao` u `util/dao/` — eliminisan boilerplate try-with-resources u svim DAO klasama (`queryOne`, `queryList`, `execute`, `queryCount`)
- API osnova: `BaseApiServlet` (`api/`), `ApiToken/Dao/Service` (`api/token/`), `ApiAuthFilter` (`web/`), `CorsFilter` (`web/`), tabela `api_token` (`007_create_api_token.sql`)
- REST JSON API (`/api/*`): 16 endpointa — `POST /api/auth/login`, `DELETE /api/auth/logout`, `GET /api/me`, `PUT /api/me/fullname|email|password`, `POST|DELETE /api/me/avatar`, `GET /api/admin/dashboard`, `GET|POST /api/admin/users`, `GET|PUT|DELETE /api/admin/users/{id}`, `POST /api/admin/users/{id}/activate|deactivate|reset-password`, `GET /api/admin/audit-log`; svi state-changing pozivi loguju audit event
- OpenAPI 3.0.3 statički spec (`assets/openapi.yaml`) + Swagger UI CDN (`api-docs.jsp`); javno dostupno bez logina
- Refresh token mehanizam: access token TTL = 1h, refresh token TTL = 90 dana; `POST /api/auth/refresh` rotira access token bez re-logina; `008_alter_api_token_refresh.sql` dodaje `refresh_token` + `refresh_expires_at` na tabelu `api_token`
- `GET /api/avatar/{userId}` — javan API endpoint za sliku avatara (bez autentifikacije); `ApiAvatarServlet` u `user/avatar/`
- Unified login flow: uklonjen `admin/login.xhtml` i `AdminLoginBean.login()`; svi korisnici loguju se kroz jedan `/login` endpoint; `LoginServlet` preusmerava zavisno od role (admin → dashboard, user → home); `data-role` atribut na svim admin stranicama (`admin` ili `superadmin`) kontroliše CSS temu; dodat `[data-role="superadmin"]` u `tokens.css` sa purple akcentom
- Mail infrastruktura: `EmailService` (fail-silent SMTP, HTML template loader, `escapeHtml`); `AppConfig` proširen mail config (host/port/user/password/from/tls iz env varijabli ili JVM props); HTML template `verify.html` i `welcome.html` u `WEB-INF/mail-templates/`
- Rucna registracija: `RegisterServlet` (`GET/POST /register`), `register.jsp`, admin settings toggle (`AppSettingService` sa 60s cache, `SettingsBean`, `settings.xhtml`); `009_create_app_setting.sql` + `104_seed_app_setting.sql`; `LocaleFilter` injektuje `${registrationEnabled}`
- Email verifikacija pri registraciji: token (`UUID` 32 hex, 128-bit entropija, 24h) čuva se inline na `app_user` (`email_token`, `email_token_expires_at`); `010_alter_app_user_email_token.sql`; `VerifyServlet` (`GET /verify?token=xxx`); `RegisterServlet` builduje base URL iz request konteksta (radi i u dev i u produkciji bez hardcode); `LoginServlet` razlikuje email-pending od netačnih kredencijala; `EMAIL_VERIFIED` audit event; "Email na čekanju" onboarding status u admin dashboardu

---

### Sprint 8 — Web security hardening + password reset

#### CORS fix (V008)
- `CorsFilter` — konfigurabilan whitelist umesto `*`; default `localhost` za dev

#### Secure cookies (V009)
- `web.xml` session-config: `HttpOnly`, `SameSite=Strict` programatski u `AuthFilter`

#### CSRF zaštita na JSP formama (V003)
- `CsrfFilter` generiše per-session token, čuva u sesiji
- Hidden field `<input type="hidden" name="_csrf" value="...">` na svim POST formama (login.jsp, register.jsp, profile forme)
- Filter proverava token na svakom POST — 403 ako se ne poklapa
- JSF forme su zaštićene View State mehanizmom — filter pokriva samo JSP

#### Rate limit fix (V010 + V011)
- `RateLimitFilter` — ukloniti poverenje u `X-Forwarded-For`; dodati `/api/auth/login` u pokrivenost

#### Forgot password flow
- Korisnik unosi email na `/forgot-password.jsp`
- Generiše se reset token (UUID, 1h TTL), čuva inline na `app_user` (slično email_token)
- `EmailService.sendPasswordResetEmail()` šalje link `/reset-password?token=xxx`
- `ResetPasswordServlet` validira token, prikazuje formu za novu lozinku, upisuje hash, briše token
- Audit event `PASSWORD_RESET_VIA_EMAIL`

---

### Backlog — Auth & bezbednost

#### Account lockout per-user
- Tabela `app_user` dobija kolonu `failed_login_attempts INT DEFAULT 0` i `locked_until TIMESTAMP NULL`
- `LoginServlet`: posle N neuspelih pokušaja (npr. 5) → `locked_until = NOW() + 15 min`
- `AuthService` proverava `locked_until` pre autentifikacije
- Admin može ručno da otključa korisnika sa dashboard-a
- Audit event `ACCOUNT_LOCKED`

#### Export korisnika u CSV
- Admin dashboard: dugme "Eksportuj CSV" u toolbar-u liste korisnika
- `GET /admin/users/export` — `AdminExportServlet`, primenjuje iste filtere kao i lista
- Vraća `text/csv; charset=UTF-8`, header `Content-Disposition: attachment; filename=users.csv`
- Kolone: ID, email, puno ime, rola, status, datum registracije

---

### Sprint 5 — Mobilna integracija

Zavisi od izabranog stack-a (React Native / Flutter / nativni Android).

#### Push notifikacije
- FCM integracija na backend strani (HTTP v1 API)
- Nova tabela `device_token`: user_id, fcm_token, platform, created_at
- `POST /api/me/device-token` — registracija uredjaja
- Servis za slanje notifikacija (koristi se iz audit/admin logike)

---

### Backlog — Infrastruktura

#### Scheduled jobs infrastruktura
- Jakarta EE `@Schedule` bean (bez Quartz-a) za periodične taskove
- Nova tabela `app_job_log`: job_name, started_at, finished_at, status (SUCCESS/FAILURE), details
- `JobLogDao` + `JobLogService` (swallows exceptions — neuspešan log ne rupa job)
- Primer job-a: brisanje isteklih email tokena (`email_token_expires_at < NOW()`)

---

## Tehnicke napomene

- Svaka nova tabela = novi numerisani SQL fajl u `db/mysql/`
- Nema automatskih testova, nema Spring-a, nema ORM-a
- AJAX/parcijalni update podrazumevano za sve JSF interakcije
- REST API treba da vraca konzistentnu JSON strukturu: `{"ok": true, "data": {...}}` / `{"ok": false, "error": "..."}`
