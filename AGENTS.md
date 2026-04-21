# AGENTS.md

Ovaj fajl definiše pravila rada za AI i za budući razvoj projekta `starter-core`.

## Cilj projekta

`starter-core` je početni Maven `war` template za:

- Java 17
- TomEE 10
- JSP
- JSF
- MySQL

Projekat služi kao baza za buduće aplikacije i zato izmene moraju da ostanu:

- jednostavne za ponovno korišćenje
- jasno dokumentovane
- ručno primenljive na bazi

## Obavezna pravila rada

1. Svaka funkcionalna izmena mora da ažurira [`README.md`](/home/mihailo-jankovic/NetBeansProjects/starter-core/README.md) ako menja setup, tok rada, login flow, build ili bazu.
2. Svaka promena šeme baze mora da doda novi SQL fajl u [`db/mysql`](/home/mihailo-jankovic/NetBeansProjects/starter-core/db/mysql).
3. SQL fajlovi moraju da budu ručni i izvršivi redom iz baze, bez oslanjanja na automatske migracije.
4. Svaka tabela mora da ima svoj poseban `create` SQL fajl.
5. Seed podaci treba da budu u posebnom `seed` fajlu, odvojeno od `create table`.
6. Ne menjati postojeće SQL fajlove retroaktivno ako su već primenjeni u bazi.
7. Za novu tabelu dodavati novi numerisani fajl, ne dopisivati sve u jedan `schema.sql`.
8. Stilovi se organizuju modularno u više CSS fajlova pod `src/main/webapp/assets/css`, grupisano po odgovornosti.
9. Novi UI ekrani moraju da koriste postojeću CSS strukturu ili da prošire odgovarajuće module umesto inline stilova.
10. Ako se menja login ili autorizacija, mora da se dokumentuje koji tip korisnika ide na koju stranu.
11. Ako se menja konekcija ka bazi, mora da se ažuriraju i [`README.md`](/home/mihailo-jankovic/NetBeansProjects/starter-core/README.md) i eventualni datasource primeri poput [`context.xml`](/home/mihailo-jankovic/NetBeansProjects/starter-core/src/main/webapp/META-INF/context.xml).
12. Tajne vrednosti ne smeju da ostanu u fajlovima koji idu na Git.
13. Lozinke, API ključevi i lokalni kredencijali moraju da dolaze iz environment varijabli, system properties ili lokalne server konfiguracije.
14. Interaktivne UI akcije treba po default-u da koriste AJAX/parcijalni update gde god je to moguće, umesto full-page refresh pristupa.
15. Full submit i pun reload stranice koristiti samo kada su stvarno potrebni zbog redirect-a, promene rute ili kompletnog reload flow-a.

## SQL konvencija

Format fajlova:

- `001_create_app_user.sql`
- `101_seed_app_user.sql`
- `002_create_<table>.sql`
- `102_seed_<table>.sql`

Pravila:

- `00x` blok koristi se za kreiranje tabela
- `10x` blok koristi se za početni seed
- jedna tabela = jedan `create` fajl
- jedan seed domen = jedan `seed` fajl

## Dokumentacija

`README.md` mora da sadrži:

- šta projekat radi
- koje tehnologije koristi
- kako se pokreće build
- kako se baza podiže ručno
- koje SQL fajlove treba izvršiti i kojim redom
- test naloge ako postoje

## Trenutni auth model

- `SUPERADMIN` i `ADMIN` koriste admin login
- admin login vodi na `/admin/dashboard.xhtml`
- `REGULAR_USER` koristi user login
- user login vodi na `/user/home.jsp`

## Pravilo za buduće AI izmene

Kada AI menja projekat, treba da:

1. prvo proveri postojeću dokumentaciju i SQL strukturu
2. napravi izmene u kodu
3. doda ili ažurira SQL fajlove ako je baza promenjena
4. ažurira `README.md`
5. po potrebi ažurira `AGENTS.md` ako se uvede novo trajno pravilo
