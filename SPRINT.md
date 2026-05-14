# Sprint 10 — Done

**Period:** 2026-05-14 — 2026-05-14
**Cilj:** Referrer-Policy, CSV export korisnika, scheduled jobs infrastruktura, mobile refresh token sync.

| # | Task | Veličina | Status |
|---|------|----------|--------|
| 1 | `Referrer-Policy: strict-origin-when-cross-origin` header u `AuthFilter` | XS | ✅ Done |
| 2 | Export korisnika u CSV — `AdminExportServlet` (`GET /admin/export/users`), primenjuje iste filtere kao lista; `created_at` dodat na `User` + `UserDao`; export link u dashboard | S | ✅ Done |
| 3 | Scheduled jobs infrastruktura — `app_job_log` tabela (`012_create_app_job_log.sql`), `AppJobLog/Dao`, `CleanupJob` (briše istekle email tokene + api tokene), `JobScheduler` (`@WebListener`, `ScheduledExecutorService`, svakih 60 min) | M | ✅ Done |
| 4 | Mobile: `ApiRefreshServlet` šalje novi `refreshToken` u response-u; `AuthService.updateTokenPair()` ažurira oba tokena; `_tryRefresh()` čuva i novi refresh token | S | ✅ Done |

**Odloženo indefinitely:** Password reset via email — čeka external SMTP konfiguraciju. Spec ostaje u DEVELOPMENT_PLAN.md.

---

# Sprint 9

**Period:** 2026-05-05 — 2026-05-14
**Cilj:** Backlog finalizacija pre v1.0 — audit log za korisničke akcije, LIKE escaping, account lockout, password reset.

---

## Done (Sprint 9)

| # | Task | Veličina | Status |
|---|------|----------|--------|
| 1 | JSP refaktoring — scriptleti uklonjeni iz `home.jsp`, `profile.jsp`, `login.jsp`, `register.jsp`, `complete-profile.jsp`; logika prebačena u `HomeServlet`, `LoginServlet.doGet()`, `UserProfileServlet.doGet()`, `CompleteProfileServlet.doGet()`; `UserService.getInitials()` deduplicirano | M | ✅ Done |
| 2 | URL cleanup — sve `.jsp` URL reference zamenjene servlet URL-ovima kroz projekat (redirect, link, navigation) | S | ✅ Done |
| 3 | Mobile API sync — 7 bugova usklađenih sa `starter_core_mobile` Flutter klijentom: DELETE user endpoint, 0-indexed paginacija, reset-password polje, status filter (case + `invited`/`suspended`/`active`), `hasAvatar` batch check u admin user listi, audit eventi (`USER_ACTIVATED`, `USER_DEACTIVATED`, `USER_DELETED`, `AVATAR_UPDATED`), avatar audit logging | M | ✅ Done |

| 4 | Audit log za profile izmene (V013) — `EMAIL_CHANGED`, `PASSWORD_CHANGED`, `NAME_CHANGED`; `AuditEvent` enum proširen | S | ✅ Done |
| 5 | LIKE wildcard escaping u pretrazi (V012) — escape `%`, `_`, `\` + `ESCAPE '\'` klauzula | XS | ✅ Done |
| 6 | `verifyUrl` HTML-escaped u mail templateu (V014) | XS | ✅ Done |
| 7 | Audit log API `eventType` filter — `ApiAuditLogServlet` čita param, `AuditLogDao/Service` overloadi | S | ✅ Done |
| 8 | Account lockout — `011_alter_app_user_lockout.sql`, `AccountLockedException`, HTTP 423, admin unlock endpoint; `UserResponse.locked` field za mobile klijent | M | ✅ Done |
| 9 | `POST /api/auth/register` — REST self-registracija, poštuje settings, `requiresVerification` response | S | ✅ Done |
| 10 | `GET/PUT /api/admin/settings` — REST settings API, partial update | S | ✅ Done |
| 11 | API token security — SHA-256 heširanje tokena u `ApiTokenDao` (V015); rate limit za `/api/auth/register` u `web.xml` (V016); refresh token rotacija u `ApiTokenService` (V017) | S | ✅ Done |

---

## Napomene

- Svaki završen task = commit pre prelaska na sledeći
- **Praksa od Sprint 9:** README + DEVELOPMENT_PLAN + CLAUDE.md se ažuriraju u istom commitu u kome ide funkcionalna izmena

---

# Sprint 8 — Done

**Period:** 2026-05-04 — 2026-05-05
**Cilj:** Web security hardening + light/dark theme switcher.

| # | Task | Veličina | Status |
|---|------|----------|--------|
| 1 | CORS: whitelist umesto `*` u `CorsFilter` — env `STARTER_CORS_ORIGIN`, dev fallback `localhost` | XS | ✅ Done |
| 2 | Secure cookies: `HttpOnly` u `web.xml`, `SameSite=Strict` programatski u `AuthFilter` | XS | ✅ Done |
| 3 | CSRF zaštita na JSP POST formama — `CsrfFilter`, hidden `_csrf` field, `/update-theme` excluded | M | ✅ Done |
| 4 | Rate limit fix — bez XFF spoofing-a, pokriven `/api/auth/login` + JSON 429 za API putanje | S | ✅ Done |
| 5 | Password reset flow | M | ⏳ Odloženo — čeka external SMTP setup |
| 6 | Light/dark theme switcher — `ThemeServlet`, `SessionKeys.THEME`, `AdminLoginBean.getCurrentTheme()`, session-based persistencija, `theme.js` AJAX POST, anti-FOUC uklonjen | M | ✅ Done |

---

# Sprint 7 — Done

**Period:** 2026-04-28 — 2026-05-04
**Cilj:** Email verifikacija + settings toggle.

| # | Task | Status |
|---|------|--------|
| 1 | Mail infrastruktura (`EmailService`, HTML template loader, `AppConfig` mail config) | ✅ Done |
| 2 | Ručna registracija: `RegisterServlet`, `register.jsp`, admin toggle | ✅ Done |
| 3 | Email verifikacija: token, `VerifyServlet`, `LoginServlet` razlikovanje | ✅ Done |
| 4 | Settings stranica: email verifikacija toggle | ✅ Done |
| 5 | 404/500 error stranice, `/health` endpoint, CSP header | ✅ Done |

---

# Sprint 6 — Done

**Period:** 2026-05-01 — 2026-04-28
**Cilj:** Unified login, role-based routing, vizuelno razlikovanje admin/superadmin.

| # | Task | Status |
|---|------|--------|
| 1 | Unified login flow — jedan `/login` za sve uloge | ✅ Done |
| 2 | Role-based redirect u `LoginServlet` | ✅ Done |
| 3 | `data-role` atribut + `[data-role="superadmin"]` CSS tema | ✅ Done |
| 4 | Sidebar prikazuje stvarnu rolu | ✅ Done |
