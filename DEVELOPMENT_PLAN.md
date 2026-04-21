# Development Plan

Plan razvoja za sledece iteracije projekta `starter-core`.

Ovaj fajl cuva dogovorene naredne korake koji jos nisu implementirani, kako bi razvoj ostao jasan i ponovljiv.

## Sledeca iteracija

Tema: onboarding korisnika posle kreiranja naloga i obavezna promena lozinke pri prvom logovanju.

### Klucna odluka

Ne koristiti `active = false` za stanje "korisnik jos nije zavrsio prvo logovanje".

Razlog:
- `active` trenutno znaci da nalog moze ili ne moze da se uloguje
- ako je korisnik kreiran kao neaktivan, ne moze ni da dodje do ekrana za postavljanje nove lozinke
- zato onboarding status mora biti odvojen od admin aktivacije/deaktivacije naloga

Predlog modela:
- `active` ostaje admin enable/disable flag
- dodati `must_change_password` za obaveznu promenu lozinke pri prvom logovanju
- dodati `activated_at` da se zna kada je korisnik stvarno zavrsio prvi ulaz u sistem
- opciono dodati `password_changed_at` za audit i buduca pravila

## Faze implementacije

### 1. SQL i baza

- dodati novi numerisani SQL fajl za prosirenje `app_user` tabele
- ne menjati retroaktivno postojece SQL fajlove
- planirane kolone:
- `must_change_password TINYINT(1) NOT NULL DEFAULT 0`
- `activated_at TIMESTAMP NULL`
- opciono `password_changed_at TIMESTAMP NULL`

### 2. Model i DAO sloj

- prosiriti `User` model novim poljima
- azurirati `UserDao` mapiranje i postojece upite
- dodati metode za:
- setovanje nove lozinke
- postavljanje `must_change_password = 0`
- upis `activated_at`
- opciono upis `password_changed_at`

### 3. Kreiranje korisnika iz admin dashboarda

- pri kreiranju naloga postaviti privremenu lozinku
- postaviti `must_change_password = 1`
- postaviti `activated_at = null`
- ostaviti `active = 1`

To omogucava:
- korisnik moze da se uloguje prvi put
- ali ne moze da nastavi normalan flow dok ne promeni lozinku

### 4. Login flow

- posle uspesnog logina proveravati `must_change_password`
- ako je ukljucen, preusmeriti korisnika na stranicu za zavrsetak prvog logovanja umesto na regularan home ekran
- zadrzati postojece role-based redirecte tek nakon uspesne promene lozinke

Predlog ruta:
- `/user/complete-profile.jsp`
- ili `/user/change-password.jsp`

## 5. Profil stranica

- napraviti stranicu za editovanje profila
- ista stranica treba da podrzi:
- obavezni first-login flow
- kasnije redovno editovanje profila

Minimalne sekcije:
- osnovni podaci
- promena lozinke
- poruka da je promena lozinke obavezna pri prvom ulasku

Ako je first-login flow aktivan:
- korisnik ne sme da nastavi dalje dok ne postavi novu lozinku

### 6. Auth zastita ruta

- ako korisnik ima `must_change_password = 1`, ograniciti pristup ostalim stranicama
- dozvoliti samo:
- logout
- change-password ili complete-profile ekran
- staticke resurse

### 7. Aktivacija naloga

Umesto:
- "nalog je neaktivan dok se korisnik prvi put ne uloguje"

Koristiti:
- nalog je aktivan za login od trenutka kreiranja
- `activated_at` se popunjava kada korisnik uspesno zavrsi obaveznu promenu lozinke

To daje cistije znacenje polja:
- `active` = admin kontrola pristupa
- `activated_at` = korisnik je zavrsio prvi onboarding

### 8. Dashboard izmene

- prikazati onboarding status u tabeli korisnika
- dodati pregled koliko korisnika jos nije zavrsilo prvo podesavanje lozinke
- pripremiti teren za admin reset lozinke u narednoj iteraciji

### 9. Dokumentacija

- azurirati `README.md`
- dodati nove SQL skripte u dokumentovani redosled izvrsavanja
- opisati novi login flow:
- admin kreira korisnika
- korisnik se loguje privremenom lozinkom
- sistem trazi novu lozinku
- nakon toga korisnik ulazi u normalan flow

## Posle ove iteracije

Sledeci logican korak:
- admin reset lozinke koji ponovo postavlja privremenu lozinku
- `must_change_password = 1`
- opcioni audit trag za administrativne promene nad korisnicima
