# Krok 7: návrh modernějšího vzhledu CoffeeCompass

**Schváleno pro krok 8.** Na přání uživatele byla barva pozadí upravena z
`#FFF8F3` nejprve na `#FDF5ED` (přimíchání 10 % původní béžové
`#EFDABA`). Po kontrole kroku 8 uživatel požádal o odstín mezi oběma
variantami (`#FEF7F0`). Po vlastním vyzkoušení odstínů pak uživatel
nastavil `#FFF8F3`.
Krok 8 přesouvá schválenou paletu ze vzorníku do
`app/src/main/res/values/modern_colors.xml`, včetně `modern_surface` jako
jediného zdroje nového pozadí. Původní snímky níže dokumentují předloženou variantu.

Na hlavní obrazovce je zvláštní vyhledávací tlačítko ve tvaru zaobleného
čtverce s původním snímkem kávových zrn a oranžovým rámečkem.
Po další uživatelské kontrole byla tónovaná hlavní plocha
`modern_primary_container` ztmavena z `#FFDCC5` na `#F6CBAF`.

Stav: návrh k posouzení po uživatelském schválení kroku 6.

## Doporučená podoba

Navrhuji světlý Material 3 s teplým téměř bílým pozadím, tmavě hnědým textem,
oranžovou hlavní akcí a zelenými doplňkovými stavy. Barvy navazují na dnešní
CoffeeCompass; výrazná béžová a hnědá plocha ustoupí světlejším plochám.
Rozpoznatelnost zůstane v paletě, obsahu, existujících ikonách a šálcích hodnocení.

| Oblast | Navržená změna |
| --- | --- |
| Horní lišta | Světlá jako pozadí, hnědý titulek a ikony, výška 64 dp, případný podtitulek 14 sp. |
| Hlavní akce | Plné tmavší oranžové tlačítko, bílý text, zaoblení do kapsle, výška nejméně 48 dp. |
| Vedlejší akce | Průhledné tlačítko s hnědým obrysem a hnědým textem. |
| Méně významná akce | Textové tlačítko, například odkaz na detail nebo zrušení dialogu. |
| Mazání | Červený text/ikona a podle kontextu obrys; nesmí splývat s oranžovou akcí uložení. |
| FAB | 56 dp, zaoblený čtverec s rohy 16 dp, světlá oranžová plocha a tmavá ikona, bez stínu. |
| Vstupy | Jednotný obrys, rohy 12 dp, čitelný popisek a chybový text pod polem. |
| Dialogy | Teplá tónovaná plocha, rohy 28 dp, jasný nadpis a dvě významově rozlišené akce. |
| Karty | Bílá plocha, rohy 16 dp, jemný obrys, bez stínu. Z obou stran obrazovky stejný okraj 16 dp. |
| Typografie | Sans/Roboto; běžná velikost písmen v tlačítkách, čitelnější hierarchie a méně kurzívy. |

**Odsazení karet je záměrná změna oproti plným bílým řádkům z kroku 6.**
Má být symetrické na obou stranách a zavedené společně pro celou skupinu karet
a obsahových seznamů v kroku 10. Jednostranný pruh pro scrollbar se nevrací.

Varianta používá pevnou světlou paletu. Tmavý režim, dynamické barvy a změna
navigace vyžadují samostatné rozhodnutí podle původního plánu.

## Jak návrh posoudit

Srovnávací snímky z debug katalogu:

| | Compose | XML |
| --- | --- | --- |
| Lišta, akce a karta | [Náhled](assets/step-07/proposal-compose-actions.png) | [Náhled](assets/step-07/proposal-xml-actions.png) |
| Vstupy a dialog | [Náhled](assets/step-07/proposal-compose-forms.png) | [Náhled](assets/step-07/proposal-xml-forms.png) |

V Android Studiu zvolit variantu `debug` a otevřít
`app/src/debug/kotlin/cz/fungisoft/coffeecompass2/activity/ui/designproposal/ProposalPreviews.kt`.
Obsahuje XML i Compose varianty a Compose náhledy pro 320 dp / písmo 150 %.
XML je v náhledu skutečně nafouknuté přes `AndroidView`, nejde o napodobeninu XML
nakreslenou v Compose.

V telefonu lze otevřít samostatný debug katalog:

```powershell
adb shell am start --activity-clear-top -n cz.fungisoft.coffeecompass2.debug/cz.fungisoft.coffeecompass2.activity.ui.designproposal.DesignProposalActivity
```

Horní přepínače slouží pouze k porovnání technologií a skupin prvků. Tato
ukázková stránka není návrhem nové navigace běžné aplikace. Akce katalogu
neukládají data, nic nemažou a nevolají server. Dialog je ve vzorníku zobrazený
jako statická plocha; skutečný modalní dialog se zavede až v kroku 9.

## Barevné role a společný zdroj

Barvy jsou definované jednou v `app/src/debug/res/values/proposal_colors.xml`.
Používá je XML téma `Theme.CoffeeCompass.Proposal` i `ProposalTheme` pro Compose.
Před schválením zůstávají všechny návrhové resources pouze v `src/debug`.

| Role | Hodnota | XML atribut | Compose |
| --- | --- | --- | --- |
| Hlavní akce | `#A94700` | `colorPrimary` | `primary` |
| Text hlavní akce | `#FFFFFF` | `colorOnPrimary` | `onPrimary` |
| Tónovaná hlavní plocha | `#FFDCC5` | `colorPrimaryContainer` | `primaryContainer` |
| Text tónované hlavní plochy | `#351000` | `colorOnPrimaryContainer` | `onPrimaryContainer` |
| Doplňková zelená | `#52653B` | `colorSecondary` | `secondary` |
| Zelená plocha / text | `#D7E8BC` / `#122106` | `colorSecondaryContainer` / `colorOnSecondaryContainer` | `secondaryContainer` / `onSecondaryContainer` |
| Doplňková hnědá | `#7B5544` | `colorTertiary` | `tertiary` |
| Pozadí a lišta | `#FFF8F3` | `android:colorBackground`, `colorSurface` | `background`, `surface` |
| Karta | `#FFFFFF` | lokální `cardBackgroundColor` | `surfaceContainerLowest` |
| Dialog | `#EFDDCF` | lokální `cardBackgroundColor` / budoucí overlay dialogu | `surfaceContainerHigh` |
| Hlavní text | `#2C1A10` | `colorOnSurface` | `onSurface` |
| Vedlejší text | `#6B5346` | `colorOnSurfaceVariant` | `onSurfaceVariant` |
| Aktivní obrys | `#8C7466` | `colorOutline` | `outline` |
| Dekorativní obrys karty | `#DCC7BA` | `colorOutlineVariant` | `outlineVariant` |
| Chyba / destruktivní akce | `#BA1A1A` | `colorError` | `error` |
| Chybová plocha / text | `#FFDAD6` / `#410002` | `colorErrorContainer` / `colorOnErrorContainer` | `errorContainer` / `onErrorContainer` |
| Zakázaná hlavní akce | `#E6DDD8` / `#9F938C` | společné stavové selectory | explicitní disabled barvy |

Ostatní povrchové, inverzní a párové role jsou uvedené přímo v návrhových
resources a tématu. U staršího XML Material 1.11 se některé nové povrchové
role nastavují přímo na komponentě; nespoléhá se na jiné automatické výchozí
barvy knihovny. Vedlejší akce má explicitní obrys a text, aby se XML a Compose
lišily co nejméně. Totéž platí pro zakázanou hlavní akci.

### Čitelnost barev

Relativní kontrast byl vypočtený z navržených sRGB barev:

| Dvojice | Kontrast |
| --- | --- |
| Bílá na dosavadní oranžové `#D55C00` | 3,92 : 1 |
| Bílá na navržené oranžové `#A94700` | 5,85 : 1 |
| Hlavní hnědý text na pozadí | 15,82 : 1 |
| Vedlejší hnědý text na pozadí | 6,77 : 1 |
| Zelený text na bílé kartě | 6,40 : 1 |
| Červený text na bílé | 6,46 : 1 |

Ztmavení oranžové je tedy účelové: bílý text na hlavních tlačítkách je lépe
čitelný. Jako referenci pro běžný text používám hranici 4,5 : 1 z
[WCAG 2.2, kontrast textu](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html).
To není úplný audit přístupnosti aplikace; zakázané ovládání, fotografie,
mapové značky a další obrazovky mají vlastní kontext.

## Typografie, rozměry a stavy

| Použití | Navržené nastavení |
| --- | --- |
| Titulek lišty | 22 sp, regular, 28sp řádek; podtitulek 14/20 sp |
| Nadpis dialogu | 24/32 sp, regular |
| Titulek karty | 16/24 sp, medium |
| Hlavní text a vstup | 16/24 sp, regular |
| Metadata a pomocné texty | 14/20 sp, regular; bez výchozí kurzívy |
| Popisek tlačítka | 14/20 sp, medium, běžná velikost písmen, bez roztažených kapitálek |
| Okraj obrazovky / vnitřek karty | 16 dp / 16 dp |
| Běžná mezera / mezera sekcí | 8 dp / 24 dp |
| Akce a ikonové dotykové plochy | nejméně 48 dp; vlastní ikona typicky 24 dp |
| Textové pole | nejméně 56 dp + prostor pro pomocný/chybový text |
| Tlačítko / karta / vstup / dialog | kapsle / 16dp roh / 12dp roh / 28dp roh |

Velikosti písma jsou v SP, výšky ovládání jsou minima. Delší české popisky
se mohou zalomit a komponenta musí vyrůst; nepoužívat pevnou výšku pro text.
Titulek lišty může být zkrácený na jeden řádek. Plný text komentáře má zůstat
čitelný a posouvatelný. Šálky hodnocení se dál používají jako stávající obrázky.

- **Běžný stav:** paleta z tabulky; plná barva pouze pro hlavní akci.
- **Stisk a fokus:** výchozí Material 3 ripple a stavové vrstvy, u vstupu
  oranžový zesílený obrys. Funkce nesmí záviset na animaci.
- **Chyba:** červený obrys a srozumitelný český text pod polem. Barva sama
  nesmí být jediným vysvětlením chyby.
- **Zakázaný stav:** neaktivní sémantika i obsluha, tlumená plocha a text.
  U průhledných prvků vychází text z `onSurface` s 38% krytím, obrys s 12% krytím.
- **Načítání:** probíhající akci zablokovat; zachovat indikátor a dosavadní data.
  V kroku 10 se sjednotí také umístění těchto stavů napříč obrazovkami.
- **Mazání:** vždy zachovat existující potvrzení a pravidla vlastnictví/oprávnění.

## Ekvivalenty komponent pro implementaci

| Skupina | XML | Compose |
| --- | --- | --- |
| Horní lišta | `MaterialToolbar` | `TopAppBar` |
| Hlavní tlačítko | `MaterialButton` + `Widget.Material3.Button` | `Button` |
| Vedlejší tlačítko | Material3 `OutlinedButton` styl | `OutlinedButton` |
| Textová akce | Material3 `TextButton` styl | `TextButton` |
| FAB / ikonová akce | `FloatingActionButton` / `ImageButton` s 48dp cílem a tintem | `FloatingActionButton` / `IconButton` |
| Textové pole | `TextInputLayout` + `TextInputEditText`, outlined | `OutlinedTextField` |
| Rozbalovací vstup | outlined `TextInputLayout` + `MaterialAutoCompleteTextView` | `ExposedDropdownMenuBox` + outlined pole |
| Volba / přepínač | `MaterialCheckBox`, `MaterialRadioButton`, `MaterialSwitch` | `Checkbox`, `RadioButton`, `Switch` |
| Výběrový štítek | Material3 `Chip` styl | příslušný `FilterChip` / `InputChip` |
| Potvrzovací dialog | `MaterialAlertDialogBuilder` s Material3 overlay | `AlertDialog` |
| Karta / seznam | `MaterialCardView`, RecyclerView | `Card` / `LazyColumn` |

Demo dialogu ve vzorníku je karta stejného tvaru a barev, nikoli nová náhrada
produkčního dialogu. V kroku 9 se zachová jeho skutečná modalita a ovládání.
XML a Compose používají odlišné knihovny, proto nemusí být každý pixel či
animace identické; společné mají mít role, písmo, rozměry, tvary a význam stavů.

## Zavedení po celých skupinách

**Krok 8 — lišty a akce:** zavést návrhové tokeny se samostatnými názvy do
produkčních resources. Přepojit všechny relevantní lišty, hlavní/vedlejší/
destruktivní akce, FAB a ikonové ovladače v XML i Compose. Zachovat menu,
návratové akce a jejich podmínky. U komentářů jde také o ikony úprav/smazání,
u widgetu o nastavení. Obsah launcherového widgetu je oddělený typ rozhraní.

Nepřepínat v tomto kroku celou aplikaci na nové globální téma: změnilo by to
současně i vstupy a karty před jejich sjednocením. XML komponenty dostanou
nové téma/overlay jen ve svém kontextu, podobně jako debug `ContextThemeWrapper`.
Compose použije nové role uvnitř společných obalů lišt a akcí. Dosavadní
globální `colorAccent` se nenahradí hromadně bez rozlišení použití.

**Krok 9 — vstupy a dialogy:** sjednotit příslušné komponenty ve všech formulářích,
volbách a potvrzeních. Zachovat validace, klávesnici, předvyplnění a callbacky.
Ověřit běžný, chybový, zakázaný a fokusovaný stav a větší písmo.

**Krok 10 — obsah a celek:** zavést světlé pozadí, typografickou hierarchii,
karty se symetrickými okraji, seznamy a společné prázdné/chybové/načítací stavy.
Po dokončení skupin lze sjednotit globální XML a Compose téma a odstranit
dočasná přemostění. Ověřit i `values-v35`, systémové lišty a matici aktivit
z `ui-baseline.md`.

Jedna skupina se má dokončit napříč aplikací před začátkem další. Nové návrhové
komponenty v katalogu mají nyní rozsah pouze `debug`; běžné obrazovky používají
ověřený vzhled z kroků 1–6.

## Technický rozsah a kontrola

Návrh používá existující Compose Material3 a XML Material knihovny projektu,
bez aktualizace závislostí. Prototyp je ve `src/debug`, včetně manifestu, tématu,
barev, stylů, textů a layoutů. Produkční kód ani resources `src/main` se v tomto
kroku nemění. Kontroly a výsledky jsou v `step-07-validation.md`.

Podklady pro mapování komponent a rolí:
[Material 3 v Compose](https://developer.android.com/develop/ui/compose/designsystems/material3),
[barevné role Material Components pro XML](https://github.com/material-components/material-components-android/blob/master/docs/theming/Color.md).

## Co je potřeba schválit

Celkovou světlou paletu a světlejší lištu; tmavší oranžovou a hierarchii akcí;
tvary tlačítek/FAB, vstupů a dialogů; a symetricky odsazené karty s novou
typografií. Případné připomínky se nejprve zapracují do tohoto vzorníku.
Krok 8 začne až po výslovném schválení konkrétního návrhu.
