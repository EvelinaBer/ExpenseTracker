# ExpenseTracker – veikiantis prototipas (II užduotis)

Internetinė asmeninių finansų valdymo sistema. Naudotojas registruoja pajamas ir išlaidas,
nustato mėnesio išlaidų limitus kategorijoms, o sistema apskaičiuoja mėnesio balansą,
panaudotą limito dalį ir įspėja, kai limitas viršytas.

Šiame etape įgyvendintas **pagrindinis modulis – biudžeto skaičiavimas ir vertinimas** – bei
bazinis kelių klientų palaikymas (du iš anksto paruošti klientai).

---

## 1. Reikalingi įrankiai

| Įrankis | Versija | Pastaba |
|---|---|---|
| Java JDK | 21 | patikrinti: `java -version` |
| Apache Maven | 3.9 arba naujesnė | patikrinti: `mvn -v` |
| Git | bet kokia nauja | repozitorijai parsisiųsti |
| Naršyklė | bet kokia nauja | sąsajai atidaryti |

Kitos bibliotekos parsiunčiamos automatiškai per Maven (`pom.xml`):
Spring Boot 3.5.7 (Web, Thymeleaf, Data JPA), H2 duomenų bazė, JUnit 5.

## 2. Konfigūracija

Visa konfigūracija yra faile `src/main/resources/application.properties`:

- programa veikia prievadu **8080**;
- naudojama **H2 atmintyje veikianti** duomenų bazė – ji sukuriama paleidus programą ir
  išnyksta ją sustabdžius (kiekvieną kartą pradedama nuo tų pačių pavyzdinių duomenų);
- įjungta H2 konsolė: <http://localhost:8080/h2-console>
  (JDBC URL: `jdbc:h2:mem:expensetracker`, naudotojas: `sa`, slaptažodis tuščias).

API raktų ir papildomų nustatymų nereikia. Jei prievadas 8080 užimtas, jį galima pakeisti:
`mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`

## 3. Paleidimas (viena komanda)

```bash
git clone <repozitorijos-nuoroda>
cd expense-tracker
mvn spring-boot:run
```

Atidarykite naršyklėje: <http://localhost:8080>

## 4. Testų paleidimas

```bash
mvn test
```

Tikėtinas rezultatas: `Tests run: 25, Failures: 0, Errors: 0`.

## 5. Pavyzdiniai duomenys

Paleidus programą automatiškai sukuriami du klientai (`SampleDataLoader`).
Visi įrašai priskiriami **einamajam mėnesiui**, todėl demonstracija veikia bet kurią dieną.

| Klientas | Pajamos | Išlaidos | Limitai | Ką parodo suvestinė |
|---|---|---|---|---|
| **Ona Onaitė** (įrašų ID 1–3) | 1000 € atlyginimas | Maistas 50 € ir 120 € | Maistas 200 € | Balansas 830 €, maistas 85 %, likutis 30 € |
| **Petras Petraitis** (įrašų ID 4–6) | 1500 € atlyginimas | Maistas 80 €, transportas 65 € | Maistas 300 €, transportas 50 € | Balansas 1355 €, transporto limitas viršytas 15 € |

## 6. Demonstravimo žingsniai

1. **Pagrindinis scenarijus.** Atidarykite <http://localhost:8080>, pasirinkite *Ona Onaitė*.
   Matoma: pajamos 1000 €, išlaidos 170 €, balansas 830 €, maisto kategorija – 85 %, likutis 30 €.
2. **Limito viršijimas.** Formoje „Naujas įrašas“ pridėkite išlaidą: 50, šiandienos data, „Maistas“.
   Sistema perskaičiuoja: panaudota 110 %, rodomas įspėjimas „Viršytas kategorijos „Maistas“ limitas 20,00 €“.
3. **Klaidos atvejis.** Įveskite sumą `-20` ir spauskite „Išsaugoti“. Įrašas neišsaugomas,
   rodomas pranešimas „Suma turi būti didesnė už 0.“ Taip pat galima palikti tuščią kategoriją
   arba įvesti `abc`.
4. **Redagavimas ir šalinimas.** Paspauskite „Redaguoti“ prie įrašo, pakeiskite sumą – suvestinė
   atsinaujina. Paspauskite „Ištrinti“ – skaičiavimai vėl atnaujinami.
5. **Klientų duomenų atskyrimas.** Būdami Onos kontekste atidarykite
   <http://localhost:8080/records/2/edit> – matomas Onos įrašas. Paspauskite „Keisti klientą“,
   pasirinkite *Petras Petraitis* ir vėl atidarykite tą pačią nuorodą – sistema atsako
   „Įrašas nerastas šio kliento duomenyse.“ (HTTP 404). Petro suvestinėje Onos įrašų nėra.
6. **Testai.** Paleiskite `mvn test` ir parodykite, kad visi testai sėkmingi.

## 7. Sistemos struktūra

```
src/main/java/com/expensetracker/
├── budget/        ← PAGRINDINIS MODULIS (gryna Java, be Spring ir be DB)
│   ├── BudgetCalculator       mėnesio balansas, išlaidos pagal kategorijas, limitų vertinimas
│   ├── RecordValidator        duomenų tikrinimo taisyklės
│   ├── MoneyConverter         "12,50" → 1250 centų ir atgal
│   ├── MonthlySummary, CategoryBudgetStatus, LimitStatus   skaičiavimų rezultatai
│   └── InvalidDataException   klaida su naudotojui rodomu pranešimu
├── model/         ← duomenų objektai (JPA esybės): Client, FinancialRecord, BudgetLimit, Category, RecordType
├── repository/    ← duomenų saugojimas (Spring Data JPA); kiekviena užklausa filtruojama pagal clientId
├── service/       ← BudgetService: sujungia sąsają, pagrindinį modulį ir duomenų bazę
├── web/           ← BudgetController: HTML formos ir puslapiai, jokių skaičiavimų
└── config/        ← SampleDataLoader: pavyzdiniai duomenys
src/main/resources/templates/   ← Thymeleaf puslapiai
```

Užklausos kelias: **naršyklė → BudgetController → BudgetService → (RecordValidator / BudgetCalculator) ir repozitorijos → H2**.

Pagrindinis modulis (`budget` paketas) nežino nieko apie duomenų bazę ir internetinius puslapius –
jis gauna duomenis ir grąžina rezultatą. Dėl to jį lengva testuoti atskirai ir vėliau keisti sąsają
ar duomenų bazę nekeičiant skaičiavimų.

### Verslo taisyklės ir kur jos įgyvendintos

| Taisyklė (iš I dalies) | Kur |
|---|---|
| 1. Suma > 0, data nurodyta, kategorija pasirinkta; netinkami įrašai neišsaugomi | `RecordValidator.validateRecord`, `MoneyConverter.eurosToCents` |
| 2. Balansas = pajamos − išlaidos; jei įrašų nėra – 0 € | `BudgetCalculator.calculateMonthlySummary` |
| 3. Limitas viršytas / pasiektas / neviršytas, viršijimo suma | `BudgetCalculator.evaluateCategory` |
| 4. Panaudota % = išlaidos / limitas × 100; be limito – neskaičiuojama | `BudgetCalculator.evaluateCategory` |
| 5. Pakeitus ar pašalinus įrašą skaičiavimai atnaujinami | `BudgetService.getMonthReport` skaičiuoja iš naujo pagal esamus DB duomenis |

Visos sumos saugomos ir skaičiuojamos **centais** (`long`), kad neatsirastų apvalinimo klaidų.

### Klientų duomenų atskyrimas

- Kiekvienas `FinancialRecord` ir `BudgetLimit` turi privalomą ryšį su `Client` (stulpelis `client_id`, `NOT NULL`).
- Pasirinkto kliento ID saugomas serverio sesijoje – naršyklė jo tiesiogiai nekeičia.
- Kiekvienas `BudgetService` metodas gauna `clientId`, o repozitorijų užklausos visada filtruoja pagal jį
  (pvz., `findByIdAndClientId`). Kito kliento įrašas sistemai atrodo kaip neegzistuojantis –
  jo negalima nei perskaityti, nei pakeisti, nei ištrinti.
- Tai patikrinta automatiniais testais (`ClientIsolationTest`).

## 8. Automatiniai testai

| Testų klasė | Ką tikrina |
|---|---|
| `BudgetCalculatorTest` | įprastas atvejis (85 %), ribinis (100 %, pasiektas), viršijimas (110 %, +20 €), be limito, balansas 650 €, tuščias mėnuo |
| `RecordValidatorTest` | neigiama suma (−20 €), nulinė suma, trūksta datos ar kategorijos |
| `MoneyConverterTest` | sumų konvertavimas į centus ir netinkamas tekstas |
| `BudgetScenarioTest` | visas scenarijus per servisą ir DB: 830 € → +50 € → viršyta 20 €; netinkamas įrašas neišsaugomas; redagavimas ir šalinimas atnaujina skaičiavimus |
| `ClientIsolationTest` | klientas B negali perskaityti, pakeisti ar ištrinti kliento A įrašo; B suvestinėje nėra A duomenų |

## 9. Kas numatyta III etapui

Prisijungimas ir rolės (dabar klientas pasirenkamas sąraše), kokybės atributo (patikimumo) įrodymai,
klientui skirta konfigūracija, konteinerizuotas paleidimas. Kadangi visi serviso metodai jau gauna
`clientId`, prisijungimą bus galima pridėti pakeičiant tik tai, iš kur šis ID paimamas.
