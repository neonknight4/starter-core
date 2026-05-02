# Sprint 6

**Period:** 2026-05-01 — ongoing
**Cilj:** Unified login, role-based routing, vizuelno razlikovanje admin/superadmin.

---

## Done

| # | Task | Veličina | Status |
|---|------|----------|--------|
| 1 | Unified login flow — jedan `/login` za sve uloge | S | ✅ Done |
| 2 | Role-based redirect u `LoginServlet` | XS | ✅ Done |
| 3 | Uklonjen `admin/login.xhtml` i `AdminLoginBean.login()` | XS | ✅ Done |
| 4 | `data-role` atribut na svim admin stranicama | XS | ✅ Done |
| 5 | `[data-role="superadmin"]` CSS tema (purple akcent) | XS | ✅ Done |
| 6 | Sidebar prikazuje stvarnu rolu (`adminLoginBean.displayRole`) | XS | ✅ Done |
| 7 | Mail infrastruktura (`EmailService`, HTML template loader, AppConfig mail config) | S | ✅ Done |
| 8 | Rucna registracija + admin settings toggle (`AppSettingService`, `SettingsBean`, `settings.xhtml`) | M | ✅ Done |
| 9 | Email verifikacija: token inline na `app_user`, `VerifyServlet`, `RegisterServlet` sa dynamickim base URL | M | ✅ Done |
| 10 | "Email na čekanju" onboarding status u admin dashboardu | XS | ✅ Done |

---

## Backlog

*(nema otvorenih taskova)*

---

## Napomene

- Svaki završen task = commit pre prelaska na sledeći
- Ako se task tokom rada pokaže veći nego što je procenjeno, prijavi — prenosimo u sledeći sprint
