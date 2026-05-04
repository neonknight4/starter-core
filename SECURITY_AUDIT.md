# Security Audit Report

**Scope:** `src/main/java/com/starter/` + `src/main/webapp/`
**Auditor:** Claude (AI)
**Datum poslednjeg audita:** 2026-05-04
**Standard:** OWASP Top 10 (2021)

---

## Executive Summary

- **Risk Level:** MEDIUM (posle primenjenih fixeva iz prethodnih sprinteva)
- **Ocena:** 68/100
- **Otvorene ranjivosti:** 8 (2 critical, 3 high, 3 medium)

---

## Vulnerability Matrix

| ID | Category | Severity | Location | Status |
|----|----------|----------|----------|--------|
| V001 | A07 — Session Fixation | HIGH | `LoginServlet.java`, `AdminLoginBean.java` | ✅ FIXED (Sprint 3) |
| V002 | A05 — JSF Development Stage | HIGH | `web.xml:8` | ⏳ Pre-prod |
| V003 | A01 — CSRF na JSP formama | MEDIUM | `login.jsp`, `register.jsp`, `profile.jsp` | 🔵 Sprint 8 |
| V004 | A05 — Missing CSP header | MEDIUM | `AuthFilter.java` | ✅ FIXED (Sprint 7) |
| V005 | A07 — No brute-force protection | MEDIUM | `LoginServlet`, `AdminLoginBean` | ✅ FIXED (Sprint 3) |
| V006 | A01 — IDOR na avatarima | LOW | `AvatarServlet.java:33` | 🔵 Acceptable |
| V007 | A02 — MIME type bez magic bytes | LOW | `UserAvatarService.java:44` | 🔵 Acceptable |
| V008 | A05 — CORS: `*` wildcard | CRITICAL | `CorsFilter.java:25` | 🔵 Sprint 8 |
| V009 | A05 — Missing HttpOnly/Secure/SameSite na session cookie | CRITICAL | `web.xml` (session-config) | 🔵 Sprint 8 |
| V010 | A07 — X-Forwarded-For spoofing u rate limiteru | HIGH | `RateLimitFilter.java` | 🔵 Sprint 8 |
| V011 | A07 — Rate limit ne pokriva `/api/auth/login` | HIGH | `ApiLoginServlet.java` | 🔵 Sprint 8 |
| V012 | A03 — LIKE wildcards nisu escaped u pretrazi | LOW | `UserDao.java:138` | 🔵 Backlog |
| V013 | A09 — Profile izmene nisu u audit logu | MEDIUM | `UserProfileServlet.java` | 🔵 Backlog |
| V014 | A03 — `verifyUrl` nije HTML-escaped u mail templateu | MEDIUM | `EmailService.java:34` | 🔵 Backlog |

---

## V001 — Session Fixation ✅ FIXED (Sprint 3)

**Severity:** HIGH (CVSS 7.5)

`getSession(true)` vraćao postojeću sesiju bez invalidacije. Fiksirano invalidacijom stare sesije pre kreiranja nove pri svakom uspešnom loginu.

---

## V002 — JSF Development Stage ⏳ Pre-prod

**Severity:** HIGH (CVSS 7.0)
**Location:** `web.xml:8`

`PROJECT_STAGE = Development` otkriva stack trace i interne JSF informacije. Ostaviti na Development za lokalni dev, promeniti na `Production` pre deploymenata.

```xml
<!-- Pre deploymenata: -->
<param-value>Production</param-value>
```

---

## V003 — CSRF na JSP formama 🔵 Sprint 8

**Severity:** MEDIUM (CVSS 5.4)
**Location:** `login.jsp`, `register.jsp`, `user/profile.jsp`, `user/complete-profile.jsp`

JSF forme imaju `ViewState` CSRF zaštitu. JSP forme nemaju token.

**Remediation:** `CsrfFilter` — per-session token, hidden field `_csrf`, validacija na svakom POST.

---

## V004 — Missing Content-Security-Policy ✅ FIXED (Sprint 7)

**Severity:** MEDIUM (CVSS 5.0)

CSP header dodat u `AuthFilter.java`. Implementiran sa `unsafe-inline` zbog inline stilova — V004b u backlogu.

---

## V005 — No Brute-Force Protection ✅ FIXED (Sprint 3)

`RateLimitFilter` — in-memory, IP-based, 10 pokušaja / 15 min na `/login` i `/register`.

---

## V006 — IDOR na avatarima 🔵 Acceptable

**Severity:** LOW (CVSS 3.1)

`/avatar/{userId}` vraća avatar bilo kog korisnika. Prihvatljivo za template (avatari su niske osetljivosti).

---

## V007 — MIME type bez magic bytes 🔵 Acceptable

**Severity:** LOW (CVSS 2.5)

Fajlovi se čuvaju van webroot-a, nema server-side izvršavanja. Prihvatljiv rizik.

---

## V008 — CORS wildcard `*` 🔵 Sprint 8

**Severity:** CRITICAL (CVSS 8.1)
**Location:** `CorsFilter.java:25`

`Access-Control-Allow-Origin: *` dozvoljava svim domenima cross-origin requeste na API endpointe. Omogućuje CSRF i data exfiltration iz browsera.

**Remediation:** Konfigurabilan whitelist domena, default `localhost` za dev.

---

## V009 — Session cookie bez HttpOnly/Secure/SameSite 🔵 Sprint 8

**Severity:** CRITICAL (CVSS 8.0)
**Location:** `web.xml` (session-config odeljak)

Cookie nema zaštitne atribute:
- `HttpOnly` — cookie čitljiv iz JS (XSS vektor)
- `Secure` — cookie se šalje i preko HTTP
- `SameSite=Strict` — CSRF vektor

**Remediation:**
```xml
<session-config>
  <cookie-config>
    <http-only>true</http-only>
    <secure>false</secure><!-- true u produkciji -->
  </cookie-config>
</session-config>
```
`SameSite` se dodaje programatski u `AuthFilter` (Servlet spec ne podržava deklarativno).

---

## V010 — X-Forwarded-For spoofing 🔵 Sprint 8

**Severity:** HIGH (CVSS 7.3)
**Location:** `RateLimitFilter.java`

Rate limiter bezuslovno veruje `X-Forwarded-For` headeru. Napadač može rotirati IP adrese i zaobići rate limit.

**Remediation:** Koristiti samo real remote addr; `X-Forwarded-For` samo ako je proxy na whitelisti.

---

## V011 — Bez rate limitinga na `/api/auth/login` 🔵 Sprint 8

**Severity:** HIGH (CVSS 7.3)
**Location:** `ApiLoginServlet.java`

`RateLimitFilter` pokriva samo `/login` i `/register`. API login endpoint je potpuno nezaštićen od brute-force.

**Remediation:** Proširiti `RateLimitFilter` da pokriva i `/api/auth/login`.

---

## V012 — LIKE wildcards u pretrazi 🔵 Backlog

**Severity:** LOW (CVSS 2.5)
**Location:** `UserDao.java:138`

`%` i `_` u search termu nisu escaped. Nema SQL injection rizika (PreparedStatement), ali pogrešni rezultati.

---

## V013 — Profile izmene nisu u audit logu 🔵 Backlog

**Severity:** MEDIUM (CVSS 4.3)
**Location:** `UserProfileServlet.java`

Promene lozinke, emaila i punog imena nisu logovane u `app_audit_log`.

---

## V014 — verifyUrl nije HTML-escaped u mailu 🔵 Backlog

**Severity:** MEDIUM (CVSS 4.0)
**Location:** `EmailService.java:34`

`verifyUrl` se ubacuje u HTML template bez escaping-a. Nizak rizik jer URL generiše server.

---

## Security Headers Check

| Header | Status | Napomena |
|--------|--------|----------|
| X-Content-Type-Options | ✅ | `nosniff` |
| X-Frame-Options | ✅ | `DENY` |
| Cache-Control | ✅ | `no-store` |
| Content-Security-Policy | ✅ | Dodat Sprint 7, `unsafe-inline` ostaje |
| Strict-Transport-Security | ❌ | Samo za HTTPS deployment |
| Referrer-Policy | ❌ | Backlog |
| HttpOnly cookie | ❌ | Sprint 8 (V009) |
| SameSite=Strict cookie | ❌ | Sprint 8 (V009) |

---

## Dependency Vulnerabilities

| Paket | Verzija | Status |
|-------|---------|--------|
| `mysql-connector-j` | 9.1.0 | ✅ Aktuelna |
| `jakarta.jakartaee-web-api` | 10.0.0 | ✅ provided/TomEE |
| `angus-mail` | 2.0.3 | ✅ Aktuelna |

---

## Remediation Priority

🔴 **Sprint 8 (CRITICAL/HIGH):**
1. V008 — CORS wildelist
2. V009 — Secure cookie atributi
3. V003 — CSRF tokeni
4. V010 / V011 — Rate limit fix

🟠 **Pre produkcije:**
5. V002 — `PROJECT_STAGE = Production`

🟡 **Backlog:**
6. V012 — LIKE escaping
7. V013 — Audit log za profile izmene
8. V014 — verifyUrl escaping
