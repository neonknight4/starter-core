# starter-core

Starter Maven `war` projekat za Java 17, JSP, JSF i MySQL na TomEE 10.

Ovaj projekat je zamišljen kao osnovni template za naredne aplikacije. Pravila razvoja i održavanja su definisana u [`AGENTS.md`](/home/mihailo-jankovic/NetBeansProjects/starter-core/AGENTS.md). Instrukcije za Claude Code su u [`CLAUDE.md`](/home/mihailo-jankovic/NetBeansProjects/starter-core/CLAUDE.md).
Plan narednih iteracija i dogovoreni backlog čuvaju se u [`DEVELOPMENT_PLAN.md`](/home/mihailo-jankovic/NetBeansProjects/starter-core/DEVELOPMENT_PLAN.md).

## Tehnologije

- Java 17
- Maven
- TomEE 10
- JSP
- JSF
- MySQL

## Ugrađeno

- poseban JSF login za `SUPERADMIN` i `ADMIN`
- poseban JSP login za user portal
- dvojezični public i app ekranovi (`sr` i `en`) preko resource bundle fajlova
- JSP stranice čitaju poruke kroz EL (`${i18n['key']}`) — bez scriptlet i18n poziva
- language switcher u zaglavlju koji čita aktivne jezike iz baze (`app_language`)
- redirect na `/admin/dashboard.xhtml` za admin flow
- redirect na `/user/home.jsp` za regular user flow
- JDBC DAO sloj spreman za lokalnu MySQL bazu
- modularni dark UI design sistem u `src/main/webapp/assets/css/`
- app shell sa sidebar navigacijom za admin i user stranice
- admin dashboard sa listom korisnika iz baze i osnovnim statistikama
- admin dashboard sa pretragom, filterima i aktivacijom/deaktivacijom korisnika
- admin dashboard sa role-aware sekcijom za kreiranje novih korisnika
- obavezna promena lozinke pri prvom logovanju (onboarding flow)
- korisnički profil sa promenom emaila, lozinke i upload profilne slike
- Inter + JetBrains Mono fontovi (Google Fonts CDN, fallback na sistemske fontove)

## Struktura projekta

- Java kod: [`src/main/java`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/java)
- JSP i JSF stranice: [`src/main/webapp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp)
- CSS: [`src/main/webapp/assets/css`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/assets/css)
- Web konfiguracija: [`src/main/webapp/WEB-INF/web.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/WEB-INF/web.xml)
- SQL skripte za ručno izvršavanje: [`db/mysql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql)
- flag asseti za language switcher: [`src/main/webapp/assets/flags`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/assets/flags)

## Login flow

- javni landing, login, onboarding, admin dashboard i user stranice čuvaju tekstove u `src/main/resources/i18n/messages_sr.properties` i `messages_en.properties`
- `LocaleFilter` injektuje `${i18n}` (`ResourceBundleMap`) i `${lang}` kao request atribute pre svakog requesta
- JSP stranice čitaju poruke kroz EL: `${i18n['key']}` i `${lang}` — bez scriptlet i18n poziva
- JSF stranice koriste `#{msg['key']}` (bundle deklarisan u `faces-config.xml`)
- aktivni jezici za switcher dolaze iz tabele `app_language`
- aktivni jezik se bira preko `?lang=<code>` i čuva u session-u za naredne requestove
- `SUPERADMIN` i `ADMIN` koriste [`admin/login.xhtml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/admin/login.xhtml)
- uspešan admin login vodi na [`admin/dashboard.xhtml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/admin/dashboard.xhtml)
- `SUPERADMIN` sa dashboarda može da kreira `SUPERADMIN`, `ADMIN` i `REGULAR_USER` naloge
- `ADMIN` sa dashboarda može da kreira `ADMIN` i `REGULAR_USER` naloge
- `REGULAR_USER` koristi [`login.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/login.jsp)
- običan login prihvata bilo kog aktivnog korisnika bez obzira na rolu
- običan login prihvata email adresu ili lokalni login identifikator kao što je `admin`
- običan login uvek vodi na [`user/home.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/user/home.jsp)

### Onboarding flow (first login)

Svi novi korisnici kreirani iz admin dashboarda dobijaju `must_change_password = 1`.

1. Admin kreira korisnika sa privremenom lozinkom
2. Korisnik se loguje privremenom lozinkom
3. Sistem preusmerava na [`user/complete-profile.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/user/complete-profile.jsp)
4. Korisnik postavlja novu lozinku (min. 8 karaktera)
5. Nakon uspešne promene: `must_change_password = 0`, `activated_at` i `password_changed_at` se postavljaju na `CURRENT_TIMESTAMP`
6. Korisnik ulazi u normalan flow (admin → dashboard, regular user → home)

`AuthFilter` blokira pristup svim rutama osim `/user/complete-profile.jsp` i `/complete-profile` dok `must_change_password = 1`.

## Build

Build komanda:

```bash
mvn -DskipTests package
```

Generisani `war` je:

- `target/starter-core.war`

## Podešavanje baze

Bezbedno pravilo za Git:

- lokalni DB kredencijali ne treba da budu u fajlovima koji se commituju
- koristi environment varijable ili JVM system properties

Podržane environment varijable:

- `STARTER_DB_JNDI`
- `STARTER_DB_URL`
- `STARTER_DB_USERNAME`
- `STARTER_DB_PASSWORD`

Podržane JVM system properties:

- `-Dstarter.db.jndi=...`
- `-Dstarter.db.url=...`
- `-Dstarter.db.username=...`
- `-Dstarter.db.password=...`

Podržan je i lokalni fajl za development:

- [`src/main/resources/local-db.properties.example`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/resources/local-db.properties.example)
- stvarni lokalni fajl je `src/main/resources/local-db.properties`
- `local-db.properties` je ignorisan kroz Git i ne ide na remote

Za tvoj lokalni setup koristi ove vrednosti:

```bash
STARTER_DB_URL='jdbc:mysql://localhost:3306/db_init?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Belgrade'
STARTER_DB_USERNAME='mihailo'
STARTER_DB_PASSWORD='<db_password>'
```

Ako ove vrednosti nisu postavljene, aplikacija pada nazad na vrednosti iz [`web.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/WEB-INF/web.xml), ali taj fajl sada ostaje bez tajni da bi bezbedno išao na Git.

Redosled učitavanja konfiguracije je:

1. environment varijable
2. JVM system properties
3. `local-db.properties`
4. `web.xml`

SQL fajlove izvršavaš ručno redom iz foldera [`db/mysql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql).

### Opcioni JNDI datasource

Ako kasnije odlučiš da prebaciš konekciju na TomEE datasource, spreman je primer u [`context.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/META-INF/context.xml).

Da pređeš na datasource režim:

1. ostavi ili prilagodi resource u [`context.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/META-INF/context.xml)
2. u [`web.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/WEB-INF/web.xml) postavi `app.db.jndi` na `java:comp/env/jdbc/starterDb`
3. isprazni `app.db.url`, `app.db.username` i `app.db.password`

Preporuka:

- za lokalni development koristi direktan JDBC preko environment varijabli
- za kasniji ozbiljniji deployment koristi JNDI datasource

Redosled za trenutno stanje:

1. [`001_create_app_user.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/001_create_app_user.sql)
2. [`002_alter_app_user_onboarding.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/002_alter_app_user_onboarding.sql)
3. [`003_create_user_avatar.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/003_create_user_avatar.sql)
4. [`004_create_app_language.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/004_create_app_language.sql)
5. [`101_seed_app_user.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/101_seed_app_user.sql)
6. [`102_seed_admin_local_login.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/102_seed_admin_local_login.sql)
7. [`103_seed_app_language.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/103_seed_app_language.sql)

### Multilanguage setup

- podržani jezici se čuvaju u tabeli `app_language`
- `active = 1` znači da se jezik prikazuje u header switcheru
- trenutno seed dodaje `sr` i `en`
- language switcher koristi zasebne flag fajlove `assets/flags/sr.svg` i `assets/flags/gb.svg`
- naziv flag fajla treba da prati kod jezika koji se koristi u UI-u (`sr`, `en`, itd.)
- za dodavanje novog jezika:
  1. dodaj novi `create/seed` SQL po pravilima ako menjaš šemu ili početne podatke
  2. dopuni `src/main/resources/i18n/messages_<code>.properties`
  3. obezbedi da `code` iz baze odgovara nazivu bundle fajla
  4. dodaj odgovarajući flag fajl u `src/main/webapp/assets/flags/` ako jezik treba da bude prikazan u switcheru

### Upload direktorijum

Profilne slike se čuvaju na fajlsistemu servera. Podrazumevano: `~/starter-core-uploads/avatars/`.

Konfiguriše se putem:
- env varijabla `STARTER_UPLOAD_DIR`
- JVM system property `-Dstarter.upload.dir=...`

Pravilo za dalje:

- svaka nova tabela dobija svoj poseban `create` SQL fajl
- seed ide u poseban SQL fajl
- SQL se čuva za ručno okidanje u bazi

## Test nalozi

- `superadmin@example.com` / `superadmin123`
- `admin@example.com` / `admin123`
- `admin` / `admin`
- `user@example.com` / `user123`

## UI design sistem

CSS je sada podeljen u više fajlova pod `src/main/webapp/assets/css/`.
`app.css` služi samo kao ulazna tačka koja učitava module preko `@import`.

Interaktivne akcije na JSF/JSP ekranima treba po default-u da koriste AJAX/parcijalni update gde god je to praktično, kako UI ne bi radio full-page refresh za filtere, forme i akcione dugmiće. Klasičan full submit koristi se samo kada je stvarno potreban redirect, promena cele rute ili pun reload stranice.

Struktura:
- `foundation/` — tokeni, base reset i utiliti klase
- `components/` — forme, language switcher, login layout, app shell, paneli, tabele i badge elementi
- `pages/` — landing i error stranice

Teme:
- **Admin** — default tamna tema, indigo akcent
- **User** — svetliji tamni tonovi, teal akcent (aktivira se atributom `data-role="user"` na `<html>` tagu)

Layout klase:
- `.login-page` — dvo-koloni login (forma + dekorativni panel)
- `.app-shell` — sidebar (232px) + main area
- `.panel`, `.stat-grid`, `.data-table` — kartice, metrike, tabele

Ne dodavati inline stilove. Svaka nova stranica koristi postojeće module ili proširuje odgovarajući CSS fajl.

## Sledeći koraci

Kada budemo dodavali nove module, radićemo ih ovim redom:

1. kod
2. SQL fajlovi po tabeli
3. ažuriranje `README.md`
4. po potrebi ažuriranje `AGENTS.md` i `CLAUDE.md`

## Git bezbednost

Na Git smeju da idu:

- Java kod
- JSP i JSF fajlovi
- CSS i statički resursi
- `pom.xml`
- SQL skripte bez privatnih podataka
- dokumentacija

Na Git ne smeju da idu:

- lozinke
- API ključevi
- privatni tokeni
- lokalni datasource kredencijali
- IDE private fajlovi
- build izlaz
