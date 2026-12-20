# Krok 8 – modernizace lišt a akcí

Uživatel schválil návrh z kroku 7 s požadavkem na o něco sytější pozadí.

## Společná paleta a komponenty

- Barvy návrhu jsou nyní v `app/src/main/res/values/modern_colors.xml`.
  Při doladění bylo použito pozadí `modern_surface` `#FEF7F0`
  (RGB 254, 247, 240), uprostřed mezi původním návrhem `#FFF8F3` a
  první úpravou `#FDF5ED`. Po vlastním vyzkoušení uživatel zvolil
  původní odstín `#FFF8F3`. Úpravou této jediné hodnoty se aktualizuje
  pozadí, které ji používá v XML i Compose.
- Horní lišty používají shodnou světlou plochu, tmavé písmo 22sp,
  výšku nejméně 64dp a kontrastní ikony. Stejná světlá plocha je použitá
  pro systémové lišty včetně vhodné barvy systémových ikon.
- Hlavní akce má oranžové pozadí a bílý text, vedlejší obrys s hnědým
  textem a destruktivní akce červený text/obrys. Tlačítka mají zaoblené
  konce, text v běžné velikosti písmen, nejméně 48dp na výšku a stavy
  pro zakázané akce. FAB používá rozměr 56dp, zaoblení 16dp a světlé
  broskvové pozadí. Po uživatelském doladění je společná barva
  `modern_primary_container` `#F6CBAF`. Samostatné ikonové akce mají
  nejméně 48dp dotykovou plochu.
- XML používá společné styly `CoffeeCompass.Toolbar`,
  `CoffeeCompass.Button.Primary`, odvozené styly vedlejších a ikonových
  akcí a `CoffeeCompass.Fab` v `values/styles.xml`. Compose používá
  společné komponenty `CoffeeCompassTopAppBar`,
  `CoffeeCompassPrimaryButton`, `CoffeeCompassSecondaryButton`,
  `CoffeeCompassFab` a `CoffeeCompassIconAction`. Návrhový katalog v debug
  variantě čte stejnou paletu.

## Rozsah obrazovek

Modernizované XML prvky zahrnují hlavní obrazovku (akce Vyhledat kávu,
přidání místa, horní nabídka), výsledky hledání, vlastní místa, detail
místa, zobrazení a správu fotografií, přidání/úpravu místa, obě mapy,
přihlášení, registraci, profil, odběry novinek, offline režim a informace
o aplikaci. Compose prvky jsou použité v komentářích a konfiguraci widgetu.
Zůstávají zachované existující události, navigace a pravidla dostupnosti akcí.
Ikony vyhledávání a přidání jsou nyní vektorové.

Na přání uživatele bylo původní výrazné tlačítko Vyhledat kávu na hlavní
obrazovce obnoveno jako zaoblený čtverec s oranžovým rámečkem a snímkem
`zrnka_480x480`. Průhledná černá vrstva má po uživatelském doladění
20% krytí v běžném stavu a 35% v zakázaném stavu; jemný stín pomáhá
čitelnosti bílého textu. Při stisku se vykreslí ripple efekt.
Hlavní obrazovka je dosud v XML. Při budoucí migraci na Compose lze využít
stejný obrázek, barvy a zaoblení.

V kroku 9 se sjednotí vstupy, formuláře a dialogy. Na použití nové základní
barvy pro obsah obrazovek a na modernizaci seznamů a karet navazuje krok 10.
Samotný widget na ploše telefonu i Android Auto mají své dosavadní rozhraní.

## Ověření

```powershell
.\gradlew.bat assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

- Úspěšné sestavení debug APK, testovacího APK a kompilace release Javy/Kotlinu.
- **20 jednotkových testů prošlo** (19 testů komentářů a původní příklad).
- Finální sestavení po výměně ikon i opakovaná kontrola lint prošly.
  **Lint: 0 chyb, 596 upozornění** (v kroku 7 bylo 582).
- `git diff --check` nehlásí chyby whitespace.

Na Motorola Edge 40 (Android 15 / API 35) prošlo celkem **24 instrumentovaných
testů**. Nový `ModernActionsXmlTest` (3 testy) ověřuje načtení 15 existujících
XML layoutů, styly horních lišt, barvy a zakázaný stav hlavní akce a tvar
hlavního tlačítka a FAB. Dále prošlo 10 testů `CommentsScreenTest`, 3 testy
`CoffeeCompassComponentsTest`, 7 testů `WidgetConfigurationActivityTest`
a 1 test `WidgetConfigurationScreenTest`.

Testy byly spuštěny přímo přes ADB instrumentaci. Finální debug APK byla
aktualizována přes `adb install -r` bez odinstalace a čištění dat; spuštění
hlavní aktivity prošlo. Místní databáze a adresář preferencí jsou přítomné.
Před první aktualizací byla vytvořena a ověřena místní záloha soukromých dat
v ignorovaném build adresáři.

Vizuální podklady v ignorovaném adresáři
`app/build/reports/modernization/step-08/`:

- `main.png` – finální hlavní obrazovka na telefonu.
- `widget-settings.png` – konfigurace widgetu.
- `comments-action-preview.png` – vykreslení komentářů v testovacím okně.

Testy pokrývají vykreslení vybraných obrazovek, dostupnost akcí, delší české
popisky, zvětšené písmo, navigaci a ukládání nastavení widgetu. Ověření
všech skutečných uživatelských operací a map na telefonu zbývá provést při
uživatelské kontrole.

## Kontrola uživatele

Prohlédnout lišty a akce při přechodu mezi hlavní obrazovkou, výsledky
hledání, detailem místa, komentáři a vlastními místy. Dále ověřit formuláře
účtu, profil, správu fotografií, zobrazení map a výběr lokality,
odběry, offline režim a konfiguraci widgetu. Vyzkoušet také viditelnost
zakázaných akcí a čitelnost popisků při zvětšeném písmu.

Po schválení této skupiny následuje krok 9.

## Opakované ověření po uživatelských připomínkách

- Debug sestavení, lint, testovací APK a všech 20 JVM testů prošlo.
- Lint hlásí 0 chyb a 594 upozornění.
- Všechny 3 testy `ModernActionsXmlTest` opět prošly na telefonu.
  Kontrola hlavní akce nyní ověřuje čtvercový rozměr, rámeček,
  zaoblení, fotografii a stavovou průhlednou vrstvu.
- Obě APK byly aktualizovány přes `adb install -r` se zachováním dat.
  Hlavní aktivita se spustila a adresáře databází a preferencí jsou přítomné.
- Na odemčeném telefonu byla vizuálně ověřena zaoblená fotografie s rámem,
  čitelný bílý popisek i nový odstín lišty. Snímek je uložený jako
  `app/build/reports/modernization/step-08/main-adjusted.png`.
- `git diff --check` prošel.

## Doladění odstínů tlačítek

- Fotografie je světlejší, protože krytí černé vrstvy kleslo ze 40 % na
  20 % v aktivním stavu a ze 70 % na 35 % v zakázaném stavu.
- Barva `modern_primary_container` se změnila na `#F6CBAF` pro všechny
  prvky používající tuto barevnou roli v XML i Compose.
- Debug sestavení, lint (0 chyb, 594 upozornění), 20 JVM testů a všechny
  3 cílené instrumentované testy prošly.
- Upravená aplikace je nainstalovaná a oba odstíny byly prohlédnuty na
  telefonu. Snímek je v `app/build/reports/modernization/step-08/main-tones.png`.
