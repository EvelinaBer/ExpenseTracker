# Kokybės atributas: patikimumas

## Kodėl patikimumas

Sistema skaičiuoja naudotojo pinigus. Neteisingas balansas, procentas ar išsaugotas klaidingas įrašas suklaidintų naudotoją. Todėl I etape pasirinktas atributas – **patikimumas**: skaičiavimai visada teisingi, netinkami duomenys neišsaugomi, o pakeitus ar ištrynus įrašą rezultatai atsinaujina.

## Įgyvendinti sprendimai

| Sprendimas | Kur kode | Kaip padeda |
|---|---|---|
| Sumos saugomos ir skaičiuojamos centais (`long`) | `budget/MoneyConverter.java`, visi `...Cents` laukai | Nėra slankiojo kablelio klaidų (0,10 + 0,20 = 0,30 tiksliai) |
| Duomenų tikrinimas serveryje prieš išsaugant | `budget/RecordValidator.java`, `BudgetService.applyInput` | Neigiama, nulinė ar ne skaičiaus suma į DB nepatenka |
| Skaičiavimai atskirame modulyje be DB ir Spring | `budget/BudgetCalculator.java` | Kiekvieną taisyklę galima ištestuoti atskirai |
| Ataskaita kaskart perskaičiuojama iš DB | `BudgetService.getMonthReport` | Po redagavimo ar trynimo rezultatai visada aktualūs |
| Transakcijos | `@Transactional` ant `BudgetService` | Klaidos atveju pakeitimai atšaukiami |
| Griežtas režimas (III etapas) | `budget/BlockingOverspendingPolicy.java` | Organizacija gali uždrausti viršyti limitą |

## Sėkmės kriterijai (iš I etapo dokumento, 4 skyrius)

| Nr. | Kriterijus | Testas |
|---|---|---|
| 1 | Visi skaičiavimo ir tikrinimo testai praeina, testų ne mažiau kaip 10 | visas `mvn test` |
| 2 | Pajamos 1000 €, išlaidos 350 € → balansas 650 € | `ReliabilityCriteriaTest.criterion2_...` |
| 3 | Limitas 200 €, išlaidos 220 € → 110 %, viršyta 20 € | `ReliabilityCriteriaTest.criterion3_...` |
| 4 | Neigiama ar nulinė suma neišsaugoma | `ReliabilityCriteriaTest.criterion4_...` |
| 5 | Pakeitus ar ištrynus įrašą skaičiavimai atnaujinami | `ReliabilityCriteriaTest.criterion5_...` |
| papild. | Centų sprendimas: 0,10 + 0,20 = 0,30 €; 100 × 0,01 = 1,00 € | `ReliabilityCriteriaTest.centsDecision_...` |

## Kaip pakartoti bandymą

**Aplinka:** Java 21, Maven 3.9+ (arba IntelliJ IDEA). Testai naudoja H2 duomenų bazę atmintyje, todėl nereikia nei Docker, nei PostgreSQL. Kiekvienas testas pradeda nuo švarių duomenų, o po testo pakeitimai atšaukiami (`@Transactional`).

**Tik patikimumo kriterijai:**
```bash
mvn test -Dtest=ReliabilityCriteriaTest
```

**Visi testai (1 kriterijus):**
```bash
mvn test
```

**IntelliJ IDEA:** dešiniu pelės mygtuku ant `src/test/java` → *Run 'All Tests'*, arba atidaryti `ReliabilityCriteriaTest` ir spausti žalią ▶.

## Faktinis rezultatas

Bandymo data: **[įrašyti]** · Aplinka: **[pvz., Windows 11, Java 21, IntelliJ IDEA]**

| Kriterijus | Tikslas | Faktinis rezultatas | Pasiekta? |
|---|---|---|---|
| 1 | ≥ 10 testų, visi praeina | **[įrašyti, pvz., 55 testai, 0 nepavykusių]** | [taip / ne] |
| 2 | balansas 650 € | **[įrašyti]** | [taip / ne] |
| 3 | 110 %, viršyta 20 € | **[įrašyti]** | [taip / ne] |
| 4 | įrašas neišsaugomas | **[įrašyti]** | [taip / ne] |
| 5 | skaičiavimai atsinaujina | **[įrašyti]** | [taip / ne] |

Testų išvestis: `docs/test-rezultatai.txt` **[įkelti po paleidimo]**
