# Sprint 8

**Period:** 2026-05-04 — ongoing
**Cilj:** Web security hardening — CORS, CSRF, secure cookies, rate limit fix; password reset flow.

---

## In Progress / Todo

| # | Task | Veličina | Status |
|---|------|----------|--------|
| 1 | CORS: whitelist umesto `*` u `CorsFilter` | XS | ✅ Done |
| 2 | Secure cookies: `HttpOnly + SameSite=Strict` u `web.xml` | XS | ✅ Done |
| 3 | CSRF zaštita na JSP POST formama (`CsrfFilter` + hidden field) | M | ✅ Done |
| 4 | Rate limit fix: bez XFF spoofing-a + pokriven `/api/auth/login` | S | ✅ Done |
| 5 | Password reset flow (`/forgot-password`, `/reset-password`, `EmailService`) | M | ⏳ Odloženo — čeka external SMTP setup |

---

## Napomene

- Svaki završen task = commit pre prelaska na sledeći
- Ako se task tokom rada pokaže veći nego što je procenjeno, prijavi — prenosimo u sledeći sprint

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
