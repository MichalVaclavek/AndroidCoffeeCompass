# Krok 9 – modernizace vstupů a dialogů

## Společný vzhled

- `app/src/main/res/values/form_styles.xml` definuje lokální Material 3
  téma formulářů, textová pole a volby, přepínače, chipy a dialogy.
  Používá schválenou paletu z `modern_colors.xml`.
- Vstupy mají obrys a zaoblení 12dp, základní text 16sp a výšku nejméně
  56dp. Fokus je oranžový, chybný stav červený s popisem pod polem.
  Zakázané stavy používají tlumené barvy.
- Zaškrtávací pole, volby a přepínač vlastních míst používají
  Material 3. Chipy mají zelenou tónovanou plochu a značku výběru;
  při nedostatku místa se přesunou na další řádek.
- Rozbalovací nabídky mají světlé zaoblené pozadí a řádky s minimem 48dp.
  Nabídky měst a vyhledávací pole v liště mají společné barvy popisků.
- Dialogy používají `MaterialAlertDialogBuilder` s tónovaným pozadím
  `modern_surface_high` a zaoblením 28dp. Kladné akce mají oranžové
  písmo, zrušení tlumené hnědé a potvrzení mazání/rušení červené.
  Zachovány jsou existující posluchače a význam akcí, včetně tří voleb při
  uložení a aktivaci místa.
- Výběr data a času zachovává nativní ovladače a původní 24hodinový režim,
  ale využívá společnou světlou paletu a zaoblené pozadí.

## Použití v aplikaci

- Přihlášení, registrace, odběry novinek a editor místa zobrazují chyby
  přímo v odpovídajícím `TextInputLayout`. Odesílání a pravidla validace
  zůstávají v existujících aktivitách a ViewModelech.
- V editoru místa se sjednotila pole názvu, polohy, adresy, typu místa,
  nabídky, cen a otevírací doby. Pole zachovávají existující ID, omezení
  délky, datové typy a adaptéry.
- Jednotná podoba se používá také pro offline volbu obrázků, odběry,
  výběr stavu místa a data platnosti, editaci komentáře autora,
  hodnocení a komentáře, správu fotografií, účet a potvrzení oprávnění.
  Vlastní obsahové dialogy lze posouvat při nedostatku místa.
- Přihlášení, registrace, editor místa a odběry využívají automatické
  zmenšení dostupné výšky při otevření klávesnice (`adjustResize`).
- Šálky hodnocení mají větší dotykovou plochu a popis jednotlivé volby.
  Compose konfigurace widgetu využívá stejnou barvu vybrané a nevybrané
  volby jako ostatní prvky.

V kroku 10 navazuje modernizace ploch obsahu, karet, seznamů a jejich rozestupů.
Uživatelova hodnota `modern_surface` zůstává zdrojem světlého pozadí.

## Ověření

Kontrolní příkaz:

```powershell
.\gradlew.bat assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

`ModernFormsXmlTest` ověřuje skutečné layouty, stav a rozměry textových
polí, volby, validaci v aktivitě přihlášení, větší písmo, zaoblené dialogy,
barvy akcí, obsluhu potvrzení a možnost otevřít systémové výběry data a času.
Testy dialogů používají lokální návrhovou aktivitu.

Před první aktualizací testovacího APK byla vytvořena a ověřena lokální
záloha dat debug aplikace v ignorovaném build adresáři. K instalacím se používá
`adb install -r` a k testům přímá ADB instrumentace.

## Kontrola uživatele

1. Přihlášení a registrace, neplatná a následně opravená hodnota, klávesnice.
2. Editor místa, povinná pole, rozbalení všech seznamů, výběr chipů,
   časová pole, posouvání při otevřené klávesnici.
3. Výběr měst a volba všech měst v odběrech, offline nastavení a widget.
4. Hodnocení a vlastní komentář, správa fotografií, potvrzovací dialogy
   a výběr stavu místa a data platnosti.
5. Zvětšené písmo a menší šířka displeje.

Po uživatelském ověření lze pokračovat krokem 10.

## Výsledky kontrol

- Úspěšné sestavení debug APK, testovacího APK a kompilace release Javy/Kotlinu.
- **20 jednotkových testů prošlo** (19 testů modelu komentářů a původní příklad).
- **20 instrumentovaných testů prošlo** na Motorola Edge 40 (Android 15):
  6 testů `ModernFormsXmlTest`, 3 testy `ModernActionsXmlTest`,
  10 testů `CommentsScreenTest` a 1 test `WidgetConfigurationScreenTest`.
- Lint: **0 chyb, 435 upozornění**. Kontrola whitespace prošla.
- Ručně zkontrolovány běžný, chybový, zakázaný a aktivní stav textových polí
  v XML katalogu na telefonu včetně psaní a posouvání s otevřenou klávesnicí.
  Posouzeno bylo také oříznutí posouvané plochy pod pevnou lištou katalogu.
- Finální debug sestavení je nainstalované se zachováním dat; hlavní
  aktivita se spustila a adresáře databází a preferencí jsou přítomné.

Podklady jsou v ignorovaném adresáři
`app/build/reports/modernization/step-09/` (`form-preview.png`,
`form-keyboard.png`, `form-scroll.png`, lint report).
Skutečné uživatelské operace vyžadující přihlášení či zápis na server jsou
určené k ruční kontrole uživatelem.

## Doladění po uživatelské kontrole

- Text potvrzovacích dialogů a položky výběru (například zdroj fotografie)
  mají 18sp, tlačítka dialogů 16sp. Velikosti jsou společně definovány
  v `dimens.xml`.
- Ikona přihlášeného uživatele používá původní světle zelenou `#8BC34A`.
- Komentáře, mapa a navigace na detailu místa používají stejný plný
  oranžový styl `CoffeeCompass.Button.Compact`.
- Tlačítka odhlášení a smazání profilu mají shodné okraje a svislé
  zarovnání. Na telefonu obě měla stejné horní i dolní souřadnice.
- Sestavení, lint (0 chyb, 435 upozornění), 20 jednotkových testů a
  všech 12 cílených instrumentovaných testů prošlo. Aktualizované APK
  bylo nainstalováno se zachováním dat.
