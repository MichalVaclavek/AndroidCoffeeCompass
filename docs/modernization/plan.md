# Postupná modernizace CoffeeCompass: Kotlin a Jetpack Compose

Plán vytvořen 7. 11. 2026. Výchozí revize: `13bfc5f` a aktuální lokální resources.
Rozsah: mobilní Android aplikace. Každý číslovaný krok končí samostatným
vyhodnocením a potvrzením uživatele před zahájením dalšího kroku.

## Dohodnutý postup

- Nejprve ověřit technologii při zachování uživatelem schváleného vzhledu.
- Kotlin zavádět vedle Javy, Compose vedle XML. Zachovat funkční navigaci mezi aktivitami.
- V počátečních krocích používat současné služby, Retrofit, Room a preference.
- Vzhled sdílet přes existující barvy, rozměry, řetězce a grafické resources.
- Novou vizuální podobu nejprve předložit ke schválení; zavádět ji po celých
  skupinách prvků napříč XML a Compose obrazovkami.
- Verze závislostí volit stabilní a kompatibilní s aktuálním buildem; změny
  nesouvisejících knihoven oddělit od migrace rozhraní.
- Po každém kroku uvést změny, výsledky kontrol, omezení a konkrétní scénář k vyzkoušení.
- Další obrazovky vybírat až podle zkušenosti s pilotem a komentáři.

## Implementační kroky

| Krok | Konkrétní změna | Podmínka dokončení a kontrola uživatele |
| --- | --- | --- |
| **1. Výchozí stav a kontroly** | Opravit blokující chybu lintu v `CarImageLoader` kompatibilním main-thread executorem. Zapsat výchozí vizuální pravidla, chování pilotu a kontrolní scénáře. Uchovat referenční debug APK a resources v ignorovaném build adresáři. | Debug build, lint a existující unit testy; uvést skutečné pokrytí a dostupnost zařízení. Uživatel schválí plán a pokračování. |
| **2. Kotlin a Compose v sestavení** | Zapnout vestavěný Kotlin v AGP 9, přidat kompatibilní Compose compiler plugin, Compose BOM, potřebné UI a testovací knihovny. Ověřit současnou Java annotation processing konfiguraci Room a ButterKnife. Přidat malý interní Compose náhled ověřující Kotlin i kompilátor. | Sestavení smíšeného Java/Kotlin projektu, lint, unit testy a sestavení instrumentovaných testů. Produkční obrazovky mají dosavadní implementaci. Uživatel ověří spuštění a Gradle sync v Android Studiu. |
| **3. Pilot: nastavení widgetu** | Převést `WidgetConfigurationActivity` na Kotlin a její obsah na Compose. Použít minimální lokální téma odpovídající současnému vzhledu. Zachovat `WidgetSettingsPreferenceHelper`, hodnoty 200/500/1000/2000 m a obnovení widgetu při zavření. Zajistit převod uloženého výběru i pro existující instalace; výběr neopírat o nové Compose view ID. | Ověřit uložení a obnovení všech vzdáleností, zachování výběru při obnově aktivity, návrat, zavření a aktualizaci widgetu. Doplnit smysluplné Compose instrumentované testy. Uživatel porovná s referencí při běžném a zvětšeném písmu. |
| **4. Společné Compose téma a prvky** | Z pilotu vyčlenit `CoffeeCompassTheme`, horní lištu, hlavní/vedlejší tlačítko a pravidla odsazení. Napojit je na současné resources. Přidat náhledy běžných i zakázaných stavů a delších českých textů. Pilot přepojit na tyto společné prvky. | Náhledy, UI testy pilotu a ruční porovnání XML/Compose vzhledu. Uživatel potvrdí konzistenci; jde o technické sjednocení před změnou designu. |
| **5. Komentáře: příprava stavu** | Oddělit vykreslování od načítání, oprávnění uživatele a operací s komentáři. Navázat na již existující ViewModel a služby; doplnit chybějící stav a rozhraní pro události. Současný RecyclerView zatím používá stejný stav. | Jednotkové testy skutečných přechodů stavů: načítání, data, prázdný seznam, chyba, přihlášený/odhlášený uživatel. Ručně ověřit vytvoření, úpravu a smazání vlastního komentáře. |
| **6. Komentáře: Compose obrazovka** | Nahradit RecyclerView a řádky komentářů Compose obrazovkou se společným tématem. Zachovat šálky, pravidla viditelnosti akcí, služby a stávající dialogy; dialogy lze dočasně otevírat z Compose. | UI testy stavů a akcí; ručně online/offline režim, aktualizace seznamu po operacích, delší texty, větší písmo a návrat z detailu. Uživatel potvrdí zachování funkcí a vzhledu. |
| **7. Návrh modernějšího vzhledu** | Připravit konkrétní návrh Material 3 pro lišty, tlačítka, vstupy, dialogy a karty. Zachovat rozpoznatelnou paletu CoffeeCompass. Zmapovat barevné role a ukázat ekvivalent XML i Compose. Výsledkem jsou náhledy/makety a přesná pravidla pro kroky 8–10. | Uživatel výslovně schválí konkrétní vizuální variantu před změnami produkčního vzhledu. Tmavý režim, dynamické barvy a změny navigace vyžadují samostatné rozhodnutí. |
| **8. Modernizace lišt a akcí** | Schválený vzhled zavést pro horní lišty, hlavní/vedlejší/destruktivní tlačítka, FAB a ikonové akce napříč všemi relevantními XML i Compose obrazovkami. Zachovat účel současných akcí. | Kontrola celé této skupiny v přihlášení, registraci, detailu, fotografiích, offline režimu, profilu, odběrech, mapách, nastavení a komentářích. Uživatel schválí jednu konzistentní skupinu. |
| **9. Modernizace vstupů a dialogů** | Schválený vzhled zavést pro textové vstupy, rozbalovací nabídky, chipy, přepínače, volby a dialogy. Sladit výchozí, vybraný, chybový a zakázaný stav. | Formuláře přihlášení/registrace a místa, komentáře, odběry, časová pole a potvrzovací dialogy; ověřit klávesnici, chyby validace, posouvání a větší písmo. |
| **10. Modernizace obsahu a celková kontrola** | Sladit karty, seznamy, typografickou hierarchii, prázdné/chybové/načítací stavy a rozestupy podle schváleného návrhu. Uzavřít rozdíly mezi XML a Compose. | Projít celou matici v `ui-baseline.md`, porovnat snímky za stejných podmínek a ověřit kritické funkce. Uživatel schválí výslednou etapu a určí další obrazovky k migraci. |

Kroky 1, 2–3, 4–6 a 7–10 rozpracovávají původní čtyři navržené fáze.
Při změně tématu je nutné ověřit i `values-v35/styles.xml` a systémové lišty
v `BaseActivity`; stejné jméno tématu má definici i pro Android 15+.

## Kontroly a hranice jednotlivých kroků

Z kořene projektu:

```powershell
.\gradlew.bat assembleDebug :app:lintDebug :app:testDebugUnitTest --no-configuration-cache
```

Přepínač `--no-configuration-cache` je pro reprodukovatelnost kontrol;
nemění nastavení projektu. V prostředí s naplněnou cache lze přidat `--offline`.
Po zavedení UI testů také sestavit `:app:assembleDebugAndroidTest` a při dostupném
zařízení spustit příslušné `:app:connectedDebugAndroidTest` testy.
V `gradle.properties` je nyní `android.injected.androidTest.leaveApksInstalledAfterRun=true`;
při testech na telefonu tento přepínač zachovat. Jinak Gradle po testech může
odinstalovat i cílovou debug aplikaci a odstranit její místní data (incident v kroku 3).

Úspěšné sestavení není důkaz vizuální nebo funkční shody. Kontroly na zařízení
a dosud neprovedené scénáře se evidují samostatně. Původní unit test ověřuje
jen `2 + 2 = 4`; původní instrumentovaný příklad má pevně zadané release package
ID, které neodpovídá debug variantě. Tyto příklady nejsou regresní pokrytí aplikace.

Po kontrole kroku 8 byly odstraněny nepoužívané zdroje, zastaralé varianty
pro nižší API a pomocné soubory mimo sestavení aplikace. Potřebné nové
zdroje, náhledy, testy a dokumentace byly přidány do Gitu. Lokální konfigurace
nástrojů, samostatné pracovní kopie a vygenerované výstupy vydání jsou
zahrnuty v `.gitignore`.

## Průběh

- **Krok 1:** implementován, ověřen a schválen uživatelem; výsledky viz `step-01-validation.md`.
- **Krok 2:** implementován, ověřen sestavením a schválen uživatelem včetně náhledu a běhu na telefonu; výsledky viz `step-02-validation.md`.
- **Krok 3:** implementován, ověřen sestavením, testy a snímky na telefonu; uživatel schválil pokračováním ke kroku 4. Incident s automatickou odinstalací debug aplikace i náprava testovací konfigurace jsou popsány v `step-03-validation.md`.
- **Krok 4:** implementován a schválen uživatelem včetně běhu debug widgetu na telefonu. Původně hlášený problém se týkal produkčního widgetu, nikoli potvrzeného debug pilotu. Výsledky a návod k náhledům viz `step-04-validation.md`.
- **Krok 5:** implementován, automaticky ověřen a schválen uživatelem včetně oprav české hlášky načítání a pravého okraje seznamu; viz `step-05-validation.md`.
- **Krok 6:** implementován, automaticky ověřen a schválen uživatelem; výsledky viz `step-06-validation.md`.
- **Krok 7:** schválen uživatelem včetně požadavku na doladění světlého pozadí. Návrhový odstín `#FFF8F3` byl upraven nejprve na `#FDF5ED`, při kontrole kroku 8 na `#FEF7F0`. Pravidla viz `step-07-design-proposal.md`, ověření viz `step-07-validation.md`.
- **Krok 8:** implementován a ověřen sestavením, 20 jednotkovými a 24 instrumentovanými testy. Uživatel ověřil vzhled i následná doladění a nastavil vlastní odstín pozadí. Před krokem 9 proběhl úklid projektových souborů. Viz `step-08-validation.md`.
- **Krok 9:** implementován a ověřen sestavením, 20 jednotkovými a 20 instrumentovanými testy. Po doladění velikosti dialogů, barev akcí a zarovnání tlačítek profilu uživatel vzhled schválil. Viz `step-09-validation.md`.
- **Krok 10:** implementováno sjednocení obsahu a tématu XML a Compose. Vyhodnocení viz `step-10-validation.md`; výslednou etapu potvrdí uživatel.

## Podklady

- [Doporučená postupná migrace Views na Compose](https://developer.android.com/develop/ui/compose/migrate/strategy)
- [Vestavěná podpora Kotlinu v AGP 9](https://developer.android.com/build/migrate-to-built-in-kotlin)
- [ContextCompat: kompatibilní main executor](https://developer.android.com/reference/androidx/core/content/ContextCompat#getMainExecutor(android.content.Context))
