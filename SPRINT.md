# Sprint 1

**Period:** 2026-04-21 — 2026-04-27
**Cilj:** Zaokružiti admin upravljanje korisnicima i osnovna sigurnosna ojačavanja.

---

## Backlog sprinta

| # | Task | Veličina | Status |
|---|------|----------|--------|
| 1 | Admin reset lozinke | S | 🔲 Todo |
| 2 | Promena punog imena na profilu korisnika | XS | 🔲 Todo |
| 3 | HTTP security headeri u AuthFilter | XS | 🔲 Todo |

---

## Task definicije

### 1. Admin reset lozinke

Admin može da resetuje lozinku bilo kom korisniku direktno iz tabele na dashboardu.

**Šta se menja:**
- Dugme "Resetuj lozinku" pored "Deaktiviraj" u redu korisnika
- Inline forma (AJAX) ili modal: admin unosi privremenu lozinku
- Sistem postavlja novi `password_hash` i `must_change_password = 1`
- Korisnik pri sledećoj prijavi prolazi kroz `complete-profile.jsp`
- Admin ne može da resetuje sopstvenu lozinku ovim putem (mora profil stranicu)

**Fajlovi koji se menjaju:**
- `UserDao.java` — nova metoda `resetPassword(userId, hash)`
- `UserService.java` — nova metoda `resetPassword(userId, rawPassword)`
- `AdminDashboardBean.java` — nova akcija `resetUserPassword(user)`, novo polje `resetPasswordInput`
- `dashboard.xhtml` — novo dugme i inline input u tabeli korisnika

---

### 2. Promena punog imena na profilu

Korisnik može da promeni `full_name` sa profil stranice.

**Šta se menja:**
- Novi panel ili proširenje postojećeg Email panela na `/user/profile.jsp`
- `UserDao.java` — nova metoda `updateFullName(userId, fullName)`
- `UserService.java` — nova metoda `updateFullName(userId, fullName)`
- `UserProfileServlet.java` — novi `action=fullname` branch
- Nakon promene: ažurirati sesijskog usera, sidebar inicijali se osvežavaju

---

### 3. HTTP security headeri

`AuthFilter` trenutno ne šalje sigurnosne HTTP headere na zaštićenim rutama.

**Headeri koje dodajemo:**
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Cache-Control: no-store, no-cache, must-revalidate`

**Fajlovi koji se menjaju:**
- `AuthFilter.java` — headeri se dodaju u `doFilter()` za sve zaštićene rute

---

## Done

*(prazno na početku sprinta)*

## Blokirano

*(prazno na početku sprinta)*

---

## Napomene

- Svaki završen task = commit pre prelaska na sledeći
- Ako se task tokom rada pokaže veći nego što je procenjeno, prijavi — prenosimo u sledeći sprint
