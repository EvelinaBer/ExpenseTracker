# ExpenseTracker – galutinis SaaS sprendimas (III užduotis)

Internetinė asmeninių finansų valdymo sistema keliems klientams (organizacijoms, pvz., šeimoms).
Naudotojai registruoja pajamas ir išlaidas, nustato mėnesio limitus kategorijoms, o sistema
apskaičiuoja balansą, panaudotą limito dalį ir pagal **organizacijos nustatymus** įspėja arba
neleidžia viršyti limito.

- **Architektūros dokumentas:** [`docs/Architekturos-dokumentas.docx`](docs/Architekturos-dokumentas.docx)
- **Kokybės atributo (patikimumo) bandymas ir rezultatai:** [`docs/kokybes-atributas.md`](docs/kokybes-atributas.md)
- **I etapo projektavimo dokumentas:** [`ExpenseTracker.pdf`](ExpenseTracker.pdf)

---

## 1. Reikalingi įrankiai

| Įrankis | Versija | Kam reikia |
|---|---|---|
| Docker Desktop | 4.x (su Docker Compose v2) | sistemai paleisti konteineriuose |
| Java JDK | 21 | testams ir paleidimui be Docker |
| Apache Maven | 3.9+ (arba IntelliJ IDEA su įmontuotu Maven) | testams |
| Naršyklė | bet kokia nauja | sąsajai |

### Docker Desktop įdiegimas (Windows)

1. Parsisiųskite: <https://www.docker.com/products/docker-desktop/> → *Download for Windows*.
2. Paleiskite diegimo failą, palikite pažymėtą **Use WSL 2**. Diegimo programai paprašius, perkraukite kompiuterį.
3. Atidarykite **Docker Desktop** ir palaukite, kol apačioje kairėje bus parašyta **Engine running**.
4. Patikrinkite terminale (PowerShell): `docker --version` ir `docker compose version`.

## 2. Paleidimas konteineriuose (viena komanda)

**Paruošimas (vieną kartą):** įdiegtas ir paleistas Docker Desktop, parsisiųsta repozitorija.
Jei norite pakeisti numatytas reikšmes, nukopijuokite `.env.example` į `.env` ir jame pakeiskite reikšmes
(be `.env` naudojamos numatytosios).

```bash
docker compose up --build
```

Pirmą kartą paleidimas užtrunka kelias minutes (parsisiunčiami atvaizdai ir bibliotekos).
Kai konsolėje atsiras `Started ExpenseTrackerApplication`, atidarykite <http://localhost:8080>.

Sustabdyti: `Ctrl+C`. Ištrinti ir duomenų bazę (pradėti nuo pavyzdinių duomenų): `docker compose down -v`.

### Kaip konteineriai gauna konfigūraciją

`docker-compose.yml` paleidžia du konteinerius: **db** (PostgreSQL 16) ir **app** (ši programa).
Programa konfigūraciją gauna **tik iš aplinkos kintamųjų** – `application.properties` juos skaito per
`${KINTAMASIS:numatytoji_reikšmė}`:

| Aplinkos kintamasis | Kur naudojamas | Numatytoji reikšmė (be Docker) | Docker reikšmė |
|---|---|---|---|
| `DB_URL` | `spring.datasource.url` | H2 atmintyje | `jdbc:postgresql://db:5432/expensetracker` |
| `DB_USERNAME`, `DB_PASSWORD` | prisijungimas prie DB | `sa` / tuščias | iš `.env` (`POSTGRES_USER`, `POSTGRES_PASSWORD`) |
| `DDL_AUTO` | lentelių kūrimas | `create-drop` | `update` (duomenys išlieka) |
| `DEFAULT_WARNING_THRESHOLD` | naujų organizacijų įspėjimo riba, % | `80` | iš `.env` |
| `SERVER_PORT` | programos prievadas konteineryje | `8080` | `8080` |

Duomenų bazės turinį galima peržiūrėti:
```bash
docker compose exec db psql -U expense -d expensetracker -c "select id, client_id, type, amount_cents, category from financial_records;"
```

## 3. Paleidimas be Docker ir testai

```bash
mvn spring-boot:run     # paleidžia su H2 duomenų baze atmintyje
mvn test                # paleidžia visus automatinius testus
```
IntelliJ IDEA: žalias ▶ prie `ExpenseTrackerApplication`; testai – dešiniu pelės mygtuku ant
`src/test/java` → *Run 'All Tests'*.

## 4. Naudotojai ir pavyzdiniai duomenys

Paleidus sistemą `SampleDataLoader` sukuria dvi organizacijas. Įrašai priskiriami einamajam mėnesiui.

| Organizacija | Naudotojas / slaptažodis | Rolė | Duomenys |
|---|---|---|---|
| **Onaičių šeima** | `ona` / `ona123` | Savininkas (OWNER) | pajamos 1000 €, maistas 50 € + 120 €, maisto limitas 200 € → balansas 830 €, 85 % |
| | `jonas` / `jonas123` | Narys (MEMBER) | |
| **Petraičių šeima** | `petras` / `petras123` | Savininkas (OWNER) | pajamos 1500 €, maistas 80 €, transportas 65 €; limitai 300 € ir 50 € |
| | `ieva` / `ieva123` | Narys (MEMBER) | |

Abi organizacijos pradeda su vienodais nustatymais: įspėjimo riba **80 %**, griežtas režimas **išjungtas**.

### Rolės

| Veiksmas | Savininkas | Narys |
|---|---|---|
| Matyti suvestinę, pridėti ir redaguoti įrašus | ✓ | ✓ |
| Ištrinti įrašą | ✓ | ✗ (403) |
| Nustatyti limitą | ✓ | ✗ (403) |
| Keisti organizacijos nustatymus | ✓ | ✗ (403) |

Rolė tikrinama serveryje: `@PreAuthorize("hasRole('OWNER')")` metoduose `BudgetService.setBudgetLimit`,
`updateSettings`, `deleteRecord`. Tai galioja ir naršyklės sąsajai, ir API.

### Organizacijos nustatymai

| Nustatymas | Ką keičia |
|---|---|
| **Įspėjimo riba, %** | kai panaudota tiek ar daugiau limito procentų, kategorijos būsena tampa „Artėja prie limito“ (WARNING) |
| **Griežtas režimas** | išjungtas – limitą viršijanti išlaida išsaugoma ir rodomas įspėjimas; įjungtas – tokia išlaida atmetama (HTTP 409) |

## 5. Demonstravimo žingsniai

1. **Prisijungimas.** <http://localhost:8080> → `ona` / `ona123`. Matoma: balansas 830 €, maistas 85 % – „Artėja prie limito“ (riba 80 %).
2. **Naudotojo veiksmas su kliento nustatymu.** Nustatymuose įjunkite **griežtą režimą**. Pridėkite išlaidą 50 €, „Maistas“ →
   „Išlaida atmesta: kategorijos „Maistas“ limitas būtų viršytas 20,00 €“. Atsijunkite, prisijunkite `petras` / `petras123`,
   pridėkite 10 € „Transportas“ (limitas jau viršytas) – išlaida išsaugoma, nes Petraičių šeimos nustatymas nepakeistas.
3. **Klientų izoliacija.** Kaip `ona` atidarykite <http://localhost:8080/records/4/edit> (Petraičių įrašas) → „Įrašas nerastas šio kliento duomenyse.“
4. **Rolės.** Prisijunkite `jonas` / `jonas123`: limito ir nustatymų formų nėra; tiesioginė užklausa (žr. API) grąžina 403.
5. **Klaidos atvejis.** Suma `-20` → „Suma turi būti didesnė už 0.“, įrašas neišsaugomas.
6. **Testai.** `mvn test` – visi testai sėkmingi.

## 6. REST API

API adresu `/api/**` naudoja **HTTP Basic** autentifikaciją ir **neturi sesijos** (`SessionCreationPolicy.STATELESS`):
kiekviena užklausa atsineša prisijungimo duomenis, serveris iš DB nustato naudotojo organizaciją ir rolę,
o visus reikalingus duomenis paima iš duomenų bazės. Todėl užklausą gali aptarnauti bet kuris serverio procesas.

| Metodas ir adresas | Ką daro | Teisės |
|---|---|---|
| `GET /api/report?month=2026-12` | mėnesio suvestinė | visi |
| `GET /api/records/{id}` | vienas įrašas (kitos organizacijos – 404) | visi |
| `POST /api/records` | naujas įrašas (400 – netinkami duomenys, 409 – griežtas režimas) | visi |
| `PUT /api/records/{id}` | redaguoti įrašą | visi |
| `DELETE /api/records/{id}` | ištrinti įrašą | savininkas |
| `PUT /api/limits` | nustatyti limitą | savininkas |
| `GET /api/settings`, `PUT /api/settings` | organizacijos nustatymai | skaityti – visi, keisti – savininkas |

Pavyzdžiai (Windows PowerShell – rašykite `curl.exe`):
```bash
curl.exe -u ona:ona123 http://localhost:8080/api/report
curl.exe -u ona:ona123 http://localhost:8080/api/records/4
curl.exe -u jonas:jonas123 -X PUT http://localhost:8080/api/limits -H "Content-Type: application/json" -d "{\"category\":\"FOOD\",\"limit\":\"300\"}"
curl.exe -u ona:ona123 -X PUT http://localhost:8080/api/settings -H "Content-Type: application/json" -d "{\"warningThresholdPercent\":80,\"strictMode\":true}"
curl.exe -u ona:ona123 -X POST http://localhost:8080/api/records -H "Content-Type: application/json" -d "{\"type\":\"EXPENSE\",\"amount\":\"50\",\"date\":\"2026-12-08\",\"category\":\"FOOD\"}"
```
Tikėtini atsakymai: 200 su JSON; 404 (svetimas įrašas); 403 (narys); 200; 409 (griežtas režimas).

## 7. Sistemos struktūra

```
src/main/java/com/expensetracker/
├── budget/      PAGRINDINIS MODULIS (gryna Java, be Spring ir DB)
│   ├── BudgetCalculator           balansas, kategorijų būsenos, įspėjimo riba
│   ├── RecordValidator            duomenų ir nustatymų tikrinimas
│   ├── OverspendingPolicy         sąsaja: ką daryti, jei išlaida viršytų limitą (Strategy)
│   ├── WarnOnlyOverspendingPolicy / BlockingOverspendingPolicy   dvi strategijos
│   └── MoneyConverter, BudgetSettings, LimitStatus, ...
├── security/    prisijungimas: SecurityConfig, TenantUser, AppUserDetailsService
├── service/     BudgetService – organizacijos izoliacija, rolės, transakcijos
├── api/         REST API (JSON)
├── web/         HTML sąsaja (Thymeleaf)
├── repository/  Spring Data JPA; kiekviena užklausa filtruojama pagal clientId
├── model/       Client (su nustatymais), AppUser, Role, FinancialRecord, BudgetLimit
└── config/      SampleDataLoader
```

## 8. Automatiniai testai

| Testų klasė | Ką tikrina |
|---|---|
| `BudgetCalculatorTest` | 85 %, 100 %, 110 %, be limito, balansas 650 €, tuščias mėnuo, įspėjimo riba 80 % / 90 % |
| `OverspendingPolicyTest` | griežtas režimas atmeta viršijimą, leidžia lygiai pasiekti limitą; įspėjimo režimas leidžia |
| `RecordValidatorTest`, `MoneyConverterTest` | duomenų tikrinimas ir sumų konvertavimas |
| `BudgetScenarioTest` | II etapo scenarijus: 830 € → +50 € → viršyta 20 €, redagavimas, šalinimas |
| `ClientIsolationTest` | organizacija B negali skaityti, keisti ar trinti A įrašo |
| `RolesAndSettingsTest` | narys negali keisti limito ir nustatymų; A nustatymas keičia tik A rezultatą |
| `ApiSecurityTest` | API: 401 be prisijungimo, 404 svetimam įrašui, 403 nariui, 409 griežtame režime, jokios sesijos |
| `ReliabilityCriteriaTest` | kokybės atributo (patikimumo) kriterijai iš I etapo |
