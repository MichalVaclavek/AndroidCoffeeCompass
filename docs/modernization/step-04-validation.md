# Krok 4: společné Compose téma a prvky

Datum: 14. 11. 2026. Rozsah: technické sjednocení současného vzhledu.
Uživatel pro tento krok zvolil sestavení a náhledy bez testování na telefonu.

## Změny

- `activity/ui/compose/CoffeeCompassTheme.kt`: společná světlá paleta a typografie.
  Barvy pocházejí ze stávajících resources. Velikosti písem se čtou jako SP,
  aby fungovalo i zvětšení písma v Compose náhledech a testech.
- `CoffeeCompassTopAppBar.kt`: sdílená hnědá lišta, návratová šipka, volitelný
  podtitulek a zkrácení dlouhých textů. Výška vychází z dosavadního tématu,
  s podtitulkem z existujícího rozměru 72 dp. Komponenta je určena pro
  `BaseActivity`, která již řeší odsazení od systémových lišt.
- `CoffeeCompassButton.kt`: hlavní a vedlejší tlačítko. Hlavní přebírá také
  zakázané barvy přímo z XML selectorů. Vedlejší zachovává šedé pozadí a hnědý
  text, včetně současné palety zakázaného stavu. Zakázaná tlačítka nemají akci
  ani vyvýšení. Dlouhé popisky mohou zalamovat.
- `CoffeeCompassSpacing.kt`: společné okraje, mezery a minimální výška ovládání.
- `values/dimens.xml`, `values/styles.xml`: XML a Compose sdílejí rozměry
  nadpisů lišty a tlačítek; nahrazení literálů zachovává stejné hodnoty.
- Nastavení widgetu i původní technický náhled používají společné prvky.
  Ukládání vzdálenosti, výsledky aktivity a volání poskytovatele widgetu
  zůstávají stejné jako v kroku 3.

## Náhledy v Android Studiu

Vybrat variantu `debug`, otevřít soubor a přepnout na Split nebo Design:

1. `app/src/debug/kotlin/cz/fungisoft/coffeecompass2/activity/ui/compose/CoffeeCompassComponentsPreview.kt`:
   hlavní a vedlejší tlačítka v povoleném i zakázaném stavu, dlouhé české
   popisky, dlouhý nadpis a podtitulek. Varianty 360 dp a 320 dp / písmo 150 %.
2. `app/src/debug/kotlin/cz/fungisoft/coffeecompass2/widgets/WidgetConfigurationPreview.kt`:
   celá pilotní obrazovka, 360 × 640 dp a 320 × 480 dp / písmo 150 %.
3. `ComposeSetupPreview.kt`: původní ověřovací náhled, nyní se společným tématem.

Ukázkové řetězce jsou pouze v debug resources. Náhledy nejsou dostupné
z navigace aplikace. Nový katalog nezavádí produkční obrazovku.

## Kontroly

Závěrečná sada příkazů:

```powershell
.\gradlew.bat assembleDebug :app:lintDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:compileReleaseKotlin :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

- Debug APK a debug instrumentované APK: sestaveny včetně nových náhledů a testů.
- Kotlin a Java pro release: kompilace prošla; podepsaná release distribuce se nevytvářela.
- Lint: **0 chyb, 589 upozornění**. Ve společných Compose komponentách
  ani jejich náhledech nezůstalo lint upozornění. Ostatní upozornění aplikace
  a deprecace Gradlu nejsou součástí této etapy.
- Existující JVM test: **1 test, 0 selhání, 0 chyb**. Je to původní příklad
  `2 + 2`, proto nejde o ověření funkcí aplikace.
- Porovnání položek stylů `Toolbar.TitleText`, `Toolbar.SubTitleText`
  a `CoffeeCompass.Button.Primary` proti HEAD po rozlišení `@dimen` odkazů:
  všechny původní hodnoty zachované.
- `git diff --check`: bez problémů s whitespace. Generovaná `.kotlin/`
  cache kompilátoru byla přidána do `.gitignore`.

Připraveny jsou tři nové instrumentované kontroly společných komponent:
ignorování dotyku u zakázaných tlačítek a vyvolání povolených akcí,
zalamování dlouhých českých popisků bez přetečení při písmu 150 % a dostupnost
návratové šipky při dlouhém nadpisu a podtitulku. Stávající regresní test pilotu
byl přepojen na společné téma.

Instrumentované testy se v tomto kroku pouze sestavují. Na přání uživatele
neproběhlo spuštění na telefonu. Ani kompilace náhledů nepotvrzuje jejich
vykreslený vzhled; vykreslení v Android Studiu a porovnání s XML zůstává
uživatelským kontrolním bodem. Konfigurace zachování instalace a dat po
instrumentovaných testech zůstává zapnutá.

## Kontrolní bod

V obou velikostech ověřit barvy, odsazení, zalomení dlouhých tlačítek,
zkrácení textu lišty a čitelnost zakázaných stavů. Nastavení widgetu má
vypadat jako po kroku 3. Krok 5 čeká na výslovné potvrzení uživatele.
