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
- Rate limiting: `RateLimitFilter` — in-memory, IP-based, 10 pokušaja / 15 min; pokriva `/login`, `/register`, `/api/auth/login`
- Refaktor na feature-based (vertical slice) pakete: `user/`, `user/avatar/`, `audit/`, `auth/`, `language/`, `api/`, `api/token/`, `admin/`, `util/dao/`; stari flat paketi (`beans/`, `dao/`, `model/`, `service/`, `servlet/`) uklonjeni
- `BaseDao` u `util/dao/` — eliminisan boilerplate try-with-resources u svim DAO klasama (`queryOne`, `queryList`, `execute`, `queryCount`)
- API osnova: `BaseApiServlet` (`api/`), `ApiToken/Dao/Service` (`api/token/`), `ApiAuthFilter` (`web/`), `CorsFilter` (`web/`), tabela `api_token` (`007_create_api_token.sql`)
- REST JSON API (`/api/*`): 19 endpointa — auth, me, avatar, admin users, audit log
- OpenAPI 3.0.3 statički spec (`assets/openapi.yaml`) + Swagger UI CDN (`api-docs.jsp`); javno dostupno bez logina
- Refresh token mehanizam: access token TTL = 1h, refresh token TTL = 90 dana; `POST /api/auth/refresh` rotira access token bez re-logina
- `GET /api/avatar/{userId}` — javan API endpoint za sliku avatara
- Unified login flow: jedan `/login` za sve uloge; `data-role` atribut kontroliše CSS temu
- Mail infrastruktura: `EmailService` (fail-silent SMTP, HTML template loader); `AppConfig` proširen mail config
- Registracija: `RegisterServlet`, `register.jsp`, admin settings toggle (`SettingsBean`, `settings.xhtml`)
- Email verifikacija pri registraciji: token (UUID 32 hex, 24h), `VerifyServlet`, inline na `app_user`

### Sprint 9 — JSP refaktoring + Mobile API sync + Security + New API endpoints

- **JSP refaktoring:** scriptleti uklonjeni iz `home.jsp`, `profile.jsp`, `login.jsp`, `register.jsp`, `complete-profile.jsp`; logika prebačena u `HomeServlet` (novi), `LoginServlet.doGet()`, `UserProfileServlet.doGet()`, `CompleteProfileServlet.doGet()`; sve JSP stranice sada servisiraju servleti koji setuju request atribute pre forwarda
- **`UserService.getInitials()`:** statička metoda, deduplikovana u 3 admin JSF bina (`AdminDashboardBean`, `AdminProfileBean`, `EditUserBean`)
- **URL cleanup:** sve direktne `.jsp` i `.xhtml` URL reference u Java kodu, JSP linkovima i JSF navigaciji zamenjene servlet URL-ovima (`/login`, `/user/home`, `/user/profile`, `/complete-profile`)
- **Mobile API sync — 7 bugova (starter_core_mobile Flutter klijent):**
  - `DELETE /api/admin/users/{id}` — dodat `doDelete()` handler u `ApiAdminUsersServlet`
  - Paginacija: prebačena na 0-indexed (`page * size`), default `page=0` — za users i audit-log endpointe
  - Reset lozinke: polje `body.password` → `body.newPassword` u `ResetPasswordRequest`
  - Status filter: case-insensitive, `active`→`active=1 AND must_change_password=0`, `invited`→`must_change_password=1`, `suspended`→`active=0`
  - `hasAvatar` u admin user listi: batch `SELECT user_id FROM user_avatar WHERE user_id IN (...)` umesto konstantno `false`
  - Audit eventi: `USER_ACTIVATED`, `USER_DEACTIVATED`, `USER_DELETED`, `AVATAR_UPDATED` dodati u `AuditEvent` enum; `STATUS_CHANGED` zamenjen odgovarajućim u activate/deactivate flow-u
  - Avatar audit logging: `AVATAR_UPDATED` logovan u `ApiMeAvatarServlet` za upload i delete
- **Bugfixes i security (V012, V013, V014):**
  - V012: `UserDao` — escape `%`, `_`, `\` u search termu pre LIKE bindinga; `ESCAPE '\'` klauzula
  - V013: `UserProfileServlet` loguje `EMAIL_CHANGED`, `PASSWORD_CHANGED`, `NAME_CHANGED` u audit log; `AuditEvent` enum proširen sa `EMAIL_CHANGED`, `NAME_CHANGED`, `ACCOUNT_LOCKED`
  - V014: `EmailService.sendVerificationEmail()` — `escapeHtml()` primenjen i na `verifyUrl`
- **Audit log API filter:** `GET /api/admin/audit-log?eventType=LOGIN_SUCCESS` — `ApiAuditLogServlet` čita i validira `eventType` param prema `AuditEvent` enum-u; `AuditLogDao/Service` dobili overloade sa eventType filterom
- **Account lockout:** `failed_login_attempts` + `locked_until` na `app_user` (`011_alter_app_user_lockout.sql`); `AuthService.findByCredentials()` i `authenticate()` broje pokušaje, posle 5 lock 15 min; `AccountLockedException` (RuntimeException); `LoginServlet` prikazuje i18n poruku; `ApiLoginServlet` vraća HTTP 423; `POST /api/admin/users/{id}/unlock` — admin briše lockout; `UserResponse.locked` — API izlaže stanje zaključanosti mobilnom klijentu
- **`POST /api/auth/register`:** REST endpoint za self-registraciju; poštuje `registration.enabled` setting; poštuje `email.verification.enabled` setting (šalje mail ako konfigurisano); vraća `{requiresVerification: bool}`; javno dostupan (dodat u `ApiAuthFilter.PUBLIC_PATHS`)
- **`GET/PUT /api/admin/settings`:** REST endpoint za čitanje i izmenu app settings; partial update (samo ključevi prisutni u body-u se pišu); vraća trenutno stanje posle write-a
- **API token security (V015, V016, V017):**
  - V015: `ApiTokenDao.hashToken()` — SHA-256 heširanje svih tokena pre upisa i pre lookup-a; raw token nikad ne dospe u bazu; no-salt dovoljno jer su tokeni 256-bit random
  - V016: `web.xml` — `RateLimitFilter` dodat za `/api/auth/register`
  - V017: `ApiTokenService.refreshAccessToken()` — generiše i novi refresh token; `ApiTokenDao.updateTokens()` atomično piše oba; stari refresh token odmah postaje nevažeći

### Sprint 8 — Web security + tema

- **CORS fix (V008):** `CorsFilter` whitelist — `STARTER_CORS_ORIGIN` env var, dev fallback `localhost`
- **Secure cookies (V009):** `HttpOnly` u `web.xml`, `SameSite=Strict` programatski u `AuthFilter` (TomEE 10.1.4 ne podržava deklarativno)
- **CSRF zaštita (V003):** `CsrfFilter` — per-session 32-byte SecureRandom token; hidden `_csrf` field na svim JSP POST formama; filter preskače `/api/`, `.xhtml`, `/update-theme`; JSF zaštićen ViewState
- **Rate limit fix (V010/V011):** isključivo `request.getRemoteAddr()` (bez XFF trust); `/api/auth/login` pokrit; JSON 429 za API putanje
- **Light/dark tema:** `ThemeServlet` (`/update-theme`, POST, session auth required); `SessionKeys.THEME`; `LocaleFilter` injektuje `theme` request atribut (default `dark`); `AdminLoginBean.getCurrentTheme()` čita iz JSF session map; `data-theme` na `<html>` tagu server-side (eliminisan FOUC); `data-ctx` za context path u `theme.js`; `sun` i `moon` ikone u SVG sprite; `.theme-toggle` button u svim sidebar-ima
- `SessionKeys.CSRF_TOKEN` + `SessionKeys.THEME` konstante

---

## Backlog — Sprint 9 (završen)

Sve Sprint 9 stavke završene. Detalji u sekciji "Završeno" iznad.

## Backlog — Sprint 10 (u toku)

### Password reset flow (odloženo — čeka external SMTP)
- Korisnik unosi email na `/forgot-password.jsp`
- Generiše se reset token (UUID, 1h TTL), čuva inline na `app_user`
- `EmailService.sendPasswordResetEmail()` šalje link `/reset-password?token=xxx`
- `ResetPasswordServlet` validira token, prikazuje formu, upisuje hash, briše token
- REST: `POST /api/auth/forgot-password` + `POST /api/auth/reset-password`
- Audit event `PASSWORD_RESET_VIA_EMAIL`

---

### Sprint 10 — Završeno

- **Referrer-Policy header:** `Referrer-Policy: strict-origin-when-cross-origin` dodat u `AuthFilter`
- **Export korisnika u CSV:** `AdminExportServlet` (`GET /admin/export/users`) — primenjuje iste filtere kao lista, vraća `text/csv`; `created_at` dodat na `User`/`UserDao`; export link u dashboard
- **Scheduled jobs infrastruktura:** `app_job_log` tabela (`012_create_app_job_log.sql`); `AppJobLog`, `AppJobLogDao`, `CleanupJob`, `JobScheduler` (`@WebListener`, `ScheduledExecutorService`) u paketu `job/`; `CleanupJob` briše istekle email tokene i api tokene, loguje rezultat u `app_job_log`

---

---

## Pre finalizacije / template export

### Kolaps SQL fajlova
Kada razvoj starter-core-a bude završen i pre nego što se krene sa konkretnim projektom izvedenim iz ovog templatea:
- Sve `00x_create_*.sql` fajlove spojiti u jedan `schema.sql` (CREATE TABLE, isti redosled)
- Sve `10x_seed_*.sql` fajlove spojiti u jedan `seed.sql` (INSERT, isti redosled)
- Cilj: pokretanje jednog SQL fajla umesto 15 ručnih koraka pri postavljanju novog projekta
- Stare numerisane fajlove ostaviti u `db/mysql/` radi istorije — `schema.sql` i `seed.sql` su novi agregati

---

## Tehnicke napomene

- Svaka nova tabela = novi numerisani SQL fajl u `db/mysql/`
- Nema automatskih testova, nema Spring-a, nema ORM-a
- AJAX/parcijalni update podrazumevano za sve JSF interakcije
- REST API vraća konzistentnu JSON strukturu: `{"ok": true, "data": {...}}` / `{"ok": false, "error": "..."}`
- **Praksa:** README + DEVELOPMENT_PLAN + CLAUDE.md se ažuriraju u istom commitu u kome ide funkcionalna izmena
