# Výchozí vzhled a chování před migrací

Zapsáno 7. 11. 2026 z pracovního stavu na revizi `13bfc5f`.
Uživatel v tomto chatu potvrdil vzhled po předchozím sjednocení.
Následující hodnoty jsou ověřené ve zdrojích, nikoliv ze screenshotů zařízení.

## Vizuální reference pro první Compose obrazovky

| Role | Současná hodnota / zdroj |
| --- | --- |
| Pozadí obrazovky | `activityBackround`, `#EFDABA` |
| Horní lišta | `colorPrimary2`, `#804314`; bílý nadpis |
| Hlavní text a systémové lišty | `colorPrimaryDark`, `#3A1A00` |
| Akcent / hlavní akce | `colorAccent`, `#D55C00` |
| Zelená pro stavy a identitu aplikace | `colorPrimary`, `#628E38` |
| Běžný povrch karty | bílá; stavové karty mohou mít účelově jiné barvy |
| Písmo | systémové bezpatkové; velikosti v `sp` |
| Nadpis / podnadpis horní lišty | 20 / 14 sp |
| Běžná lišta / lišta s podnadpisem | `?attr/actionBarSize` / `toolbar_with_subtitle_height` (72 dp) |
| Hlavní tlačítko | oranžové, bílý text 14 sp, zaoblení 12 dp, minimální výška 48 dp |
| Vedlejší / destruktivní akce | šedý povrch, tmavě hnědý / oranžový obsah |
| Kompaktní tlačítka detailu | stejná paleta a zaoblení, minimum 64 dp, nejvýše dva řádky textu |
| Hlavní okraj obrazovky | `activity_horizontal_margin` a `activity_vertical_margin`, oba 16 dp |
| Ikonové akce | dotyková plocha nejméně 48 dp u sjednocených akcí |
| Hodnocení | existující šálky, včetně prázdné a vyplněné varianty |

Zdroje: `app/src/main/res/values/{colors,styles,dimens}.xml`,
`res/color/button_primary_*.xml`, `res/values-v35/styles.xml` a `BaseActivity.java`.
V Compose číst původní resources; nezavádět jejich nezávislé barevné kopie.
Speciální úvodní vyhledávací tlačítko a mapový obsah mají vlastní účelovou kompozici.

## Pilot: nastavení widgetu

- Aktivita: `widgets.WidgetConfigurationActivity`, layout: `settings_activity.xml`.
- Hnědá horní lišta s návratem, béžové pozadí, okraj 16 dp.
- Popis vzdálenosti 18 sp, čtyři přepínací volby 200 m / 500 m / 1 km / 2 km.
- Volba se ukládá ihned. Tlačítko Zavřít a návrat v liště obnovují widget,
  vracejí `RESULT_OK` a ukončují aktivitu.
- Původní preference: soubor `sharedWidgetPrefs`, klíč `searchDistanceWidget`
  s výchozí hodnotou 1000 m a `selectedDistanceRadioWidget` s uloženým XML view ID.
- `getSelectedDistanceRadio()` má nyní výchozí hodnotu `4`, která není ID jedné
  z voleb. Při prvním otevření proto nemusí být nic označeno, ačkoliv skutečná
  výchozí vzdálenost je 1000 m. V kroku 3 výběr odvozovat z uložené vzdálenosti;
  tuto opravu výslovně uvést při předání pilotu. Již uložené vzdálenosti zachovat.
- Obrazovka je součást mobilní aplikace; samotný RemoteViews widget není cílem
  prvního převodu na Compose.

Kontrola pilotu: každou vzdálenost vybrat, zavřít a znovu otevřít; obnovit aktivitu;
ověřit oba způsoby zavření, systémový návrat a aktualizaci widgetu. Zaznamenat
chování systémového návratu před a po převodu, bez jeho nepozorované změny.

## Matice vizuální a funkční kontroly

| Obrazovka | Ověřované prvky a stavy |
| --- | --- |
| Hlavní obrazovka | lišta, vyhledávací tlačítko, vzdálenosti, stav polohy, přidání místa |
| Výsledky hledání | karty, obrázek, názvy, vzdálenosti, načítání a prázdný seznam |
| Detail místa | nadpis/podnadpis, obrázky, údaje, šálky, tři akce a oprávnění úprav |
| Komentáře | autor/datum, šálky, dlouhý text, prázdný seznam, přidání/úprava/smazání |
| Dialog hodnocení/komentáře | výběr šálků, text, počítadlo, klávesnice, potvrzení/zrušení |
| Správa fotografií | lišta s podnadpisem, mřížka, přidání/smazání, probíhající operace |
| Přihlášení a registrace | formuláře, validace, hlavní tlačítka a odkazy |
| Profil | lišta, karta údajů, odhlášení a smazání účtu |
| Vytvoření/úprava místa | textová pole, rozbalovací seznamy, chipy, časy, fotografie a uložení |
| Moje místa | karty, akční ikony, stavy, místní změny a nahrávání |
| Odběr novinek | seznam měst, úpravy odběrů, vstup města a zrušení |
| Nové lokace | lišta, názvy, obrázky a karty výsledků |
| Offline režim | volba fotografií, stahování, průběh a chyba |
| Mapa / výběr polohy | hnědá lišta, návrat/potvrzení, mapový obsah a ovládání |
| O aplikaci | lišta, statistiky, text a odkazy |
| Nastavení widgetu | pilotní scénáře výše |

Operace mazání, změny odběrů, nahrávání a jiné zápisy ověřovat s testovacími
daty/účtem. Před zápisem zkontrolovat skutečné endpointy dané varianty;
nepředpokládat automaticky oddělený testovací server podle názvu debug buildu.

## Podmínky srovnání na zařízení

Použít stejný telefon/emulátor, verzi Androidu, rozměry a hustotu displeje,
jazyk, velikost písma, motiv systému a obdobná data před/po změně.
Porovnat běžné písmo a alespoň zvětšené písmo (např. 150 %), dlouhý název místa,
delší komentář a stav se zobrazenou klávesnicí. Ověřit systémové lišty,
čitelnost, ořezání textů a dostupnost akcí na užším displeji.

Snímky ukládat podle obrazovky a stavu, například `widget-settings-1000m-font100.png`
a `comments-populated-font150.png`. Evidovat zařízení/API a podmínky srovnání.
Do sdílených referencí nepřidávat osobní údaje nebo soukromé komentáře.

Při kroku 1 nebylo přes ADB připojeno zařízení. Screenshoty a funkční kontrola
na zařízení proto zatím nejsou provedené. Tento dokument a archiv resources
jsou zdrojová reference; nenahrazují vizuální ověření pilotu před jeho schválením.
