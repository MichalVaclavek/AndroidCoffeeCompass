# Krok 10 – modernizace obsahu a celková kontrola

## Sjednocení vzhledu

- Pozadí aktivit i Compose obrazovek používá uživatelem zvolenou barvu
  `modern_surface` (`#FFF8F3`) z `res/values/modern_colors.xml`. Společné
  barevné role používá i varianta tématu pro Android 15+.
- Bílé karty mají obrys 1 dp, zaoblení 16 dp, vnitřní odsazení 16 dp a
  rozestup v seznamu 8 dp. Seznamy mají souměrné vodorovné okraje 16 dp.
  Pravidla jsou v `content_styles.xml`, `dimens.xml` a společné Compose kartě.
- Názvy položek používají 16sp středně silné písmo, hlavní text 16 sp,
  metadata 14 sp. Vzdálenost, stav a zvýraznění akcí používají společné
  barevné role. Šálky hodnocení a původní vyhledávací tlačítko zůstávají
  součástí identity aplikace.
- Karta vlastních lokací má samostatný řádek pěti akcí, aby všechny
  dotykové plochy zůstaly dostupné i na šířce 320 dp. Detail má posouvatelnou
  informační kartu, fotografiím poskytuje dostupný prostor a tři oranžové
  akce jsou pod obsahem. Komentáře používají stejnou bílou kartu a odsazení.
- Prázdné výsledky, probíhající vyhledávání a chyby mají čitelné texty
  a stavové barvy. Karty a okraje byly sladěny také v odběrech novinek,
  profilu, galerii a informacích o aplikaci. Offline volby lze posouvat.
- Schválené barvy FAB, ikony přihlášeného uživatele, fotografické vyhledávací
  tlačítko, zvětšená typografie dialogů a zarovnání akcí profilu jsou zachovány.

## Sestavení a automatické kontroly

```powershell
.\gradlew.bat assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

- Debug APK, APK instrumentovaných testů a kompilace release prošly.
- 20 jednotkových testů prošlo.
- Lint skončil s 0 chybami a 399 upozorněními ve finálním sestavení.
- Testy na zařízení se spouštějí přímo přes ADB po instalaci s `-r`, aby
  aktualizace zachovala místní data. Před instalací byla vytvořena místní
  nezahrnutá záloha soukromých dat debug verze.
- Na telefonu Motorola Edge 40 (Android 15) prošlo všech **37 instrumentovaných
  testů**: 4 `ModernContentXmlTest`, 5 `ModernActionsXmlTest`, 7
  `ModernFormsXmlTest`, 10 `CommentsScreenTest`, 3
  `CoffeeCompassComponentsTest`, 1 `WidgetConfigurationScreenTest` a
  7 `WidgetConfigurationActivityTest` včetně obnovy uložených vzdáleností.
  Nové testy obsahu ověřují také symetrii seznamů, společný vzhled karet,
  detail a dotykové cíle na šířce 320 dp při velikosti písma 150 %.
- Po závěrečném sjednocení popisku v profilu a úpravě posouvání celé stránky
  O aplikaci následovalo úspěšné sestavení a všech 17 cílených XML testů
  (5 testů obsahu, 5 testů akcí, 7 testů formulářů). Přibyl test posouvání
  stránky O aplikaci při zvětšeném písmu. Finální debug APK je na telefonu.

## Kontrola na skutečných obrazovkách

Referenční snímky před a po změně byly pořízeny na stejném telefonu
(1080 × 2400 px, 400 dpi, písmo 100 %, čeština). Snímky jsou pouze lokálně
v ignorovaném adresáři `app/build/reports/modernization/step-10/`.

| Obrazovka | Výsledek ruční a automatické kontroly |
| --- | --- |
| Hlavní obrazovka | Porovnáno s referencí; poloha, počty, vyhledávací fotografie, zelená ikona profilu a FAB se zobrazily. Vyhledávání otevřelo seznam. |
| Výsledky hledání | Skutečných deset výsledků, fotografie, dlouhé názvy, vzdálenosti, stejné okraje a otevření detailu. Prázdná a vyhledávací karta ověřeny v XML testu. |
| Detail místa | Skutečný detail včetně šálků, stavu, komentáře autora, akcí a přepnutí na fotografii. Posouvání při větším písmu ověřeno automaticky. |
| Komentáře | Otevření z detailu a prázdný stav na živých datech. Naplněný seznam, dlouhý text, chybový stav a akce ověřeny v Compose testech. |
| Dialog hodnocení/komentáře | Vstupy, typografie a akce ověřeny instrumentovanými testy. |
| Správa fotografií | Řádek galerie a jeho akce upraveny ve zdrojích; výběr zdroje fotografie ověřen skutečným dialogem. |
| Přihlášení a registrace | Ověřeno vykreslení XML a styly automatickými testy. |
| Profil | Skutečná karta údajů a vyrovnaná tlačítka. |
| Vytvoření/úprava místa | Skutečný formulář včetně chybového stavu názvu, nabídky, chipů a dialogu zdroje fotografie. |
| Moje místa | Skutečná data, pět dostupných akcí na každé kartě; dotykové cíle ověřeny i při větším písmu a užší obrazovce. |
| Odběr novinek | Skutečná aktivita s prázdným odběrem a akcí úpravy. |
| Nové lokace | Řádek, okraje a vzhled testovány přes XML; skutečná notifikace v době kontroly nebyla k dispozici. |
| Offline režim | Skutečná aktivita v počátečním stavu s volbou fotografie a akcí stahování. |
| Mapa / výběr polohy | Načtena skutečná mapa s akcemi návratu a potvrzení. |
| O aplikaci | Načteny statistiky, karta obsahu a odkazovaný text; ověřeno posunutí celé stránky až k závěrečnému odkazu a automatický test při větším písmu. |
| Nastavení widgetu | Sedm integračních testů aktivity, včetně zachování a obnovy volby a způsobů ukončení. |

Porovnání před/po je k dispozici pro hlavní obrazovku, výsledky a detail
(`main-*`, `results-*`, `detail-*`). Na skutečných datech zbývá uživatelská
kontrola vytvoření, aktualizace a smazání míst či komentářů, uploadu obrázků,
změn účtu a odběrů, aktivního stahování offline dat a zobrazení nové notifikace.
Při ruční prohlídce se potvrzující ani mazací akce nespouštěly. Samotný widget
na ploše launcheru a rozhraní Android Auto jsou mimo rozsah změn obsahu aktivit.
