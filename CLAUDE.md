# starter-core — Claude Instructions

Maven `war` template za Java 17 + TomEE 10 + JSP + JSF + MySQL.
Služi kao baza za buduće aplikacije. Pravila čuvati jednostavnim i primenljivim.

## Build

```bash
mvn -DskipTests package        # generisani WAR: target/starter-core.war
mvn clean package -DskipTests  # čist build
```

## Struktura projekta

```
src/main/java/com/starter/
  beans/       — JSF @Named managed beans (AdminLoginBean)
  config/      — AppConfig (ServletContextListener, učitava DB konfiguraciju)
  dao/         — JDBC DAO, UserDao
  model/       — User, UserRole
  service/     — AuthService
  servlet/     — @WebServlet handleri (LoginServlet, LogoutServlet)
  util/        — DatabaseProvider, PasswordUtil, SessionKeys, ResourceBundleMap
  web/         — AuthFilter, LocaleFilter

src/main/webapp/
  assets/css/app.css         — CSS entrypoint koji učitava modularne stilove
  index.jsp                  — landing page
  login.jsp                  — user login (JSP, POST → /login)
  access-denied.jsp          — 403 stranica
  user/home.jsp              — home za REGULAR_USER (zaštićeno)
  admin/login.xhtml          — admin login (JSF, AdminLoginBean)
  admin/dashboard.xhtml      — admin dashboard (JSF, zaštićeno)
  WEB-INF/web.xml
  META-INF/context.xml       — JNDI datasource primer (opciono)

db/mysql/                    — SQL skripte, izvršavati ručno redom
```

## Auth model

| Uloga | Login stranica | Nakon logina |
|-------|---------------|-------------|
| `SUPERADMIN`, `ADMIN` | `/admin/login.xhtml` (JSF, AdminLoginBean) | `/admin/dashboard.xhtml` |
| bilo koji aktivan korisnik | `/login.jsp` (JSP, POST → LoginServlet) | `/user/home.jsp` |

`AuthFilter` štiti sve rute osim `/`, `/index.jsp`, `/login.jsp`, `/login`, `/logout`, `/access-denied.jsp`, `/admin/login.xhtml`, `/assets/*`, `/jakarta.faces.resource/*`.

Admin rute (`/admin/*`) zahtevaju `role.isAdminAreaRole() == true`.

Sesija: `SessionKeys.CURRENT_USER` → `User` objekat.

`/login.jsp` prihvata email adresu ili lokalni login identifikator, na primer `admin`.

## Baza podataka

**Jedina tabela trenutno:** `app_user` (id, email, password_hash, full_name, role, active, created_at)

**NIKAD ORM** — čist JDBC sa `PreparedStatement`. Nema Hibernate, nema JPA.

**Konfiguracija** (redosled učitavanja):
1. Environment varijable: `STARTER_DB_JNDI`, `STARTER_DB_URL`, `STARTER_DB_USERNAME`, `STARTER_DB_PASSWORD`
2. JVM system properties: `-Dstarter.db.url=...` itd.
3. `src/main/resources/local-db.properties` (gitignored, za lokalni dev)
4. `web.xml` context params (ostavljati prazne)

**SQL fajlovi** — izvršavati ručno u numerisanom redu:
- `001_create_app_user.sql`
- `101_seed_app_user.sql`
- `102_seed_admin_local_login.sql` ← samo za lokalni dev, sadrži admin/admin hash

SQL konvencija za nove tabele:
- `00x_create_<ime>.sql` — CREATE TABLE
- `10x_seed_<ime>.sql` — početni podaci
- nikad retroaktivno menjati fajlove koji su već primenjeni u bazi

## UI / CSS design sistem

Design sistem je prebačen sa Claude Design React templatea u čist CSS.

**Fajlovi:**
- `assets/css/app.css` — entrypoint koji učitava modularne CSS fajlove preko `@import`
- `assets/css/foundation/` — tokeni, reset i utility sloj
- `assets/css/components/` — deljeni UI moduli
- `assets/css/pages/` — page-level stilovi
- `assets/icons.svg` — SVG sprite sa `<symbol>` definicijama; sve ikone idu ovde
- Svi statički resursi (slike, fontovi, fajlovi) idu u `assets/` direktorijum

**SVG ikone:** nikad inline SVG u JSP/XHTML stranicama. Koristiti sprite:
- JSP (sa scriptletom): `<svg width="N" height="N"><use href="<%= ctx %>/assets/icons.svg#id"></use></svg>`
- JSP (bez scriptleta): `<svg width="N" height="N"><use href="${pageContext.request.contextPath}/assets/icons.svg#id"></use></svg>`
- XHTML: `<svg width="N" height="N"><use href="#{request.contextPath}/assets/icons.svg#id"/></svg>`
- Nova ikona = novi `<symbol>` u `icons.svg`

**CSS varijable:** sve boje i radii su u `:root` i `[data-role="user"]`.
- Admin stranice: default tema (tamno/indigo akcent)
- User stranice: `data-role="user"` na `<html>` tagu (teal akcent, svetliji tamni tonovi)

**Fontovi:** Inter + JetBrains Mono sa Google Fonts CDN. Fallback stack funkcioniše bez interneta.

**Ključne CSS klase:**
- `.login-page` / `.login-form-side` / `.login-side-panel` — dvo-koloni login layout
- `.app-shell` — grid sidebar (232px) + main
- `.sidebar`, `.nav-item`, `.nav-item--active` — sidebar navigacija
- `.panel`, `.panel-body`, `.panel-body-lg` — kartice
- `.stat-grid`, `.stat-card` — grid metrika
- `.data-table` — tabela korisnika
- `.badge-admin`, `.badge-user`, `.status-badge` — tagovi
- `.landing-page` — landing sa orb gradijentima
- `.error-page`, `.error-code` — 403/404 ekrani

**Pravilo:** novi UI ekrani koriste postojeće klase. Inline stilovi su zabranjeni. Ako treba nova klasa, dodaje se u odgovarajući modularni CSS fajl, dok `app.css` ostaje samo entrypoint.

**AJAX pravilo:** za interaktivne UI akcije koristiti AJAX/parcijalni update gde god je moguće i smisleno. Filteri, forme, tabele i akcioni dugmići ne treba da rade full-page refresh ako akcija može da se reši parcijalnim rerenderom. Full submit ostaviti za logine, eksplicitne redirect flow-ove i promene rute.

## Sigurnost — poznati problemi (TODO)

1. **KRITIČNO:** `PasswordUtil.sha256()` koristi nesalted SHA-256. Zameniti sa PBKDF2WithHmacSHA256 pre produkcije. Sve postojeće lozinke su pokvarene nakon promene.
2. **VISOKO:** `102_seed_admin_local_login.sql` sadrži SHA-256("admin"). Ovaj fajl NE ide u produkcijsku bazu.
3. **VISOKO:** `web.xml` ima `jakarta.faces.PROJECT_STAGE = Development`. Promeniti na `Production` za deployment.
4. **SREDNJE:** `AuthFilter` ne dodaje HTTP security headere. Dodati `X-Content-Type-Options`, `X-Frame-Options`, `Cache-Control: no-store`.
5. **SREDNJE:** Nema rate limitinga na login endpointima.

## Pravila rada

1. Nikad ne menjati generisani kod u `target/` direktno.
2. Svaka funkcionalna izmena ažurira `README.md` ako menja setup, build, login flow ili bazu.
3. Nova tabela = novi numerisani SQL fajl u `db/mysql/`.
4. Tajne vrednosti ne idu na Git (lozinke, API ključevi, lokalni kredencijali).
5. `local-db.properties` je gitignored — ne pokušavati ga commitovati.
6. `context.xml` sadrži samo primer placeholdere, ne prave kredencijale.
7. Ne dodavati Spring, Hibernate, JPA ili druge frameworke — ovo je Jakarta EE projekat.
8. Ne dodavati automatske test infrastrukture — projekat nema testove.
9. Kod novih JSF interakcija podrazumevano koristiti `f:ajax` ili ekvivalentan parcijalni update, osim ako postoji jasan razlog za full-page submit.

## i18n — pristup porukama u JSP

JSP stranice pristupaju porukama isključivo kroz EL — bez scriptleta za i18n:

```jsp
${i18n['key']}          <%-- statička poruka --%>
${lang}                 <%-- kod aktivnog jezika: "sr" ili "en" --%>
```

`LocaleFilter` injektuje oba atributa pre svakog requesta:
- `"i18n"` → `ResourceBundleMap` (wraps `ResourceBundle`, implements `Map<String,String>`)
- `"lang"` → `String` kod aktivnog jezika

JSF stranice koriste `#{msg['key']}` (deklarisano u `faces-config.xml` kao `<var>msg</var>`).

Scriptlet ostaje samo za:
- Java logiku (switch/case za flash poruke, dinamički ključevi tipa `"role." + role.name()`)
- `LocaleUtil.format(request, "key", arg)` — MessageFormat sa runtime argumentima
- Kontrolne strukture (if/else za conditional rendering, language switcher petlja)

## Korisni grep paterni

```bash
rg "pattern" src/main/java src/main/webapp
rg "SessionKeys" src/main/java      # praćenje sesijskog stanja
rg "PreparedStatement" src/main/java  # sve SQL upite
```
