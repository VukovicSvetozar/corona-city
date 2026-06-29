<br>
<br>
<div align="center">
  <h1>Corona City Simulation</h1> 
</div>
<br>
<br>
<br>

<div style="page-break-before: always;"></div>

**Corona City** je napredna desktop aplikacija za simulaciju, upravljanje i koordinaciju sistema za nadzor stanovništva nakon pojave fiktivnog virusa *JavaKov-20*.
Aplikacija demonstrira praktičnu primjenu naprednih koncepata objektno-orijentisanog programiranja, konkurentnog programiranja (višenitnosti), kompleksnih mehanizama sinhronizacije niti, reaktivnog nadgledanja fajl sistema, te perzistencije i serijalizacije podataka u Javi.
<div align="center">
  <img src="assets/1.png" width="30%" alt="Simulacija u radu - detalj 1">&nbsp;
  <img src="assets/3.png" width="36%" alt="Simulacija u radu - detalj 2">
</div>

---

## 🛠️ Ključne Arhitektonske Funkcionalnosti

### 1. Dinamička Inicijalizacija i Algoritam Populacije Matrice
* **Konfiguracija parametara:** Prije generisanja samog grada, aplikacija omogućava dinamičko postavljanje početnih uslova kroz unos broja stanovnika po grupama, broja kuća, kontrolnih punktova i ambulantnih vozila.
* **Slučajni generator entiteta:** Sistem automatski dodjeljuje jedinstvene identifikatore i na slučajan način generiše lične podatke (ime, prezime, godište i pol) za svakog stanovnika.
* **Grupisanje sa poslovnim pravilima:** Implementiran je namjenski algoritam za raspoređivanje stanovnika po kućama koji strogo poštuje pravilo domena da djeca ne mogu biti ostavljena sama u stambenom objektu.
* **Prostorna validacija i ograničenja:** Prilikom pozicioniranja objekata na matrici, sistem garantuje da se kuća i kontrolni punkt ne mogu naći na istoj koordinati, dok su vanjske ivice (prvi/posljednji red i kolona) rezervisane isključivo za četiri ugaone ambulante.

### 2. Višenitni Sistem Nadzora, Sinhronizacija i Upravljanje Alarmima
* **Konkurentno kretanje stanovnika:** Svaki aktivirani snowman predstavlja nezavisnu nit (`Thread`) koja autonomno vrši proračun sljedeće pozicije na matrici u realnom vremenu, poštujući definisane prostorne restrikcije i radijus kretanja.
* **Automatska detekcija i kontrolni punktovi:** Kontrolni punktovi konstantno i nezavisno skeniraju temperaturu stanovnika u radijusu od jednog polja oko svoje pozicije. Ukoliko se detektuje vrijednost iznad 37°C, sistem automatski aktivira alarm i smješta ga na centralni stek alarma (`Stack`).
* **Sinhronizovano slanje ambulantnih vozila:** Pritiskom na dugme za slanje vozila, sa steka se skida poslednji registrovani alarm (LIFO princip), nakon čega se aktivira nit ambulantnog vozila koja se kreće prema tačnim koordinatama zaražene osobe radi transporta u ambulantu.
* **Protokol za izolaciju i karantin:** U momentu potvrde zaraze, sistem preko zajedničkih resursa identifikuje kuću i sve ukućane zaraženog lica. Svim ukućanima se trenutno prekida regularni algoritam kretanja i nalaže se hitan povratak kući najkraćim putem, gdje ostaju u režimu izolacije.

### 3. Dinamičko Upravljanje Kapacitetima i Analitika Podataka
* **Monitor kapaciteta zdravstvenog sistema:** Sistem neprekidno prati popunjenost četiri inicijalne ugovorene ambulante smještene u uglovima matrice. Podaci o slobodnim mjestima se ažuriraju u realnom vremenu prilikom svakog prijema i otpuštanja pacijenata.
* **Proširivost u kriznim situacijama:** Implementirana je poslovna logika koja nadziraču omogućava da u trenutku kada kapacitet bilo koje ambulante padne na nulu (nema slobodnih kreveta) kroz interfejs dinamički kreira i pozicionira novu ambulantu na slobodnim spoljašnjim ivicama matrice grada.
* **Statistička agregacija podataka:** Unutar posebnog analitičkog podsistema vrši se pozadinska obrada i grupisanje podataka o svim registrovanim slučajevima zaraze. Stanovnici se sortiraju prema tri ključna kriterijuma: starosna struktura (djeca, odrasli, stari), pol i trenutni zdravstveni status (aktivni, zaraženi, oporavljeni).
* **Strukturisani izvoz podataka (CSV Eksport):** Pored vizuelnog prikaza, aplikacija sadrži modul za perzistenciju koji prikupljene statističke izvještaje formatira i trajno zapisuje na disk u standardizovanom **CSV** formatu, omogućavajući dalju eksternu analizu podataka.

### 4. Reaktivno Nadgledanje i Perzistencija Stanja Sistema
* **Asinhroni FileWatcher podsistem:** Podaci o broju zaraženih i smještenih osoba paralelno se upisuju u dijeljeni fajl na disku, koji namjenski `FileWatcher` servis asinhrono nadgleda. Svaka modifikacija fajla automatski i u realnom vremenu osvježava brojače na glavnoj formi interfejsa.
* **Serijalizacija i "Freeze" simulacije:** Implementiran je mehanizam za potpunu serijalizaciju trenutnog stanja matrice grada u datoteku, čime je omogućeno privremeno zaustavljanje rada i naknadni nastavak (deserijalizacija) iz identične tačke.
* **Žurnalizacija i završni izvještaj:** Svi tehnički izuzeci se centralizovano bilježe preko `Logger` klase, dok se pri trajnom gašenju automatski generiše sumarni tekstualni izvještaj o trajanju i kreiranim objektima (`SIM-JavaKov-20-*.txt`).

---

## Pregled Grafičkog Interfejsa (GUI)

Aplikacija posjeduje bogat i interaktivan grafički interfejs izgrađen pomoću **JavaFX** biblioteke. Moduli prate cjelokupan životni ciklus simulacije:

### 1. Inicijalna konfiguracija i unos podataka
Primarna forma koja se prikazuje korisniku odmah po pokretanju aplikacije. Služi kao kontrolna tabla za definisanje parametara simulacije. Klikom na dugme „START" pokreće se pozadinski algoritam za popunjavanje kvadratne matrice grada i otvara se glavna forma sistema za nadzor.

<div align="center">
  <img src="assets/2.png" width="400" alt="Forma za unos podataka">
</div>

### 2. Glavni prozor sistema za nadzor
Centralni ekran simulacije koji se dinamički generiše na osnovu prethodno unesenih parametara. Sastoji se iz dva ključna segmenta:
* **Vizuelna matrica grada:** Prikazuje mrežu ulica, stambenih objekata, pozicije kontrolnih punktova i kretanje stanovnika u realnom vremenu. Stanovnici mijenjaju vizuelni status na osnovu zdravstvenog stanja (zaraženi/oporavljeni), a prikazano je i kretanje ambulantnih vozila.
* **Upravljački panel (Desna strana):** Sadrži tekstualnu konzolu koja u realnom vremenu ispisuje logove sistema (detekciju povišene temperature, generisanje alarma i rute vozila). Ispod konzole se nalaze interaktivna kontrolna dugmad za koordinaciju vozila, otvaranje dodatnih modula (ambulante, statistika) i upravljanje stanjem simulacije (zamrzavanje/serijalizacija).

<div align="center">
  <img src="assets/3.png" width="49%" alt="Glavni prikaz simulacije - Početak rada">
  <img src="assets/4.png" width="49%" alt="Glavni prikaz simulacije - Detekcija i alarmi">
</div>

### 3. Pregled stanja kapaciteta ambulanti
Poseban prozor koji nadziraču pruža jasan uvid u operativno stanje medicinskih ustanova. Prikazuje se trenutni broj zauzetih i slobodnih mjesta u svakoj od četiri ugaone ambulante. Ukoliko sistem signalizira da su kapaciteti popunjeni, na ovoj formi se aktivira opcija za kreiranje i postavljanje novih ambulantnih objekata na mapi.

<div align="center">
  <img src="assets/5.png" width="450" alt="Pregled stanja ambulanti">
</div>

### 4. Statistički podaci i analitika
Kontrolna tabla za praćenje epidemiološke situacije u gradu kroz vizuelne grafikone. Modul prikazuje odnos broja zaraženih i oporavljenih lica, distribuciju oboljelih po polovima, kao i analitiku po starosnim kategorijama stanovništva. Na dnu forme pozicionirano je dugme za automatsko generisanje i preuzimanje kompletnog izvještaja u CSV formatu.

<div align="center">
  <img src="assets/6.png" width="450" alt="Statistički podaci i grafikoni">
</div>

---

## 💻 Tehnologije i Alati

* **Jezik:** Java 17 (OpenJDK)
* **GUI Biblioteka:** JavaFX 17 (sa FXML strukturama za layout)
* **Arhitekturalni koncepti:** Višenitnost (`Thread`, `Runnable`), Sinhronizacija, File I/O, Serijalizacija i Deserijalizacija.
* **Logovanje:** Integrisana `Logger` klasa za robusnu obradu i žurnalizaciju izuzetaka u svim modulima.

---

## Konfiguracija VM argumenata u razvojnom okruženju (IDE)

### Preduslovi
* Instaliran **Java 17 JDK**.
* Preuzet **JavaFX SDK 17.0.19**.
  
### Konfiguracija VM argumenata u razvojnom okruženju (IDE)
Da bi JavaFX moduli bili ispravno učitani, unutar vašeg razvojnog okruženja (npr. IntelliJ IDEA, Eclipse ili VS Code) potrebno je u konfiguraciju pokretanja (Run Configuration / VM Options) dodati sljedeće VM argumente sa putanjom do vašeg lokalnog JavaFX SDK-a:

```json
"vmArgs": "--module-path /home/svetozar/Projects/JavaFX/javafx-sdk-17.0.19/lib --add-modules javafx.controls,javafx.fxml"
