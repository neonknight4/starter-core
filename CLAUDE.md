# starter-core — Claude Instructions

Maven `war` template za Java 17 + TomEE 10 + JSP + JSF + MySQL.
Služi kao baza za buduće aplikacije. Pravila čuvati jednostavnim i primenljivim.

## Build

```bash
mvn -DskipTests package        # generisani WAR: target/starter-core.war
mvn clean package -DskipTests  # čist build
```

## Struktura projekta

```
src/main/java/com/starter/
  admin/       — JSF beans i API servleti za admin panel (dashboard, users, profile, settings, audit);
                 ApiAdminSettingsServlet (GET/PUT /api/admin/settings)
  api/         — BaseApiServlet, token/ (ApiToken, ApiTokenDao, ApiTokenService)
  audit/       — AuditLog, AuditLogDao, AuditLogService, AuditEvent
  auth/        — LoginServlet, LogoutServlet, RegisterServlet, VerifyServlet, CompleteProfileServlet,
                 ApiLoginServlet, ApiLogoutServlet, ApiRefreshServlet, ApiRegisterServlet,
                 AuthService, AccountLockedException
  config/      — AppConfig (ServletContextListener, učitava DB konfiguraciju)
  health/      — HealthServlet (/health endpoint)
  job/         — AppJobLog, AppJobLogDao, CleanupJob, JobScheduler (@WebListener, ScheduledExecutorService)
  language/    — AppLanguage, AppLanguageDao, AppLanguageService, LanguageBean
  mail/        — EmailService (JavaMail, HTML template)
  setting/     — AppSetting, AppSettingDao, AppSettingService
  user/        — User, UserRole, UserDao, UserService, UserFilter, HomeServlet, UserProfileServlet, ThemeServlet
    avatar/    — UserAvatar, UserAvatarDao, UserAvatarService, AvatarServlet, AvatarUploadServlet
  util/        — DatabaseProvider, PasswordUtil, SessionKeys, ResourceBundleMap, LocaleUtil, BaseDao
  web/         — AuthFilter, ApiAuthFilter, CorsFilter, CsrfFilter, LocaleFilter, RateLimitFilter

src/main/webapp/
  assets/css/app.css         — CSS entrypoint koji učitava modularne stilove
  index.jsp                  — landing page
  login.jsp                  — user login (JSP, POST → /login)
  register.jsp               — registracija
  access-denied.jsp          — 403 stranica
  404.jsp / 500.jsp          — error stranice
  api-docs.jsp               — OpenAPI dokumentacija
  user/home.jsp              — home za REGULAR_USER (zaštićeno)
  user/profile.jsp           — korisnički profil
  user/complete-profile.jsp  — onboarding (nakon registracije)
  admin/login.xhtml          — admin login (JSF, AdminLoginBean)
  admin/dashboard.xhtml      — admin dashboard sa paginiranom listom korisnika
  admin/edit-user.xhtml      — edit korisnika
  admin/profile.xhtml        — admin profil
  admin/settings.xhtml       — app settings (email verifikacija, registracija toggle)
  admin/audit-log.xhtml      — audit log pregled
  WEB-INF/mail-templates/    — HTML mail template-i (verify.html, welcome.html)
  WEB-INF/web.xml
  META-INF/context.xml       — JNDI datasource primer (opciono)

db/mysql/                    — SQL skripte, izvršavati ručno redom
```

## Auth model

| Uloga | Login stranica | Nakon logina |
|-------|---------------|-------------|
| `SUPERADMIN`, `ADMIN` | `/admin/login.xhtml` (JSF, AdminLoginBean) | `/admin/dashboard.xhtml` |
| bilo koji aktivan korisnik | `GET /login` → `LoginServlet.doGet()` → `login.jsp` | `/user/home` |

`AuthFilter` štiti sve rute osim `/`, `/index.jsp`, `/login.jsp`, `/login`, `/logout`, `/access-denied.jsp`, `/admin/login.xhtml`, `/assets/*`, `/jakarta.faces.resource/*`.

Admin rute (`/admin/*`) zahtevaju `role.isAdminAreaRole() == true`.

Sesija: `SessionKeys.CURRENT_USER` → `User` objekat.

**URL model:** JSP fajlovi su interni — nikad se ne linkuju direktno. Ulazne tačke su servleti:
- `GET/POST /login` → `LoginServlet`
- `GET/POST /user/home` → `HomeServlet`
- `GET/POST /user/profile`, `POST /update-profile` → `UserProfileServlet`
- `GET/POST /complete-profile` → `CompleteProfileServlet`
- `GET/POST /register` → `RegisterServlet`

`/login` prihvata email adresu ili lokalni login identifikator, na primer `admin`.

## Baza podataka

**NIKAD ORM** — čist JDBC sa `PreparedStatement`. Nema Hibernate, nema JPA.

**Konfiguracija** (redosled učitavanja):
1. Environment varijable: `STARTER_DB_JNDI`, `STARTER_DB_URL`, `STARTER_DB_USERNAME`, `STARTER_DB_PASSWORD`
2. JVM system properties: `-Dstarter.db.url=...` itd.
3. `src/main/resources/local-db.properties` (gitignored, za lokalni dev)
4. `web.xml` context params (ostavljati prazne)

**Tabele:**
- `app_user` — korisnici (id, email, password_hash, full_name, role, active, local_login, email_verified, email_token, email_token_expires_at, failed_login_attempts, locked_until, created_at)
- `user_avatar` — binarni avatar podaci (user_id, content_type, data)
- `app_language` — dostupni jezici (code, name, active)
- `app_audit_log` — audit trail svih akcija (event, actor_id, target_id, ip, detail, created_at)
- `api_token` — access/refresh token parovi (user_id, token_hash, refresh_token_hash, expires_at)
- `app_setting` — key/value konfiguracija (key, value); trenutni ključevi: `email.verification.enabled`, `registration.enabled`
- `app_job_log` — log periodičnih jobova (job_name, started_at, finished_at, status ENUM, details)

**SQL fajlovi** — izvršavati ručno u numerisanom redu:
- `001_create_app_user.sql`
- `002_alter_app_user_onboarding.sql`
- `003_create_user_avatar.sql`
- `004_create_app_language.sql`
- `005_alter_app_user_password_hash.sql`
- `006_create_app_audit_log.sql`
- `007_create_api_token.sql`
- `008_alter_api_token_refresh.sql`
- `009_create_app_setting.sql`
- `010_alter_app_user_email_token.sql`
- `011_alter_app_user_lockout.sql`
- `012_create_app_job_log.sql`
- `101_seed_app_user.sql`
- `102_seed_admin_local_login.sql` ← samo za lokalni dev, sadrži PBKDF2 hash lozinke "admin"
- `103_seed_app_language.sql`
- `104_seed_app_setting.sql`
- `105_seed_app_setting_email_verification.sql`

SQL konvencija za nove tabele:
- `00x_create_<ime>.sql` — CREATE TABLE
- `10x_seed_<ime>.sql` — početni podaci
- nikad retroaktivno menjati fajlove koji su već primenjeni u bazi

## UI / CSS design sistem

Design sistem je prebačen sa Claude Design React templatea u čist CSS.

**Fajlovi:**
- `assets/css/app.css` — entrypoint koji učitava modularne CSS fajlove preko `@import`
- `assets/css/foundation/` — tokeni, reset i utility sloj
- `assets/css/components/` — deljeni UI moduli
- `assets/css/pages/` — page-level stilovi
- `assets/icons.svg` — SVG sprite sa `<symbol>` definicijama; sve ikone idu ovde
- Svi statički resursi (slike, fontovi, fajlovi) idu u `assets/` direktorijum

**SVG ikone:** nikad inline SVG u JSP/XHTML stranicama. Koristiti sprite:
- JSP (sa scriptletom): `<svg width="N" height="N"><use href="<%= ctx %>/assets/icons.svg#id"></use></svg>`
- JSP (bez scriptleta): `<svg width="N" height="N"><use href="${pageContext.request.contextPath}/assets/icons.svg#id"></use></svg>`
- XHTML: `<svg width="N" height="N"><use href="#{request.contextPath}/assets/icons.svg#id"/></svg>`
- Nova ikona = novi `<symbol>` u `icons.svg`

**CSS varijable:** sve boje su u `:root` (dark default) i overrides u `[data-theme="light"]`, `[data-role="user"]`, `[data-theme="light"][data-role="user"]`.
- Admin stranice: default tamna tema, indigo akcent; `data-role="admin"` ili `"superadmin"`
- User stranice: `data-role="user"` na `<html>` tagu (teal akcent, svetliji tamni tonovi)
- Tema (light/dark): `data-theme` atribut na `<html>` — setuje se server-side iz sesije (`LocaleFilter` za JSP, `AdminLoginBean.getCurrentTheme()` za XHTML)
- `ThemeServlet` (`POST /update-theme`, session-auth required) — menja `SessionKeys.THEME` u sesiji
- `theme.js` čita initial temu iz `data-theme` (ne iz localStorage), toggle šalje fetch POST na `/update-theme` koristeći `data-ctx` atribut `<html>` taga za context path

**Fontovi:** Inter + JetBrains Mono sa Google Fonts CDN. Fallback stack funkcioniše bez interneta.

**Ključne CSS klase:**
- `.login-page` / `.login-form-side` / `.login-side-panel` — dvo-koloni login layout
- `.app-shell` — grid sidebar (232px) + main
- `.sidebar`, `.nav-item`, `.nav-item--active` — sidebar navigacija
- `.panel`, `.panel-body`, `.panel-body-lg` — kartice
- `.stat-grid`, `.stat-card` — grid metrika
- `.data-table` — tabela korisnika
- `.badge-admin`, `.badge-user`, `.status-badge` — tagovi
- `.landing-page` — landing sa orb gradijentima
- `.error-page`, `.error-code` — 403/404 ekrani

**Pravilo:** novi UI ekrani koriste postojeće klase. Inline stilovi su zabranjeni. Ako treba nova klasa, dodaje se u odgovarajući modularni CSS fajl, dok `app.css` ostaje samo entrypoint.

**AJAX pravilo:** za interaktivne UI akcije koristiti AJAX/parcijalni update gde god je moguće i smisleno. Filteri, forme, tabele i akcioni dugmići ne treba da rade full-page refresh ako akcija može da se reši parcijalnim rerenderom. Full submit ostaviti za logine, eksplicitne redirect flow-ove i promene rute.

## Sigurnost

**Pre svakog deploymenata:**
1. `web.xml` — `jakarta.faces.PROJECT_STAGE` promeniti na `Production`
2. `web.xml` — `<cookie-config>` dodati `<secure>true</secure>` za HTTPS
3. `102_seed_admin_local_login.sql` NE ide u produkcijsku bazu

**Implementirano (Sprint 8):**
- `PasswordUtil` — `PBKDF2WithHmacSHA256`, random salt, 65536 iteracija
- `AuthFilter` — `X-Content-Type-Options`, `X-Frame-Options`, `Cache-Control: no-store`, `Content-Security-Policy`, `SameSite=Strict` (programatski rewriting Set-Cookie headera post-chain)
- `RateLimitFilter` — IP-based (samo `request.getRemoteAddr()`, bez XFF trust), pokriva `/login`, `/register`, `/api/auth/login`; JSON 429 za API putanje
- Account lockout — `AuthService` broji neuspele pokušaje po korisniku; posle 5 → `locked_until = NOW() + 15min`; `AccountLockedException` (RuntimeException); API vraća 423; admin unlock: `POST /api/admin/users/{id}/unlock`
- `CsrfFilter` — per-session 32-byte SecureRandom token; skip za `/api/`, `.xhtml`, `/assets/`, `/jakarta.faces.resource/`, `/update-theme`; 403 na mismatch
- `CorsFilter` — whitelist via `STARTER_CORS_ORIGIN` env var; dev fallback `localhost`; bez `*` wildcard-a
- `<cookie-config><http-only>true</http-only></cookie-config>` u `web.xml`

**Detaljan audit:** `SECURITY_AUDIT.md` — trenutna ocena 82/100, 0 critical, 0 high production ranjivosti.

## Pravila rada

1. Nikad ne menjati generisani kod u `target/` direktno.
2. **Pre svakog commita:** ažurirati `README.md`, `DEVELOPMENT_PLAN.md` i `CLAUDE.md` ako izmena menja strukturu, infrastukturu, pakete, sigurnost ili setup. `SPRINT.md` i `SECURITY_AUDIT.md` ažurirati na kraju sprinta ili kada se status ranjivosti menja. Sve .md izmene idu u isti commit sa funkcionalnom izmenom.
3. Nova tabela = novi numerisani SQL fajl u `db/mysql/`.
4. Tajne vrednosti ne idu na Git (lozinke, API ključevi, lokalni kredencijali).
5. `local-db.properties` je gitignored — ne pokušavati ga commitovati.
6. `context.xml` sadrži samo primer placeholdere, ne prave kredencijale.
7. Ne dodavati Spring, Hibernate, JPA ili druge frameworke — ovo je Jakarta EE projekat.
8. Ne dodavati automatske test infrastrukture — projekat nema testove.
9. Kod novih JSF interakcija podrazumevano koristiti `f:ajax` ili ekvivalentan parcijalni update, osim ako postoji jasan razlog za full-page submit.

## i18n — pristup porukama u JSP

JSP stranice pristupaju porukama isključivo kroz EL — bez scriptleta za i18n:

```jsp
${i18n['key']}          <%-- statička poruka --%>
${lang}                 <%-- kod aktivnog jezika: "sr" ili "en" --%>
```

`LocaleFilter` injektuje oba atributa pre svakog requesta:
- `"i18n"` → `ResourceBundleMap` (wraps `ResourceBundle`, implements `Map<String,String>`)
- `"lang"` → `String` kod aktivnog jezika

JSF stranice koriste `#{msg['key']}` (deklarisano u `faces-config.xml` kao `<var>msg</var>`).

Scriptlet ostaje samo za:
- Java logiku (switch/case za flash poruke, dinamički ključevi tipa `"role." + role.name()`)
- `LocaleUtil.format(request, "key", arg)` — MessageFormat sa runtime argumentima
- Kontrolne strukture (if/else za conditional rendering, language switcher petlja)

## Korisni grep paterni

```bash
rg "pattern" src/main/java src/main/webapp
rg "SessionKeys" src/main/java      # praćenje sesijskog stanja
rg "PreparedStatement" src/main/java  # sve SQL upite
```
