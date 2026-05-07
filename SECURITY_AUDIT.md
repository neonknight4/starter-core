# Security Audit Report

**Scope:** `src/main/java/com/starter/` + `src/main/webapp/`
**Auditor:** Claude (AI)
**Datum poslednjeg audita:** 2026-05-07
**Standard:** OWASP Top 10 (2021)

---

## Executive Summary

- **Risk Level:** LOW-MEDIUM
- **Ocena:** 82/100
- **Otvorene ranjivosti:** 6 (0 critical, 1 high/pre-prod, 2 medium, 3 low)

Sprint 8 zatvorio sve CRITICAL i HIGH production ranjivosti (V008, V009, V010, V011) i CSRF zaštitu na JSP formama (V003). Preostale ranjivosti su ili pre-prod konfiguracija (V002) ili low/medium backlog stavke bez kritičnog rizika.

---

## Vulnerability Matrix

| ID | Category | Severity | Location | Status |
|----|----------|----------|----------|--------|
| V001 | A07 — Session Fixation | HIGH | `LoginServlet.java`, `AdminLoginBean.java` | ✅ FIXED (Sprint 3) |
| V002 | A05 — JSF Development Stage | HIGH | `web.xml` | ⏳ Pre-prod only |
| V003 | A01 — CSRF na JSP formama | MEDIUM | `login.jsp`, `register.jsp`, `profile.jsp` | ✅ FIXED (Sprint 8) |
| V004 | A05 — Missing CSP header | MEDIUM | `AuthFilter.java` | ✅ FIXED (Sprint 7) |
| V005 | A07 — No brute-force protection | MEDIUM | `LoginServlet`, `AdminLoginBean` | ✅ FIXED (Sprint 3) |
| V006 | A01 — IDOR na avatarima | LOW | `AvatarServlet.java` | 🔵 Acceptable |
| V007 | A02 — MIME type bez magic bytes | LOW | `UserAvatarService.java` | 🔵 Acceptable |
| V008 | A05 — CORS wildcard `*` | CRITICAL | `CorsFilter.java` | ✅ FIXED (Sprint 8) |
| V009 | A05 — Missing HttpOnly/SameSite na session cookie | CRITICAL | `web.xml`, `AuthFilter.java` | ✅ FIXED (Sprint 8) |
| V010 | A07 — X-Forwarded-For spoofing u rate limiteru | HIGH | `RateLimitFilter.java` | ✅ FIXED (Sprint 8) |
| V011 | A07 — Rate limit ne pokriva `/api/auth/login` | HIGH | `ApiLoginServlet.java` | ✅ FIXED (Sprint 8) |
| V012 | A03 — LIKE wildcards nisu escaped u pretrazi | LOW | `UserDao.java` | 🟡 Sprint 9 |
| V013 | A09 — Profile izmene nisu u audit logu | MEDIUM | `UserProfileServlet.java` | 🟡 Sprint 9 |
| V014 | A03 — `verifyUrl` nije HTML-escaped u mail templateu | MEDIUM | `EmailService.java` | 🟡 Sprint 9 |

---

## Fiksevi iz Sprint 8

### V003 — CSRF na JSP formama ✅ FIXED

`CsrfFilter` generiše per-session 32-byte `SecureRandom` token pri svakom requestu (skip za `/assets/`, `/jakarta.faces.resource/`, `/api/`, `.xhtml`, `/update-theme`). Sva 4 JSP POST forma (login, register, complete-profile, user profile) imaju hidden field `_csrf`. JSF forme su zaštićene ViewState mehanizmom — filter ih preskače.

### V008 — CORS wildcard ✅ FIXED

`CorsFilter` koristi konfigurabilan whitelist:
- `STARTER_CORS_ORIGIN` env varijabla za produkciju
- Dev fallback: bilo koji `http(s)://localhost[:port]`
- Ako origin nije na listi: `Access-Control-Allow-Origin` se ne dodaje (request pada)

### V009 — Session cookie bez zaštite ✅ FIXED

- `HttpOnly=true` deklarativno u `web.xml` `<cookie-config>`
- `SameSite=Strict` programatski u `AuthFilter.addSameSite()` — repisuje `Set-Cookie` headere post-chain (TomEE 10.1.4 OpenEJB parser ne podržava deklarativni `<same-site>`)
- `Secure` ostaje `false` za dev; dodati `<secure>true</secure>` u `web.xml` pre HTTPS deploymenata

### V010 — XFF spoofing ✅ FIXED

`RateLimitFilter` sada koristi isključivo `request.getRemoteAddr()`. X-Forwarded-For header se ignoriše.

### V011 — Rate limit ne pokriva API login ✅ FIXED

`web.xml` — `RateLimitFilter` mapping dodat za `/api/auth/login`. API putanje vraćaju JSON 429 umesto redirect-a na `/login.jsp`.

---

## Otvorene ranjivosti

### V002 — JSF Development Stage ⏳ Pre-prod only

**Severity:** HIGH (CVSS 7.0)
**Location:** `web.xml`

`PROJECT_STAGE = Development` otkriva stack trace i interne JSF informacije u error odgovorima.

**Akcija:** Pre svakog deploymenata promeniti na `Production`. Nije prioritet za template/dev okruženje.

```xml
<param-value>Production</param-value>
```

---

### V006 — IDOR na avatarima 🔵 Acceptable

**Severity:** LOW (CVSS 3.1)
**Location:** `AvatarServlet.java`, `GET /api/avatar/{userId}`

`/avatar/{userId}` vraća avatar bilo kog korisnika. Prihvatljivo za template (avatari su niske osetljivosti, endpointi su read-only).

---

### V007 — MIME type bez magic bytes 🔵 Acceptable

**Severity:** LOW (CVSS 2.5)
**Location:** `UserAvatarService.java`

Avatar validacija proverava MIME tip po Content-Type headeru, ne po magic bytes u fajlu. Prihvatljiv rizik jer se fajlovi čuvaju van webroot-a i nikad ne izvršavaju server-side.

---

### V012 — LIKE wildcards u pretrazi 🟡 Sprint 9

**Severity:** LOW (CVSS 2.5)
**Location:** `UserDao.java`

`%` i `_` u search termu nisu escaped pre umetanja u `LIKE` klauzulu. Nema SQL injection rizika (PreparedStatement), ali pogrešni/neočekivani rezultati pretrage su mogući.

**Fix:** Escape `%` → `\%`, `_` → `\_` pre bindinga.

---

### V013 — Profile izmene nisu u audit logu 🟡 Sprint 9

**Severity:** MEDIUM (CVSS 4.3)
**Location:** `UserProfileServlet.java`

Promene emaila, lozinke i punog imena kroz `/user/profile.jsp` nisu logovane u `app_audit_log`. Admin izmene kroz `EditUserBean` jesu logovane.

**Fix:** `AuditLogService.log(EMAIL_CHANGED / PASSWORD_CHANGED / NAME_CHANGED)` u `UserProfileServlet`.

---

### V014 — verifyUrl nije HTML-escaped u mail templateu 🟡 Sprint 9

**Severity:** MEDIUM (CVSS 4.0)
**Location:** `EmailService.java`

`verifyUrl` se ubacuje direktno u HTML template bez `escapeHtml()`. Nizak rizik jer URL generiše server (nije user input), ali princip defense-in-depth nalaže escaping.

**Fix:** Primeniti `EmailService.escapeHtml()` na URL pre supstitucije.

---

## Security Headers Check

| Header | Status | Napomena |
|--------|--------|----------|
| X-Content-Type-Options | ✅ | `nosniff` |
| X-Frame-Options | ✅ | `DENY` |
| Cache-Control | ✅ | `no-store` |
| Content-Security-Policy | ✅ | Sprint 7, `unsafe-inline` ostaje |
| HttpOnly cookie | ✅ | Sprint 8 |
| SameSite=Strict cookie | ✅ | Sprint 8, programatski u AuthFilter |
| Secure cookie | ⏳ | Samo za HTTPS deployment |
| Strict-Transport-Security | ⏳ | Samo za HTTPS deployment |
| Referrer-Policy | ❌ | Backlog |

---

## Dependency Vulnerabilities

| Paket | Verzija | Status |
|-------|---------|--------|
| `mysql-connector-j` | 9.1.0 | ✅ Aktuelna |
| `jakarta.jakartaee-web-api` | 10.0.0 | ✅ provided/TomEE |
| `angus-mail` | 2.0.3 | ✅ Aktuelna |

---

## Remediation Priority

🟢 **Sve CRITICAL/HIGH production ranjivosti zatvorene (Sprint 8)**

🟠 **Pre produkcije:**
- V002 — `PROJECT_STAGE = Production`
- Cookie `Secure=true`

🟡 **Sprint 9:**
- V013 — Audit log za profile izmene
- V014 — verifyUrl escaping
- V012 — LIKE escaping

🔵 **Prihvatljivo:**
- V006 — IDOR avatari
- V007 — MIME magic bytes
