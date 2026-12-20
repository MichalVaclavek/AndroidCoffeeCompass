# Krok 3: nastavení widgetu v Kotlinu a Compose

Datum: 8. 11. 2026. Krok navazuje na uživatelem schválený krok 2.

## Implementace

- `WidgetConfigurationActivity.java` nahradila Kotlin aktivita stejného jména
  a balíčku v `app/src/main/kotlin/.../widgets/WidgetConfigurationActivity.kt`.
  Manifest i vstup z widgetu nadále odkazují na stejnou třídu.
- Aktivita stále dědí z `BaseActivity`, a proto zachovává systémové lišty.
- `WidgetConfigurationScreen.kt` obsahuje samostatné bezstavové rozhraní a lokální
  pilotní téma. Barvy, texty a hlavní okraje čte z existujících resources.
  Sdílené Compose téma a komponenty zůstávají náplní kroku 4.
- Obrazovka obsahuje hnědou lištu, béžové pozadí, čtyři rádiové volby a oranžové
  tlačítko Zavřít. Obsah lze posouvat; celé řádky voleb mají roli RadioButton
  a minimální dotykovou výšku 48 dp. Položky tvoří sémantickou skupinu voleb.
- Navigační šipka používá standardní `ArrowBack` z `material-icons-core`, verzované
  současným BOM. Jde o ekvivalent stávající šipky, s podporou RTL.
- Obsolete layout `settings_activity.xml` byl odstraněn. Nepoužívané, většinou
  zakomentované Java nastavení barev/průhlednosti se do pilotu nepřenáší.
  Samotný RemoteViews widget a jeho vzhled se nemění.
- Debug soubor `WidgetConfigurationPreview.kt` nabízí běžný náhled a náhled
  pro šířku 320 dp a písmo 150 %. Knihovny ani náhled nemění nastavení písma telefonu.

## Uložená nastavení a kompatibilita

Používá se původní Java `WidgetSettingsPreferenceHelper`, soubor
`sharedWidgetPrefs` a klíč `searchDistanceWidget`. Volba 200/500/1000/2000 m se
ukládá ihned přes původní `putSearchDistance()` a při vytvoření aktivity se znovu čte.
Tím se obnoví při návratu i po obnově aktivity/procesu; veškerý trvalý stav je
v preferencích, nikoli v ID grafického prvku.

`selectedDistanceRadioWidget` se nečte ani nepřepisuje. Historická hodnota
nezávisí na nových Compose prvcích a nemůže přebít skutečnou vzdálenost.
Dosavadní uložené vzdálenosti zůstávají zachované. Původní helper má výchozí
vzdálenost 1000 m, ale neplatné výchozí ID rádia `4`: pilot proto opravuje první
otevření, které nyní správně označí 1 km místo žádné volby.

Zavření tlačítkem nebo šipkou zachovává původní volání
`MainAppWidgetProvider.updateCoffeeSiteWidget(this, null, true)`, výsledek
`RESULT_OK` s prázdným Intentem a `finish()`. Větev provideru s `null` místy
nevykresluje nové výsledky ani sama nespouští nové vyhledávání; zachována je
její současná implementace. Systémové Zpět nadále používá běžné ukončení aktivity
s výsledkem `RESULT_CANCELED`; již zvolená vzdálenost přesto zůstává uložená.

## Testy

`WidgetConfigurationActivityTest` pokrývá:

1. První otevření s výchozí hodnotou 1000 m.
2. Načtení uložených 2000 m i při zastaralém/nesmyslném ID rádia.
3. Uložení každé ze čtyř voleb před zavřením, obnovení aktivity a nové otevření.
4. Potvrzení tlačítkem Zavřít a zachování vzdálenosti.
5. Potvrzení šipkou v horní liště.
6. Systémové Zpět: zachování hodnoty i původního výsledku CANCELLED.
7. Zachycení obrazovky pro vizuální kontrolu.

`WidgetConfigurationScreenTest` ověřuje dosažitelnost voleb a tlačítka Zavřít
v prostoru 320 × 400 dp s písmem 150 %. Velikost písma upravuje pouze v testované
Compose kompozici; systémové nastavení telefonu zůstává zachované.

Integrační testy před každým scénářem uloží původní přítomnost a hodnoty dvou
dotčených klíčů a v `@After` je obnoví. Ostatní preference nemažou.
Před ovládáním čekají na fokus okna, protože dokončená Compose kompozice
ještě nemusí znamenat dokončený přechod Android aktivity. Testovací okno používá
`FLAG_KEEP_SCREEN_ON`; nemění systémový čas zhasínání ani bezpečnostní nastavení.
Testy se spouštějí filtrovaně, nikoliv spolu s původním ukázkovým instrumentovaným
testem obsahujícím pevné release package ID.

## Výsledky ověření

Sestavení a statické kontroly prošly:

```powershell
.\gradlew.bat assembleDebug :app:lintDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:compileReleaseKotlin :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

| Kontrola | Výsledek |
| --- | --- |
| Debug APK | sestaveno úspěšně |
| Testovací APK | sestaveno úspěšně |
| Lint debug | 0 chyb, 614 varování |
| Unit testy | původní 1 ukázkový test prošel; skutečné regresní pokrytí pilotu je instrumentované |
| Kompilace release Kotlinu a Javy | úspěch; bez balení/podepisování release APK |
| `git diff --check` | bez chyb |

První kompilace instrumentovaných testů zachytila chybný import `onAllNodes`,
který je členem testovacího rozhraní, nikoli importovanou funkcí. Import byl
opraven a následná kompilace prošla. Výstraha Kotlinu pro cílení `@StringRes`
byla odstraněna explicitním cílem anotace.

### Telefon a běh testů

Motorola Edge 40, Android 15 / API 35, 1080 × 2400 px, hustota 400 dpi,
systémové písmo 100 %. Nastavení telefonu se neměnilo.

Předmigrační snímek byl po odemknutí uživatelem úspěšně pořízen z původní
XML aktivity. Jeho dočasný test byl následně odstraněn.
V prvním běhu pilotu prošlo 7 funkčních testů; snímek zachytil problém s čekáním
na fokus, který byl v testu opraven. Další běh přerušilo opětovné zamčení telefonu
během prvního stažení nástrojů Gradle UTP. Po novém odemknutí se nyní opakuje
finální filtrovaný běh:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=cz.fungisoft.coffeecompass2.widgets.WidgetConfigurationActivityTest,cz.fungisoft.coffeecompass2.widgets.WidgetConfigurationScreenTest' --offline --no-configuration-cache
```

Celá filtrovaná sada následně prošla: **8 testů, 0 chyb, 0 selhání, 0 vynechaných**.
Kopie výsledku je `app/build/reports/modernization/step-03/functional-tests.xml`.

Po porovnání snímků byl dorovnán běžný řez nadpisu a tlačítka, mezery písmen,
stín tlačítka a odsazení nadpisu v liště. Měření potvrdilo obsahový okraj 16 dp;
zdánlivé větší odsazení na prvním snímku vzniklo ještě probíhající animací okna.
Snímání nyní čeká i na zklidnění událostí platformy. Po těchto čistě vizuálních
úpravách znovu prošel build, lint, unit test i release kompilace a dvě cílené
UI kontroly (snímek a malý prostor s větším písmem): **2 testy, 0 selhání**.
Výstupy snímků jsou lokálně v `app/build/reports/modernization/step-03/`;
build artefakty mohou být odstraněny příkazem `clean`.

### Incident při automatickém úklidu testů Gradlu

Po běhu `connectedDebugAndroidTest` Gradle ve výchozí konfiguraci odinstaloval
debug aplikaci `cz.fungisoft.coffeecompass2.debug` včetně jejích místních dat.
Obnova dvou preferencí v `@After` proti následné odinstalaci celého balíčku
nechrání. Při vyzvedávání snímku se zjistila chybějící aplikace i soubory; po
opětovné instalaci nebyl přítomen ani původní soubor `sharedWidgetPrefs.xml`.
Před testy nebyla pořízena úplná lokální záloha dat debug aplikace. Uživatel byl
o chybě informován; tato skutečnost není považována za zachování jeho původních dat.

Debug aplikace byla znovu nainstalována. Do `gradle.properties` bylo přidáno
`android.injected.androidTest.leaveApksInstalledAfterRun=true`, které používá
i [projekt AndroidX](https://github.com/androidx/androidx/blob/androidx-main/gradle.properties).
Kontrola s tímto nastavením prošla: **2 cílené UI testy, 0 chyb/selhání**.
Po dokončení byl pomocí `pm path` ověřen nainstalovaný debug balíček a pomocí
`run-as` přítomnost nově vytvořeného `shared_prefs/sharedWidgetPrefs.xml`.
Snímky i metadata zůstaly na zařízení a byly úspěšně staženy. Toto ověření
potvrzuje opravu dalšího úklidu, nikoli obnovu dříve smazaných původních dat.

### Finální vizuální kontrola

Byly prohlédnuty původní a konečný snímek na stejném telefonu. Ověřena byla
paleta, výška lišty, nadpis, 16dp okraj, rozložení voleb a tlačítka i označení
výchozího 1 km. Snímání po zklidnění animace odstranilo zdánlivý vodorovný posun.
Metadata obsahové oblasti potvrzují hustotu 2,5 a okraj 40 px = 16 dp.

Lokální artefakty:

- `app/build/reports/modernization/step-03/widget-settings-before.png`
- `app/build/reports/modernization/step-03/widget-settings-compose.png`
- `app/build/reports/modernization/step-03/widget-settings-layout.txt`
- `app/build/reports/modernization/step-03/functional-tests.xml` (celá sada 8 testů)
- `app/build/reports/modernization/step-03/final-ui-tests.xml` (2 konečné UI kontroly)

Krok 3 je implementován a ověřen, čeká na uživatelské posouzení. Debug aplikace
je na telefonu nainstalovaná; původní místní data debug varianty nebyla obnovena.

## Kontrolní bod pro uživatele

Otevřít nastavení ozubeným kolečkem ve widgetu, porovnat vzhled s původní verzí,
vyzkoušet všechny vzdálenosti a znovu otevřít nastavení. Ověřit Zavřít, šipku
v liště a systémové Zpět. U první instalace má být označená hodnota 1 km.
Zvětšit písmo a ověřit posouvání i dosažitelnost akcí. Pokud automatická
odinstalace odstranila i instanci debug widgetu z plochy, je potřeba jej znovu přidat.
Krok 4 začne až po potvrzení.
