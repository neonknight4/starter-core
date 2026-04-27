# Development Plan

Plan razvoja za `starter-core`. Cuva dogovorene sledece korake koji jos nisu implementirani.

---

## Zavrseno u prethodnoj iteraciji

- uveden multilanguage setup za `sr` i `en`
- javni i glavni app ekrani koriste resource bundle fajlove
- aktivni jezici dolaze iz tabele `app_language`
- language switcher je dodat u gornji desni ugao i koristi zasebne flag fajlove iz `assets/flags/`

---

## Sledece iteracije — predlozi

### A. Admin reset lozinke *(direktan nastavak)*

Logican sledeci korak posle onboarding flowa.

- dugme "Resetuj lozinku" u tabeli korisnika na dashboardu
- admin unosi privremenu lozinku za korisnika
- sistem postavlja `must_change_password = 1`
- korisnik ce pri sledecoj prijavi proci kroz `complete-profile.jsp` flow
- opciono: automatski generisana privremena lozinka umesto rucnog unosa

---

### B. Editovanje korisnika iz admina

Trenutno admin moze samo da kreira i aktivira/deaktivira. Fale:

- promena imena (`full_name`)
- promena role (uz role-aware ogranicenja — admin ne moze da postavi superadmin)
- promena emaila uz proveru jedinstvenosti
- opciono brisanje naloga (soft delete ili hard delete uz `ON DELETE CASCADE`)

Implementacija: inline modal ili nova admin stranica `/admin/edit-user.xhtml`.

---

### C. Profil — puno ime

Na `/user/profile.jsp` trenutno se moze menjati samo email, lozinka i avatar.
Nedostaje promena punog imena (`full_name`).

- novi panel ili prosirenje Email panela
- `UserDao.updateFullName()` + `UserService`
- azurirati sesijskog usera i sidebar inicijale nakon promene

---

### D. Sigurnosna ocvrsnjivanja

Poznati problemi iz `CLAUDE.md` koje treba resiti pre produkcije:

1. **KRITICNO** — `PasswordUtil.sha256()` je unsalted SHA-256. Zameniti sa `PBKDF2WithHmacSHA256`. Sve postojece lozinke su pokvarene nakon migracije — treba plan za reset.
2. **VISOKO** — `AuthFilter` ne salje HTTP security headere. Dodati `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Cache-Control: no-store` za zasticene rute.
3. **SREDNJE** — Nema rate limitinga na `/login` i `/complete-profile`. Minimalan in-memory throttle po IP adresi.
4. **NIZKO** — `web.xml` ima `PROJECT_STAGE = Development`. Promeniti na `Production` za deployment.

---

### E. Audit log

Trag administrativnih akcija — ko je sta radio i kada.

Nova tabela `audit_log`:
- `id`, `actor_id` (ko je uradio), `target_user_id` (nad kim), `action` (CREATE, DEACTIVATE, RESET_PASSWORD, itd.), `created_at`

Logovanje u:
- `AdminDashboardBean.createUser()`
- `AdminDashboardBean.toggleUserStatus()`
- buduce reset-password akcije

Prikaz u dashboardu: nova sekcija "Poslednje aktivnosti" sa poslednjih N zapisa.

---

### F. Paginacija korisnicke liste

Trenutno `findAll()` vraca sve korisnike odjednom. Za veci broj naloga treba stranicenje.

- `UserDao.findPage(int offset, int limit, UserFilter filter)` + `UserDao.countFiltered(UserFilter filter)`
- `AdminDashboardBean` drzi `currentPage`, `pageSize`
- AJAX navigacija kroz stranice (prethodno/sledece, broj stranice)
- `UserFilter` POJO koji enkapsulira `searchTerm`, `selectedRole`, `selectedStatus`

---

### G. Zaboravljena lozinka *(zahteva SMTP)*

Klasican "Forgot password" flow:

- korisnik unosi email na `/forgot-password.jsp`
- sistem generise token (UUID), cuva ga u novoj tabeli `password_reset_token` sa `expires_at`
- salje email sa linkom `/reset-password?token=...`
- korisnik postavlja novu lozinku, token se brise
- zahteva SMTP konfiguraciju (JavaMail ili Sendgrid HTTP API)

Ovo uvodi prvu eksternu zavisnost u projekat — odluciti da li je u opsegu template-a.

---

### H. Admin profil stranica

Admin trenutno nema nacin da promeni sopstveni email, lozinku ili avatar iz admin zone.

- nova stranica `/admin/profile.xhtml` (JSF, admin tema)
- iste sekcije kao `/user/profile.jsp` ali sa admin stilom
- ili: redirekt na `/user/profile.jsp` koji vec radi za sve role

---

### I. Admin upravljanje jezicima

Sada se aktivni jezici citaju iz baze, ali nema admin UI za to.

- nova admin sekcija za listu jezika iz `app_language`
- ukljucivanje/iskljucivanje jezika preko `active`
- promena `display_order`
- opciono upload / izbor flag fajla po jeziku

---

## Tehnicke napomene

- Svaka nova tabela = novi numerisani SQL fajl u `db/mysql/`
- Redosled SQL fajlova dokumentovati u `README.md`
- Nema automatskih testova, nema Spring-a, nema ORM-a
- AJAX/parcijalni update podrazumevano za sve JSF interakcije
