# Security Audit Report

**Scope:** `src/main/java/com/starter/` + `src/main/webapp/`
**Auditor:** Claude (AI)
**Datum poslednjeg audita:** 2026-05-07
**Standard:** OWASP Top 10 (2021)

---

## Executive Summary

- **Risk Level:** LOW
- **Ocena:** 88/100
- **Otvorene ranjivosti:** 4 (0 critical, 0 high production, 1 high pre-prod only, 2 low acceptable, 1 low backlog)

Sprint 9 zatvorio sve preostale CRITICAL i HIGH ranjivosti: plaintext API tokeni (V015), nedostajući rate limit na registraciji (V016), i nerotiranje refresh tokena (V017). Sve medium ranjivosti su zatvorene. Preostaju samo pre-prod konfiguracija (V002) i prihvatljivi low rizici.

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
| V012 | A03 — LIKE wildcards nisu escaped u pretrazi | LOW | `UserDao.java` | ✅ FIXED (Sprint 9) |
| V013 | A09 — Profile izmene nisu u audit logu | MEDIUM | `UserProfileServlet.java` | ✅ FIXED (Sprint 9) |
| V014 | A03 — `verifyUrl` nije HTML-escaped u mail templateu | MEDIUM | `EmailService.java` | ✅ FIXED (Sprint 9) |
| V015 | A02 — API tokeni čuvani kao plaintext u bazi | CRITICAL | `ApiTokenDao.java` | ✅ FIXED (Sprint 9) |
| V016 | A07 — Rate limit ne pokriva `/api/auth/register` | HIGH | `web.xml` | ✅ FIXED (Sprint 9) |
| V017 | A07 — Refresh token se ne rotira pri korišćenju | HIGH | `ApiTokenService.java` | ✅ FIXED (Sprint 9) |
| V018 | A09 — `clientIp()` prihvata X-Forwarded-For | LOW | `BaseApiServlet.java` | 🟡 Backlog |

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

## Fiksevi iz Sprint 9

### V012 — LIKE wildcards u pretrazi ✅ FIXED

`UserDao.buildWhereClause()` escape-uje `%`, `_`, `\` pre LIKE bindinga i dodaje `ESCAPE '\'` klauzulu. Nema SQL injection rizika (PreparedStatement), ali neočekivani rezultati pretrage su eliminisani.

### V013 — Profile izmene nisu u audit logu ✅ FIXED

`UserProfileServlet` loguje `EMAIL_CHANGED`, `PASSWORD_CHANGED`, `NAME_CHANGED` u `app_audit_log`. `AuditEvent` enum proširen odgovarajućim vrednostima.

### V014 — verifyUrl nije HTML-escaped ✅ FIXED

`EmailService.sendVerificationEmail()` primenjuje `escapeHtml()` i na `verifyUrl` pre umetanja u HTML template.

### V015 — API tokeni plaintext u bazi ✅ FIXED

**Severity:** CRITICAL (CVSS 9.1)
**Location:** `ApiTokenDao.java`

Access i refresh tokeni su bili čuvani kao raw hex stringovi (64 hex = 32 random bytes) direktno u koloni `api_token.token` / `api_token.refresh_token`.

**Fix:** `ApiTokenDao.hashToken()` — SHA-256 heširanje svih tokena pre upisa u bazu i pre lookup-a. Tok:
1. `ApiTokenService` generiše 32-byte random token (raw)
2. Vraća raw token klijentu (jedini trenutak kad je vidljiv)
3. `ApiTokenDao.insert()` piše SHA-256(raw) u bazu
4. Na svakom requestu: SHA-256(bearer token) → lookup u bazi
5. `deleteByToken()` i `updateTokens()` takođe heširaju pre DB operacije

SHA-256 bez sola je dovoljno jer su tokeni već 256-bitni random — nema potrebe za PBKDF2 koji bi bio preskup za per-request validaciju.

**Napomena:** Postojeći tokeni u bazi (plaintext) postaju nevažeći. Korisnici moraju ponovo da se loguju.

### V016 — Rate limit ne pokriva `/api/auth/register` ✅ FIXED

`web.xml` — dodat `RateLimitFilter` mapping za `/api/auth/register`. Endpoint je bio javno dostupan bez rate limitinga, omogućavajući mass account creation napad.

### V017 — Refresh token se ne rotira ✅ FIXED

**Severity:** HIGH (CVSS 7.4)
**Location:** `ApiTokenService.java`

`refreshAccessToken()` je vraćao isti refresh token posle rotacije access tokena. Ukradeni refresh token mogao je biti zloupotrebljavan neograničeno dok god ne istekne (90 dana).

**Fix:** `refreshAccessToken()` generiše i novi refresh token pri svakom pozivu. `ApiTokenDao.updateTokens()` atomično ažurira oba tokena. Klijent dobija novi access + novi refresh token. Stari refresh token odmah postaje nevažeći.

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

### V018 — `clientIp()` prihvata X-Forwarded-For 🟡 Backlog

**Severity:** LOW (CVSS 3.5)
**Location:** `BaseApiServlet.java`

`clientIp()` metoda čita `X-Forwarded-For` header koji klijent može lako da falsifikuje. Ovo utiče isključivo na audit log IP adresu — nema funkcionalni sigurnosni uticaj jer `RateLimitFilter` koristi isključivo `request.getRemoteAddr()`.

**Fix:** Ukloniti XFF logiku iz `clientIp()` i koristiti samo `request.getRemoteAddr()`.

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

🟢 **Sve CRITICAL/HIGH production ranjivosti zatvorene (Sprint 8 + Sprint 9)**

🟠 **Pre produkcije:**
- V002 — `PROJECT_STAGE = Production`
- Cookie `Secure=true`

🟡 **Backlog:**
- V018 — `clientIp()` XFF spoofing (audit log only, low impact)

🔵 **Prihvatljivo:**
- V006 — IDOR avatari
- V007 — MIME magic bytes
