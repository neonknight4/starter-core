# starter-core

Starter Maven `war` projekat za Java 17, JSP, JSF i MySQL na TomEE 10.

Ovaj projekat je zamišljen kao osnovni template za naredne aplikacije. Pravila razvoja i održavanja su definisana u [`AGENTS.md`](/home/mihailo-jankovic/NetBeansProjects/starter-core/AGENTS.md).

## Tehnologije

- Java 17
- Maven
- TomEE 10
- JSP
- JSF
- MySQL

## Ugrađeno

- poseban JSF login za `SUPERADMIN` i `ADMIN`
- poseban JSP login za `REGULAR_USER`
- redirect na `/admin/dashboard.xhtml` za admin flow
- redirect na `/user/home.jsp` za regular user flow
- JDBC DAO sloj spreman za lokalnu MySQL bazu
- zaseban CSS u `src/main/webapp/assets/css/app.css`

## Struktura projekta

- Java kod: [`src/main/java`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/java)
- JSP i JSF stranice: [`src/main/webapp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp)
- CSS: [`src/main/webapp/assets/css`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/assets/css)
- Web konfiguracija: [`src/main/webapp/WEB-INF/web.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/WEB-INF/web.xml)
- SQL skripte za ručno izvršavanje: [`db/mysql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql)

## Login flow

- `SUPERADMIN` i `ADMIN` koriste [`admin/login.xhtml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/admin/login.xhtml)
- uspešan admin login vodi na [`admin/dashboard.xhtml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/admin/dashboard.xhtml)
- `REGULAR_USER` koristi [`login.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/login.jsp)
- običan login prihvata bilo kog aktivnog korisnika bez obzira na rolu
- običan login uvek vodi na [`user/home.jsp`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/user/home.jsp)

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
2. [`101_seed_app_user.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/101_seed_app_user.sql)
3. [`102_seed_admin_local_login.sql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql/102_seed_admin_local_login.sql)

Pravilo za dalje:

- svaka nova tabela dobija svoj poseban `create` SQL fajl
- seed ide u poseban SQL fajl
- SQL se čuva za ručno okidanje u bazi

## Test nalozi

- `superadmin@example.com` / `superadmin123`
- `admin@example.com` / `admin123`
- `admin` / `admin`
- `user@example.com` / `user123`

## Sledeći koraci

Kada budemo dodavali nove module, radićemo ih ovim redom:

1. kod
2. SQL fajlovi po tabeli
3. ažuriranje `README.md`
4. po potrebi ažuriranje `AGENTS.md`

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
