# starter-core

Starter Maven `war` projekat za Java 17, JSP, JSF i MySQL na TomEE 10.

Zamišljen kao GitHub template za buduće web aplikacije — kada počneš novi projekat, koristiš **Use this template** na GitHubu i dobijaš čist repo sa svim auth, profil i admin infrastrukturom gotovom.

Pravila razvoja i održavanja su definisana u [`AGENTS.md`](AGENTS.md). Instrukcije za Claude Code su u [`CLAUDE.md`](CLAUDE.md). Plan narednih iteracija i dogovoreni backlog čuvaju se u [`DEVELOPMENT_PLAN.md`](DEVELOPMENT_PLAN.md).

## Tehnologije

- Java 17
- Maven
- TomEE 10
- JSP
- JSF
- MySQL

## Ugrađeno

**Auth & infrastruktura**
- jedan login endpoint (`/login.jsp`) za sve uloge — posle auth, `SUPERADMIN`/`ADMIN` → `/admin/dashboard.xhtml`, `REGULAR_USER` → `/user/home.jsp`
- `AuthFilter` sa HTTP security headerima (X-Content-Type-Options, X-Frame-Options, Cache-Control)
- obavezna promena lozinke pri prvom logovanju (onboarding flow, `must_change_password`)
- dvojezični ekranovi (`sr` i `en`) — `LocaleFilter` injektuje `${i18n['key']}` i `${lang}` u svaki request
- language switcher koji čita aktivne jezike iz baze (`app_language`)
- favicon (SVG, logo motiv)

**Admin zona**
- dashboard sa pregledom metrika (ukupno, aktivni, admini, onboarding)
- lista korisnika sa paginacijom (DB-level, `UserFilter`, 10/strana, numerisana navigacija)
- pretraga i filteri po imenu/emailu, roli i statusu
- role-aware kreiranje naloga (admin ne može kreirati superadmin)
- aktivacija/deaktivacija korisnika
- admin reset lozinke (postavlja privremenu, vraća `must_change_password = 1`)
- audit log: trag svih admin i auth akcija (login, logout, kreiranje/izmena/deaktivacija korisnika, reset lozinke, email verifikacija) u tabeli `app_audit_log`; paginisani prikaz na `/admin/audit-log.xhtml`
- settings stranica: dva nezavisna togglea — rucna registracija i email verifikacija (`AppSettingService`, cache 60s po settingu)
- onboarding status u listi: `Ceka` (must_change_password), `Email na čekanju` (nije verifikovao email), `Završeno`

**Registracija i email verifikacija**
- self-registration flow: `/register.jsp` — dostupno kada admin uključi registraciju
- email verifikacija se šalje samo kada su oba uslova ispunjena: SMTP konfigurisan + admin uključio "Email verifikacija" u settingsima
- ako verifikacija nije aktivna: korisnik se odmah kreira kao aktivan
- ako verifikacija aktivna: nalog neaktivan do klika na `/verify?token=xxx`; loguje `EMAIL_VERIFIED`
- base URL za email linkove se gradi iz request konteksta — radi bez izmena u produkciji
- `LoginServlet` razlikuje "email nije potvrđen" od "pogrešnih kredencijala"

| Registracija | Email verifikacija | SMTP | Rezultat |
|---|---|---|---|
| OFF | bilo šta | bilo šta | `/register` nije dostupan |
| ON | OFF | bilo šta | nalog aktivan odmah |
| ON | ON | nije konfigurisan | nalog aktivan odmah (fallback) |
| ON | ON | konfigurisan | nalog neaktivan, šalje se verifikacioni link |

**User zona**
- home stranica
- profil: promena emaila, lozinke, punog imena, upload profilne slike (avatar)

**REST API**
- 19 JSON endpointa, namespace `/api/*`, Bearer token autentifikacija
- `POST /api/auth/login` — vraća access token (1h) + refresh token (90 dana); `DELETE /api/auth/logout` — invalidira token
- `POST /api/auth/refresh` — rotira access token koristeći refresh token (bez re-logina)
- `GET /api/me`, `PUT /api/me/fullname|email|password`, `POST|DELETE /api/me/avatar`
- `GET /api/avatar/{userId}` — javan endpoint za sliku avatara (bez autentifikacije)
- `GET /api/admin/dashboard`, `GET|POST /api/admin/users`, `GET|PUT|DELETE /api/admin/users/{id}`
- `POST /api/admin/users/{id}/activate|deactivate|reset-password`
- `GET /api/admin/audit-log` — paginisani log (query param `page`, `size`)
- `BaseApiServlet` — apstraktna baza (`ok()`, `error()`, `parseBody()`, `getAuthUser()`, `requireAdmin()`, `clientIp()`)
- `ApiAuthFilter` + `ApiTokenService` + tabela `api_token`; `CorsFilter` za preflight
- `RateLimitFilter` — IP-based, 10 pokušaja / 15 min na `/login`, `/register`, `/api/auth/login`
- `CsrfFilter` — per-session CSRF token na svim JSP POST formama (JSF zaštićen ViewState)
- OpenAPI 3.0.3 spec: `assets/openapi.yaml`; Swagger UI: `/api-docs.jsp` (javno, bez logina)

**UI**
- modularni dark/light design sistem u `src/main/webapp/assets/css/`
- app shell sa sidebar navigacijom, odvojena admin i user tema
- light/dark theme switcher: taster u sidebar footer-u, tема se čuva u HTTP sesiji (default: dark), `ThemeServlet` + `SessionKeys.THEME`
- Inter + JetBrains Mono fontovi (Google Fonts CDN, fallback na sistemske fontove)
- SVG sprite u `assets/icons.svg`

## Struktura projekta

Java kod koristi feature-based (vertical slice) organizaciju paketa:

```
src/main/java/com/starter/
  admin/          AdminLoginBean (session data + dataRole helper), AdminDashboardBean, AdminProfileBean, EditUserBean
                  ApiAdminDashboardServlet, ApiAdminUsersServlet
  api/            BaseApiServlet
  api/token/      ApiToken, ApiTokenDao, ApiTokenService
  audit/          AuditLog, AuditEvent, AuditLogDao, AuditLogService, AuditLogBean
                  ApiAuditLogServlet
  auth/           AuthService, LoginServlet, LogoutServlet, CompleteProfileServlet, RegisterServlet, VerifyServlet
                  ApiLoginServlet, ApiLogoutServlet, ApiRefreshServlet
  config/         AppConfig
  language/       AppLanguage, AppLanguageDao, AppLanguageService, LanguageBean
  user/           User, UserRole, UserFilter, UserDao, UserService, UserProfileServlet, ThemeServlet
                  UserResponse, ApiMeServlet
  user/avatar/    UserAvatar, UserAvatarDao, UserAvatarService, AvatarServlet, AvatarUploadServlet
                  ApiMeAvatarServlet, ApiAvatarServlet
  util/           DatabaseProvider, PasswordUtil, SessionKeys, LocaleUtil, ResourceBundleMap, UploadConfig
  util/dao/       BaseDao
  web/            AuthFilter, LocaleFilter, RateLimitFilter, ApiAuthFilter, CorsFilter, CsrfFilter
```

Ostale lokacije:

- JSP i JSF stranice: [`src/main/webapp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp)
- CSS: [`src/main/webapp/assets/css`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/assets/css)
- Web konfiguracija: [`src/main/webapp/WEB-INF/web.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/WEB-INF/web.xml)
- SQL skripte za ručno izvršavanje: [`db/mysql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql)
- flag asseti za language switcher: [`src/main/webapp/assets/flags`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/assets/flags)

## Login flow

- javni landing, login, onboarding, admin dashboard i user stranice čuvaju tekstove u `src/main/resources/i18n/messages_sr.properties` i `messages_en.properties`
- `LocaleFilter` injektuje `${i18n}` (`ResourceBundleMap`) i `${lang}` kao request atribute pre svakog requesta
- JSP stranice čitaju poruke kroz EL: `${i18n['key']}` i `${lang}` — bez scriptlet i18n poziva
- JSF stranice koriste `#{msg['key']}` (bundle deklarisan u `faces-config.xml`)
- aktivni jezici za switcher dolaze iz tabele `app_language`
- aktivni jezik se bira preko `?lang=<code>` i čuva u session-u za naredne requestove
- svi korisnici koriste jedan login: [`login.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/login.jsp) → POST `/login`
- login prihvata email adresu ili lokalni login identifikator (npr. `admin`)
- `LoginServlet` posle uspešne autentifikacije preusmerava zavisno od role:
  - `SUPERADMIN` / `ADMIN` → [`admin/dashboard.xhtml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/admin/dashboard.xhtml)
  - `REGULAR_USER` → [`user/home.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/user/home.jsp)
  - bilo koja rola sa `must_change_password = 1` → [`user/complete-profile.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/user/complete-profile.jsp)
- `SUPERADMIN` sa dashboarda može da kreira `SUPERADMIN`, `ADMIN` i `REGULAR_USER` naloge
- `ADMIN` sa dashboarda može da kreira `ADMIN` i `REGULAR_USER` naloge

### Onboarding flow (first login)

Svi novi korisnici kreirani iz admin dashboarda dobijaju `must_change_password = 1`.

1. Admin kreira korisnika sa privremenom lozinkom
2. Korisnik se loguje privremenom lozinkom
3. Sistem preusmerava na [`user/complete-profile.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/user/complete-profile.jsp)
4. Korisnik postavlja novu lozinku (min. 8 karaktera)
5. Nakon uspešne promene: `must_change_password = 0`, `activated_at` i `password_changed_at` se postavljaju na `CURRENT_TIMESTAMP`
6. Korisnik ulazi u normalan flow (admin → dashboard, regular user → home)

`AuthFilter` blokira pristup svim rutama osim `/user/complete-profile.jsp` i `/complete-profile` dok `must_change_password = 1`.

## REST API

Svi endpointi vraćaju JSON. Uspešan odgovor: `{"ok": true, "data": {...}}`. Greška: `{"ok": false, "error": "..."}`.

### Autentifikacija

Bearer token u headeru: `Authorization: Bearer <token>`

Token se dobija putem `POST /api/auth/login`. Access token važi **1 sat**. Kad istekne, koristi `POST /api/auth/refresh` sa refresh tokenom (važi 90 dana) da dobiješ novi access token bez ponovnog logina.

### Endpointi

| Metod | Putanja | Auth | Opis |
|-------|---------|------|------|
| `POST` | `/api/auth/login` | ne | Login, vraća access token (1h) + refresh token (90 dana) |
| `POST` | `/api/auth/refresh` | ne | Rotira access token koristeći refresh token |
| `DELETE` | `/api/auth/logout` | da | Invalidira access token |
| `GET` | `/api/avatar/{id}` | ne | Slika avatara korisnika (javan endpoint) |
| `GET` | `/api/me` | da | Profil ulogovanog korisnika |
| `PUT` | `/api/me/fullname` | da | Promena punog imena |
| `PUT` | `/api/me/email` | da | Promena emaila |
| `PUT` | `/api/me/password` | da | Promena lozinke (`currentPassword`, `newPassword`) |
| `POST` | `/api/me/avatar` | da | Upload avatara (multipart, field `avatar`, max 2 MB) |
| `DELETE` | `/api/me/avatar` | da | Brisanje avatara |
| `GET` | `/api/admin/dashboard` | admin | Metrike (ukupno, aktivni, admini, onboarding) |
| `GET` | `/api/admin/users` | admin | Lista korisnika (paginacija: `page`, `size`) |
| `POST` | `/api/admin/users` | admin | Kreiranje korisnika |
| `GET` | `/api/admin/users/{id}` | admin | Jedan korisnik |
| `PUT` | `/api/admin/users/{id}` | admin | Izmena korisnika |
| `DELETE` | `/api/admin/users/{id}` | admin | Brisanje korisnika |
| `POST` | `/api/admin/users/{id}/activate` | admin | Aktivacija |
| `POST` | `/api/admin/users/{id}/deactivate` | admin | Deaktivacija |
| `POST` | `/api/admin/users/{id}/reset-password` | admin | Reset lozinke |
| `GET` | `/api/admin/audit-log` | admin | Audit log (paginacija: `page`, `size`) |

### OpenAPI / Swagger UI

- Spec: `GET /assets/openapi.yaml` — OpenAPI 3.0.3, javno bez logina
- Swagger UI: `/api-docs.jsp` — interaktivna dokumentacija, javno bez logina

## Build

Build komanda:

```bash
mvn -DskipTests package
```

Generisani `war` je:

- `target/starter-core.war`

## Podešavanje baze

Bezbedno pravilo za Git:

- lokalni DB kredencijali ne treba da budu u fajlovima koji se commituju
- koristi environment varijable ili JVM system properties

Podržane environment varijable:

- `STARTER_DB_JNDI`
- `STARTER_DB_URL`
- `STARTER_DB_USERNAME`
- `STARTER_DB_PASSWORD`

Podržane JVM system properties:

- `-Dstarter.db.jndi=...`
- `-Dstarter.db.url=...`
- `-Dstarter.db.username=...`
- `-Dstarter.db.password=...`

Podržan je i lokalni fajl za development:

- [`src/main/resources/local-db.properties.example`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/resources/local-db.properties.example)
- stvarni lokalni fajl je `src/main/resources/local-db.properties`
- `local-db.properties` je ignorisan kroz Git i ne ide na remote

Za tvoj lokalni setup koristi ove vrednosti:

```bash
STARTER_DB_URL='jdbc:mysql://localhost:3306/db_init?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Belgrade'
STARTER_DB_USERNAME='mihailo'
STARTER_DB_PASSWORD='<db_password>'
```

Ako ove vrednosti nisu postavljene, aplikacija pada nazad na vrednosti iz [`web.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/WEB-INF/web.xml), ali taj fajl sada ostaje bez tajni da bi bezbedno išao na Git.

Redosled učitavanja konfiguracije je:

1. environment varijable
2. JVM system properties
3. `local-db.properties`
4. `web.xml`

SQL fajlove izvršavaš ručno redom iz foldera [`db/mysql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql).

### Opcioni JNDI datasource

Ako kasnije odlučiš da prebaciš konekciju na TomEE datasource, spreman je primer u [`context.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/META-INF/context.xml).

Da pređeš na datasource režim:

1. ostavi ili prilagodi resource u [`context.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/META-INF/context.xml)
2. u [`web.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/WEB-INF/web.xml) postavi `app.db.jndi` na `java:comp/env/jdbc/starterDb`
3. isprazni `app.db.url`, `app.db.username` i `app.db.password`

Preporuka:

- za lokalni development koristi direktan JDBC preko environment varijabli
- za kasniji ozbiljniji deployment koristi JNDI datasource

Redosled za trenutno stanje:

1. [`001_create_app_user.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/001_create_app_user.sql)
2. [`002_alter_app_user_onboarding.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/002_alter_app_user_onboarding.sql)
3. [`003_create_user_avatar.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/003_create_user_avatar.sql)
4. [`004_create_app_language.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/004_create_app_language.sql)
5. [`005_alter_app_user_password_hash.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/005_alter_app_user_password_hash.sql)
6. [`006_create_app_audit_log.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/006_create_app_audit_log.sql)
7. [`007_create_api_token.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/007_create_api_token.sql)
8. [`008_alter_api_token_refresh.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/008_alter_api_token_refresh.sql)
9. [`009_create_app_setting.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/009_create_app_setting.sql)
10. [`010_alter_app_user_email_token.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/010_alter_app_user_email_token.sql)
11. [`101_seed_app_user.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/101_seed_app_user.sql)
11. [`102_seed_admin_local_login.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/102_seed_admin_local_login.sql) ← samo lokalni dev
12. [`103_seed_app_language.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/103_seed_app_language.sql)
13. [`104_seed_app_setting.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/104_seed_app_setting.sql)
14. [`105_seed_app_setting_email_verification.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/105_seed_app_setting_email_verification.sql)

### Multilanguage setup

- podržani jezici se čuvaju u tabeli `app_language`
- `active = 1` znači da se jezik prikazuje u header switcheru
- trenutno seed dodaje `sr` i `en`
- language switcher koristi zasebne flag fajlove `assets/flags/sr.svg` i `assets/flags/gb.svg`
- naziv flag fajla treba da prati kod jezika koji se koristi u UI-u (`sr`, `en`, itd.)
- za dodavanje novog jezika:
  1. dodaj novi `create/seed` SQL po pravilima ako menjaš šemu ili početne podatke
  2. dopuni `src/main/resources/i18n/messages_<code>.properties`
  3. obezbedi da `code` iz baze odgovara nazivu bundle fajla
  4. dodaj odgovarajući flag fajl u `src/main/webapp/assets/flags/` ako jezik treba da bude prikazan u switcheru

### Upload direktorijum

Profilne slike se čuvaju na fajlsistemu servera. Podrazumevano: `~/starter-core-uploads/avatars/`.

Konfiguriše se putem:
- env varijabla `STARTER_UPLOAD_DIR`
- JVM system property `-Dstarter.upload.dir=...`

Pravilo za dalje:

- svaka nova tabela dobija svoj poseban `create` SQL fajl
- seed ide u poseban SQL fajl
- SQL se čuva za ručno okidanje u bazi

## Test nalozi

- `superadmin@example.com` / `superadmin123`
- `admin@example.com` / `admin123`
- `admin` / `admin`
- `user@example.com` / `user123`

## UI design sistem

CSS je sada podeljen u više fajlova pod `src/main/webapp/assets/css/`.
`app.css` služi samo kao ulazna tačka koja učitava module preko `@import`.

Interaktivne akcije na JSF/JSP ekranima treba po default-u da koriste AJAX/parcijalni update gde god je to praktično, kako UI ne bi radio full-page refresh za filtere, forme i akcione dugmiće. Klasičan full submit koristi se samo kada je stvarno potreban redirect, promena cele rute ili pun reload stranice.

Struktura:
- `foundation/` — tokeni, base reset i utiliti klase
- `components/` — forme, language switcher, login layout, app shell, paneli, tabele i badge elementi
- `pages/` — landing, error i onboarding stranice

Teme (kontrolišu se atributom `data-role` na `<html>` tagu):
- **Admin** — default tamna tema, indigo akcent (`data-role="admin"` ili bez atributa)
- **Superadmin** — ista tamna osnova, purple/violet akcent (`data-role="superadmin"`)
- **User** — svetliji tamni tonovi, teal akcent (`data-role="user"`)

Layout klase:
- `.login-page` — dvo-koloni login (forma + dekorativni panel)
- `.app-shell` — sidebar (232px) + main area
- `.panel`, `.stat-grid`, `.data-table` — kartice, metrike, tabele
- `.profile-layout` — dvo-koloni profil (avatar kolona + forme kolona)
- `.onboarding-page` / `.onboarding-card` — centered onboarding ekran sa strength meterom
- `.error-page` / `.error-bg-num` — error ekran sa faint giant kodom u pozadini
- `.page-breadcrumb` / `.page-id-badge` — breadcrumb navigacija i ID badge u page headeru
- `.form-section`, `.form-divider`, `.form-section-actions` — strukturisane forme unutar panela
- `.field-grid-2` — dvo-koloni field grid za paired inpute (nova/potvrdi lozinku)

Ikone:
- sve ikone su u SVG spritu `assets/icons.svg` kao `<symbol>` elementi
- koristiti `<svg width="N" height="N"><use href=".../assets/icons.svg#id"></use></svg>`
- nikad inline SVG u JSP/XHTML stranicama
- dostupne ikone: `logo`, `arrow-right`, `arrow-left`, `home`, `user`, `users`, `settings`, `logout`, `check`, `grid`, `table`, `shield`, `lock`, `chevron-right`, `upload`, `sun`, `moon`

Ne dodavati inline stilove. Svaka nova stranica koristi postojeće module ili proširuje odgovarajući CSS fajl.

## Git bezbednost

Na Git smeju da idu:

- Java kod
- JSP i JSF fajlovi
- CSS i statički resursi
- `pom.xml`
- SQL skripte bez privatnih podataka
- dokumentacija

Na Git ne smeju da idu:

- lozinke
- API ključevi
- privatni tokeni
- lokalni datasource kredencijali
- IDE private fajlovi
- build izlaz
