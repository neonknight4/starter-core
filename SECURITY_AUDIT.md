# Security Audit Report

**Scope:** `src/main/java/com/starter/` + `src/main/webapp/`
**Auditor:** Claude (AI)
**Date:** 2026-04-28
**Standard:** OWASP Top 10 (2021)

---

## Executive Summary

- **Risk Level:** HIGH → MEDIUM (posle primenjenih fixeva)
- **Vulnerabilities Found:** 7
- **Fixed in ovoj sesiji:** V001, mysql-connector upgrade

---

## Vulnerability Matrix

| ID | Category | Severity | Location | Status |
|----|----------|----------|----------|--------|
| V001 | A07 Auth Failures — Session Fixation | HIGH | `LoginServlet.java:35`, `AdminLoginBean.java:37` | ✅ FIXED |
| V002 | A05 Misconfiguration — JSF Development Stage | HIGH | `web.xml:8` | ⏳ Pre-prod |
| V003 | A01 Broken Access Control — CSRF na JSP formama | MEDIUM | `UserProfileServlet`, `AvatarUploadServlet` | 🔵 OPEN |
| V004 | A05 Misconfiguration — Missing CSP header | MEDIUM | `AuthFilter.java` | 🔵 OPEN |
| V005 | A07 Auth Failures — No brute-force protection | MEDIUM | `LoginServlet`, `AdminLoginBean` | 🔵 Sprint 3 |
| V006 | A01 Broken Access Control — IDOR na avatarima | LOW | `AvatarServlet.java:33` | 🔵 Acceptable |
| V007 | A02 Crypto — MIME type bez magic bytes | LOW | `UserAvatarService.java:44` | 🔵 Acceptable |

---

## V001 — Session Fixation ✅ FIXED

**Severity:** HIGH (CVSS 7.5)
**Location:** `LoginServlet.java`, `AdminLoginBean.java`

`getSession(true)` vraćao postojeću sesiju bez invalidacije. Fiksirano invalidacijom stare sesije pre kreiranja nove pri svakom uspešnom loginu.

```java
// Fix u LoginServlet i AdminLoginBean:
HttpSession old = request.getSession(false);
if (old != null) old.invalidate();
HttpSession session = request.getSession(true);
session.setAttribute(SessionKeys.CURRENT_USER, user);
```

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

## V003 — CSRF na JSP formama 🔵 OPEN

**Severity:** MEDIUM (CVSS 5.4)
**Location:** `/update-profile`, `/complete-profile`, `/upload-avatar`

JSF forme imaju `ViewState` CSRF zaštitu. JSP forme nemaju token. Maliciozni sajt može triggerovati promenu emaila/lozinke autentifikovanog korisnika.

**Attack vector:**
```html
<form action="https://app.example.com/update-profile" method="post">
  <input name="action" value="email">
  <input name="email" value="attacker@evil.com">
</form>
<script>document.forms[0].submit()</script>
```

**Remediation:** Dodati CSRF token u sesiju + hidden field, validirati u servletima.

---

## V004 — Missing Content-Security-Policy 🔵 OPEN

**Severity:** MEDIUM (CVSS 5.0)
**Location:** `AuthFilter.java`

`AuthFilter` postavlja `X-Content-Type-Options` i `X-Frame-Options`, ali ne i CSP.

```java
// Dodati u AuthFilter.doFilter():
httpResponse.setHeader("Content-Security-Policy",
    "default-src 'self'; " +
    "style-src 'self' https://fonts.googleapis.com; " +
    "font-src 'self' https://fonts.gstatic.com; " +
    "img-src 'self' data:; " +
    "script-src 'self'");
httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
```

---

## V005 — No Brute-Force Protection 🔵 Sprint 3

**Severity:** MEDIUM (CVSS 5.3)
**Location:** `LoginServlet.java`, `AdminLoginBean.java`

Neograničen broj pokušaja logina. Već u Sprint 3 backlogu (task 5).

---

## V006 — IDOR na avatarima 🔵 Acceptable

**Severity:** LOW (CVSS 3.1)
**Location:** `AvatarServlet.java:33`

`/avatar/{userId}` vraća avatar bilo kog korisnika autentifikovanom korisniku. Prihvatljivo za template jer su avatari profile slike niske osetljivosti. Za aplikacije sa privatnim profilima dodati proveru role/vlasništva.

---

## V007 — MIME type bez magic bytes 🔵 Acceptable

**Severity:** LOW (CVSS 2.5)
**Location:** `UserAvatarService.java:44`

Validacija MIME tipa se oslanja na `Content-Type` header (user-supplied). Rizik ograničen jer se fajlovi čuvaju van webroot-a i nema server-side izvršavanja. Za produkciju razmotriti Apache Tika za magic bytes validaciju.

---

## Security Headers Check

| Header | Status | Napomena |
|--------|--------|----------|
| X-Content-Type-Options | ✅ | `nosniff` |
| X-Frame-Options | ✅ | `DENY` |
| Cache-Control | ✅ | `no-store` |
| Content-Security-Policy | ❌ | V004 — dodati |
| Strict-Transport-Security | ❌ | Samo za HTTPS deployment |
| Referrer-Policy | ❌ | Dodati uz CSP |

---

## Dependency Vulnerabilities

| Paket | Stara verzija | Nova verzija | Status |
|-------|--------------|-------------|--------|
| `mysql-connector-j` | 8.3.0 | 9.1.0 | ✅ UPGRADED |
| `jakarta.jakartaee-web-api` | 10.0.0 | — | ✅ provided/TomEE |

---

## Remediation Priority

🔴 **Immediate (pre produkcionog deploymenata):**
1. ~~V001 — Session fixation~~ ✅ FIXED
2. V002 — `PROJECT_STAGE = Production`

🟠 **This Sprint / Soon:**
3. V004 — CSP + Referrer-Policy header u `AuthFilter`
4. V005 — Rate limiting na login endpointima (Sprint 3, task 5)

🟡 **Backlog:**
5. V003 — CSRF tokeni za JSP forme
6. V006 — IDOR avatar provera (ako avatari postanu privatni)
7. V007 — Magic bytes MIME validacija
