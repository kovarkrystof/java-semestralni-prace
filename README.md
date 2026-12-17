# Semestrální práce – Programování v Javě

## Záchrana princezny na hradě (Game Design Document)

**Autoři:**
- Kryštof Kovář
- Štěpán Čížek
- Matěj Jan Středa
- Phung Tien Dat

---

## 1. Námět a cíl hry
- **Hlavní postava:** Mladý princ, který se vydává zachránit svou snoubenku uvězněnou na starém kamenném hradě.
- **Výchozí stav hráče:** Hra začíná na hradním nádvoří (`nadvori`). Princ má **100 životů** (maximum 100), **základní útočnou sílu 5** (beze zbraně) a **prázdný batoh** s kapacitou **5 předmětů**.
- **Cíl hry (Výhra):** Projít hradem, zapálit pochodeň pro sestup do temného žaláře, porazit kostlivého strážce, získat zlatý klíč, odemknout komnatu ve věži a promluvit s princeznou.
- **Prohra:** Princovy životy klesnou v souboji se strážcem na 0.

---

## 2. Mapa herního světa
Herní svět tvoří 6 propojených lokalit. Cesta na východ ze Vstupní haly do Komnaty ve věži je zamčená (vyžaduje zlatý klíč) a sestup ze Zbrojnice do Žaláře vyžaduje zapálenou pochodeň.

```text
                       [ 4. KNIHOVNA (knihovna) ]
                                   |
                            (volný průchod)
                                   |
[ 1. NÁDVOŘÍ ] --- [ 2. VSTUPNÍ HALA ] ===(zamčeno: klic)===> [ 6. KOMNATA VE VĚŽI ]
  (start)                  |                                       (cíl hry)
                    (volný průchod)
                           |
                    [ 3. ZBROJNICE ]
                           |
                (tma: zapálená pochoden)
                           |
                      [ 5. ŽALÁŘ ]
```

### Propojení lokalit
- **Nádvoří ↔ Vstupní hala:** `vychod` / `zapad` (volný průchod).
- **Vstupní hala ↔ Knihovna:** `sever` / `jih` (volný průchod).
- **Vstupní hala ↔ Zbrojnice:** `jih` / `sever` (volný průchod).
- **Zbrojnice ↔ Žalář:** `dolu` / `nahoru` (sestup vyžaduje zapálenou pochodeň v inventáři).
- **Vstupní hala ↔ Komnata ve věži:** `vychod` / `zapad` (dveře jsou zpočátku zamčené, odemykají se zlatým klíčem).

---

## 3. Lokality
Každá lokalita má své jednoznačné textové ID (bez diakritiky), název, popis, mapu východů, seznam předmětů a volitelně jedno NPC.

### 1. Nádvoří (`nadvori`) – startovní lokalita
- **Popis:** Otevřené kamenné nádvoří se starou studnou a otevřenou branou na východě.
- **Předměty:** Pochodeň (`pochoden`), Křesadlo (`kresadlo`).
- **NPC:** Starý vrátný (`vratny`).

### 2. Vstupní hala (`vstupni_hala`)
- **Popis:** Rozlehlá síň s kamennými sloupy. Na severu jsou dveře do knihovny, na jihu do zbrojnice a na východě těžké zamčené dveře do věže.
- **Předměty:** Žádné.
- **NPC:** Žádné.

### 3. Zbrojnice (`zbrojnice`)
- **Popis:** Místnost se stojany na zbraně a starými bednami. V rohu vedou kamenné schody dolů do naprosté tmy.
- **Předměty:** Rezavý meč (`mec`), Léčivý lektvar (`lektvar`).
- **NPC:** Žádné.

### 4. Knihovna (`knihovna`)
- **Popis:** Tichá místnost s regály plnými knih a pracovním stolem.
- **Předměty:** Starý svitek (`svitek`).
- **NPC:** Učenec (`ucenec`).

### 5. Žalář (`zalar`)
- **Popis:** Vlhká podzemní kobka osvětlená jen hráčovou pochodní. Na stole v rohu leží zlatý klíč.
- **Předměty:** Zlatý klíč (`klic`) – lze sebrat až po porážce strážce.
- **NPC:** Kostlivý strážce (`strazce`).

### 6. Komnata ve věži (`vez`) – cílová lokalita
- **Popis:** Světlá místnost na vrcholu hradní věže. Uprostřed stojí princezna.
- **Předměty:** Žádné.
- **NPC:** Princezna (`princezna`).

---

## 4. Předměty
Všechny příkazy pracují s krátkým ID předmětu bez diakritiky, aby bylo ovládání jednoznačné a odolné vůči překlepům.

| ID | Název | Výchozí lokalita | Funkce a použití | Spotřebuje se? |
| :--- | :--- | :--- | :--- | :--- |
| `pochoden` | Pochodeň | `nadvori` | Po zapálení křesadlem osvětluje cestu a umožňuje vstup do Žaláře. | Ne |
| `kresadlo` | Křesadlo | `nadvori` | Příkazem `pouzij kresadlo pochoden` zapálí pochodeň v inventáři. | Ne |
| `mec` | Rezavý meč *(po úpravě Naostřený meč)* | `zbrojnice` | Automaticky se používá v souboji (zvyšuje útok na **20**, po naostření u Učence na **35**). | Ne |
| `lektvar` | Léčivý lektvar | `zbrojnice` | Příkazem `pouzij lektvar` obnoví hráči **+50 HP** (maximálně do 100 HP). | Ano |
| `svitek` | Starý svitek | `knihovna` | Příkazem `prohledni svitek` vypíše nápovědu, že strážce v žaláři hlídá klíč a bojí se ostré oceli. | Ne |
| `klic` | Zlatý klíč | `zalar` | Příkazem `pouzij klic dvere` ve Vstupní hale odemkne Komnatu ve věži. | Ano |

---

## 5. Postavy (NPC)
Postavy se dělí na přátelské a nepřátelské. Rozhovor probíhá jednorázově příkazem `mluv <id>` bez vnořených podmenu – reakce NPC se automaticky řídí aktuálním stavem hry.

- **Starý vrátný (`vratny`) – `nadvori` (přátelské NPC)**
  - *Výchozí stav:* Vysvětlí, že princezna je zavřená ve věži, klíč hlídá strážce v žaláři a do podzemí nelze jít bez světla.
  - *Má-li hráč zapálenou pochodeň:* Popřeje mu hodně štěstí při sestupu do žaláře.
- **Učenec (`ucenec`) – `knihovna` (přátelské NPC)**
  - *Nemá-li hráč meč:* Poradí, že strážce v žaláři je silný a bez pořádné zbraně nemá princ šanci.
  - *Má-li hráč rezavý meč:* Automaticky meč během rozhovoru naostří (změní jeho útočnou sílu z 20 na 35 a název na *Naostřený meč*).
  - *Má-li hráč již naostřený meč:* Řekne, že meč je připraven k boji.
- **Kostlivý strážce (`strazce`) – `zalar` (nepřátelské NPC)**
  - *Parametry:* **40 životů**, **útočná síla 20**.
  - *Role:* Dokud je naživu, brání hráči sebrat `klic` ze stolu.
- **Princezna (`princezna`) – `vez` (přátelské NPC)**
  - *Role:* Příkaz `mluv princezna` osvobodí princeznu a okamžitě ukončí hru vítězstvím.

---

## 6. Herní mechaniky a ošetření okrajových stavů
- **Pohyb (`jdi <smer>`):** Přesune hráče do sousední lokality. Pokud směr neexistuje, dveře do věže jsou zamčené nebo hráč nemá zapálenou pochodeň při vstupu do Žaláře, hra vypíše důvod a pozice hráče se nezmění.
- **Správa inventáře (`vezmi <id>`, `poloz <id>`, `inventar`):**
  - Kapacita inventáře je **5 předmětů**.
  - Zlatý klíč v Žaláři nelze vzít, dokud žije Kostlivý strážce.
  - Zapálenou pochodeň nelze položit v temném Žaláři (hra hráče upozorní, že v temném žaláři ji nelze položit).
- **Používání předmětů (`pouzij ...`):**
  - `pouzij lektvar` – vyléčí +50 HP (max. 100 HP) a odstraní lektvar z inventáře.
  - `pouzij kresadlo pochoden` – má-li hráč oba předměty v inventáři, nastaví u pochodně stav `zapalena = true`.
  - `pouzij klic dvere` – je-li hráč ve Vstupní hale a má `klic`, odemkne Komnatu ve věži a klíč se spotřebuje.
- **Soubojový systém (`utok`):**
  - Lze použít pouze v místnosti s živým nepřátelským NPC (`strazce`).
  - V souboji se automaticky použije meč v inventáři (útok **20** s rezavým mečem, **35** s naostřeným mečem, jinak **5**).
  - Princ zaútočí jako první; pokud strážce přežije, okamžitě oplatí úder za **20 HP**. Hráč může mezi koly použít lektvar nebo ze žaláře ustoupit (`jdi nahoru`).

---

## 7. Technický návrh a splnění požadavků zadání
- **Objektový návrh (OOP a dědičnost):** Aplikace je rozdělena do samostatných balíčků a tříd podle principu jedné odpovědnosti: `Main` (konzolová smyčka a vstup/výstup), `logika.Hra` (zpracování příkazů a herní pravidla), `model.Hrac` (stav hráče a inventář), `model.Lokalita` (popis, východy, předměty a NPC), `model.Predmet` (vlastnosti a stav předmětu), abstraktní třída `model.Npc` s potomky `model.PratelskeNpc` a `model.Nepritel` (dědičnost a polymorfismus přes metodu `interaguj`) a `io.SpravceSouboru` (načítání a ukládání dat).
- **Kolekce a Stream API:** Pro správu dat v paměti slouží `HashMap<String, Lokalita>` a `ArrayList<Predmet>` chráněné navenek přes `Collections.unmodifiableMap` a `Collections.unmodifiableList`. Stream API a lambda výrazy jsou využity pro vyhledávání předmětů podle ID (`.stream().filter(...).findFirst()`), kontrolu zapálené pochodně (`.stream().anyMatch(...)`), formátování výpisů (`.stream().map(...).collect(Collectors.joining(...))`) a serializaci dynamického stavu při ukládání hry.
- **Práce se soubory a výjimky:** Výchozí definice světa jsou uloženy v CSV souborech oddělených středníkem (`lokality.csv`, `predmety.csv`, `npc.csv` ve složce `resources/`). Příkaz `uloz` zapíše do souboru `save.txt` dynamický stav (pozice hráče, HP, inventář, stav pochodně, odemčení věže, naostření meče, životy strážce, splnění úkolu u učence a polohu předmětů) a příkaz `nacti` jej obnoví. Všechny I/O operace a vstupy jsou ošetřeny bloky `try-catch` a `IllegalArgumentException`.
- **Automatizované testy (JUnit 5 + Maven):** Projekt je sestavitelný pomocí Mavenu (`pom.xml`). Sada JUnit 5 testů (`HracTest`, `LokalitaTest`, `HraMechanikyTest`, `PruchodHrouTest`) ověřuje logiku modelu (kapacitu inventáře, ořezání životů, útočnou sílu, práci s východy a předměty v lokalitách), herní mechaniky (zamčené dveře, tmu, léčení, naostření meče, souboj) i kompletní integrační průchod hrou od startu na Nádvoří až po vítězný rozhovor s princeznou.

---

## 8. Přehled příkazů a ukázka průchodu hrou

### Dostupné příkazy (zadávají se bez diakritiky)
- `jdi <smer>` – přesun do sousední lokality (`sever`, `jih`, `vychod`, `zapad`, `dolu`, `nahoru`)
- `prohledni` / `prohledni <id>` – vypíše popis aktuální lokality nebo detail konkrétního předmětu
- `vezmi <id>` / `poloz <id>` – sebere předmět z místnosti do batohu nebo jej odloží na zem
- `pouzij <id>` / `pouzij <id1> <cil>` – použije předmět (`pouzij lektvar`, `pouzij kresadlo pochoden`, `pouzij klic dvere`)
- `mluv <id>` – zahájí rozhovor s postavou v místnosti
- `utok` – zaútočí na nepřátelskou postavu v místnosti
- `inventar` – zobrazí nesené předměty, volnou kapacitu batohu a aktuální životy
- `uloz` / `nacti` – uloží aktuální stav hry do souboru nebo načte uloženou pozici
- `napoveda` / `konec` – vypíše seznam příkazů nebo ukončí hru

### Ukázka průchodu hrou
```text
Vitej ve hre Zachrana princezny na hrade!
Napis 'napoveda', pokud nevis, jake prikazy muzes pouzit.

--- NÁDVOŘÍ ---
Otevřené kamenné nádvoří se starou studnou a otevřenou branou na východě.
Vychody: vychod
Predmety: Pochodeň (pochoden) Křesadlo (kresadlo)
Postavy: Starý vrátný (vratny)

> mluv vratny
Starý vrátný: "Princi, princezna je zamcena ve vezi! Klic hlida strazce dole v zalari, ale bez svetla tam nechod."

> vezmi pochoden
Sebral jsi: Pochodeň

> vezmi kresadlo
Sebral jsi: Křesadlo

> pouzij kresadlo pochoden
Kresadlem jsi zapalil pochoden! Nyni osvetluje cestu.

> jdi vychod

--- VSTUPNÍ HALA ---
Rozlehlá síň s kamennými sloupy. Na severu jsou dveře do knihovny, na jihu do zbrojnice a na východě těžké zamčené dveře do věže.
Vychody: zapad, sever, jih, vychod
Predmety: zadne
Postavy: zadne

> jdi jih

--- ZBROJNICE ---
Místnost se stojany na zbraně a starými bednami. V rohu vedou kamenné schody dolů do naprosté tmy.
Vychody: sever, dolu
Predmety: Rezavý meč (mec) Léčivý lektvar (lektvar)
Postavy: zadne

> vezmi mec
Sebral jsi: Rezavý meč

> jdi dolu

--- ŽALÁŘ ---
Vlhká podzemní kobka osvětlená jen hráčovou pochodní. Na stole v rohu leží zlatý klíč.
Vychody: nahoru
Predmety: Zlatý klíč (klic)
Postavy: Kostlivý strážce (strazce)

> utok
Zautocil jsi na nepritele (Kostlivý strážce) za 20 poskozeni.
Kostlivý strážce prezil (zbyva mu 20 HP) a oplatil ti uder za 20 HP!
Tvoje zivoty: 80/100.

> utok
Zautocil jsi na nepritele (Kostlivý strážce) za 20 poskozeni.
Kostlivý strážce byl porazen! Cesta ke klici je volna.

> vezmi klic
Sebral jsi: Zlatý klíč
```