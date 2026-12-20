# Krok 6: Compose vykreslení komentářů

Datum: 13. 12. 2026. Uživatel potvrdil krok 5 včetně obou následných oprav.

## Implementace

- `CommentsScreen.kt` vykresluje společný `CommentsUiState`. Používá
  `CoffeeCompassTheme`, společnou horní lištu, LazyColumn, bílé řádky přes
  celou šířku, dosavadní ikony a pět obrázků šálků hodnocení. Kruhová oranžová
  akce přidání zachovává vzhled původního FAB.
- `CommentsComposeContent.kt` propojuje Java aktivitu s Compose. Pozorování
  LiveData sleduje životní cyklus aktivity a odpojuje se při zániku obrazovky.
  Nová závislost pro adaptéry LiveData ani jiné nové knihovny nebyly potřeba.
- `CommentsListActivity` nadále připojuje účtovou službu a otevírá stejné XML
  dialogy pro editaci/hodnocení a potvrzení smazání. Stejné události a ID
  komentářů předává ViewModelu. RecyclerView adaptér a dva již nepoužívané
  layouty seznamu byly odstraněny.
- ViewModel, repository, REST operace a pravidla vlastnictví z kroku 5 se
  nemění. Offline režim je pouze pro čtení, host má online akci přidání
  s původním vysvětlením nutnosti přihlášení. Během operace jsou akce zakázané.

## Podoba a stavy

Zachována je světlá paleta, bílá plocha řádků, 12dp vnitřní odsazení, 8dp
mezery mezi řádky, 48dp ovládání úprav a dosavadní černá/červená ikona.
Autor a datum používají 14sp písmo, text komentáře 16sp, šálky 18dp.
U vlastního komentáře je jako dosud jméno vizuálně vynechané a datum tučné.
Hodnocení má navíc jednu srozumitelnou popisku pro čtečku obrazovky.

Načítání a operace zobrazují indikátor průběhu. Prázdný stav používá dosavadní
text. Chyba načítání bez dat zůstává čitelná také přímo v seznamu, vedle původní
jednorázové zprávy. Při chybě obnovy zůstávají dříve načtené řádky viditelné.
LazyColumn nemá pruh rezervovaný pro scrollbar; řádky sahají na oba okraje.
Spodní odsazení dovolí posunout poslední řádek nad plovoucí akci přidání.

## Náhledy

Varianta `debug`, soubor
`app/src/debug/kotlin/cz/fungisoft/coffeecompass2/activity/ui/comments/CommentsPreview.kt`:

- běžný obsah s vlastním a cizím komentářem;
- 320dp šířka a 150% písmo s delším českým textem;
- načítání, prázdný seznam hosta, offline obsah a chyba načtení.

Texty a ukázková data jsou pouze pro debug náhledy. Do navigace se nic nepřidává.

## Ověření

Lokální kontrola:

```powershell
.\gradlew.bat assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

- Debug APK a instrumentované testovací APK se sestavily; prošla i kompilace
  Kotlinu a Javy pro release. Podepsaná release distribuce se nevytvářela.
- **20 JVM testů prošlo** (19 testů komentářů + původní příklad).
- **Lint: 0 chyb, 582 upozornění.** Nová Compose obrazovka, most, náhledy
  ani upravená aktivita nemají lint upozornění.
- `git diff --check`: bez chyb whitespace.

Na telefonu **Motorola Edge 40, Android 15 / API 35** prošlo **10 UI testů,
0 selhání**. Po vizuálním doladění a úpravě testovacího okna prošly znovu
**2 cílené kontroly akcí a šířky řádků, 0 selhání**. Testy byly spuštěny přímo
přes ADB instrumentaci s filtrem třídy/metod; žádný krok je neodinstalovává
ani nemaže data. APK byla aktualizována přes `adb install -r`.

```powershell
adb shell am instrument -w -e class cz.fungisoft.coffeecompass2.activity.ui.comments.CommentsScreenTest cz.fungisoft.coffeecompass2.debug.test/androidx.test.runner.AndroidJUnitRunner
```

Konečný klidový snímek s umělými komentáři byl prohlédnut: paleta, bílá plocha
až k oběma okrajům, šálky, černá/červená ikona, datum a kruhová akce přidání.
Snímek se pořizuje před klikáním, aby nezachycoval odezvu ikon na dotyk.
Testovací `ComponentActivity` má explicitní obálku se systémovými insets;
produkční obrazovka je nadále dostává od `BaseActivity`. Snímek není dokladem
průchodu skutečnými účtovými službami a XML dialogy — ty zůstávají v ručním
kontrolním bodě níže.

Lokální artefakty v ignorovaném build adresáři:

- `app/build/reports/modernization/step-06/ui-tests-result.txt`
- `app/build/reports/modernization/step-06/final-visual-tests-result.txt`
- `app/build/reports/modernization/step-06/comments-compose.png`
- `app/build/reports/modernization/step-06/lint-results-debug.txt`

Po testech byla ověřena přítomnost nainstalovaného debug balíčku i adresářů
`databases` a `shared_prefs`. Záloha zůstává uložená lokálně.

Nové `CommentsScreenTest` pokrývají hosta, vlastní/cizí komentáře, předání ID
akcím, offline režim, průběh operací, prázdný/chybový stav, aktualizaci řádků,
šířku řádku, posouvání dlouhých textů a životní cyklus pozorování Java–Compose.
Testy používají umělá data a nezapisují komentáře na server, do Room ani do
přihlašovacích preferencí.

Před testy na telefonu byla uložena a pomocí `tar -tf` ověřena místní záloha
debug dat v ignorovaném `app/build/reports/modernization/step-06/device-backup/`.
Soukromá záloha se nesmí přidávat do Gitu ani zveřejňovat. Přepínač
`android.injected.androidTest.leaveApksInstalledAfterRun=true` zůstává zapnutý.

## Kontrolní bod pro uživatele

1. Porovnat vzhled komentářů s ověřeným krokem 5: barvy, šálky, texty a oba okraje.
2. Ověřit hosta, přihlášeného vlastníka a offline režim; vlastní ikony nesmějí
   být dostupné u cizího komentáře.
3. Vytvořit, upravit a smazat vlastní komentář přes dosavadní dialogy.
   Vyzkoušet také zrušení dialogu a opětovné otevření.
4. Ověřit dočasný výpadek připojení a chybu načítání; indikátor nesmí zůstat
   běžet a existující komentáře se nemají ztratit.
5. Zvětšit písmo, projít dlouhý seznam až na konec a vrátit se šipkou i
   systémovým Zpět do detailu místa. Ověřit obnovu aktivity s otevřeným dialogem.

Před krokem 7, tedy návrhem modernějšího vzhledu, je potřeba potvrzení uživatele.
