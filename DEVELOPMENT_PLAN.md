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
- Rate limiting: `RateLimitFilter` — in-memory, IP-based, 10 pokušaja / 15 min; pokriva `/login` i `/admin/login.xhtml`; novi jezici se dodaju u kod, ne kroz admin UI
- Refaktor na feature-based (vertical slice) pakete: `user/`, `user/avatar/`, `audit/`, `auth/`, `language/`, `api/`, `api/token/`, `admin/`, `util/dao/`; stari flat paketi (`beans/`, `dao/`, `model/`, `service/`, `servlet/`) uklonjeni
- `BaseDao` u `util/dao/` — eliminisan boilerplate try-with-resources u svim DAO klasama (`queryOne`, `queryList`, `execute`, `queryCount`)
- API osnova: `BaseApiServlet` (`api/`), `ApiToken/Dao/Service` (`api/token/`), `ApiAuthFilter` (`web/`), `CorsFilter` (`web/`), tabela `api_token` (`007_create_api_token.sql`)

---

### Sprint 4 — API sloj (most ka mobilnoj aplikaciji)

Arhitekturalni korak koji mora biti uradjen pre mobilnog razvoja.
Service sloj je vec odvojen od web sloja — REST endpointi koriste isti `UserService`,
`AuthService` itd. bez duplikacije logike.

#### 7. REST JSON API (`/api/*`)
- Servlet-based JSON endpointi (bez JAX-RS zavisnosti)
- Namespace: `/api/auth/*`, `/api/me`, `/api/admin/*`
- Pocetni endpointi:
  - `POST /api/auth/login` — vraca token
  - `DELETE /api/auth/logout` — invalidira token
  - `GET /api/me` — profil ulogovanog korisnika
  - `PUT /api/me/password`, `PUT /api/me/fullname`, `PUT /api/me/email`

---

### Sprint 5 — Mobilna integracija

Zavisi od izabranog stack-a (React Native / Flutter / nativni Android).

#### 10. Push notifikacije
- FCM integracija na backend strani (HTTP v1 API)
- Nova tabela `device_token`: user_id, fcm_token, platform, created_at
- `POST /api/me/device-token` — registracija uredjaja
- Servis za slanje notifikacija (koristi se iz audit/admin logike)

#### 11. File upload API
- `POST /api/me/avatar` — multipart upload za avatar iz mobilne aplikacije
- Isti `UserAvatarService` koji vec postoji

---

## Tehnicke napomene

- Svaka nova tabela = novi numerisani SQL fajl u `db/mysql/`
- Nema automatskih testova, nema Spring-a, nema ORM-a
- AJAX/parcijalni update podrazumevano za sve JSF interakcije
- REST API treba da vraca konzistentnu JSON strukturu: `{"ok": true, "data": {...}}` / `{"ok": false, "error": "..."}`
