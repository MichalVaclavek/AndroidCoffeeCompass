# Krok 7: kontrola návrhu vzhledu

Rozsah je návrhový katalog pro posouzení před zavedením do běžných obrazovek.
Konkrétní vizuální pravidla a rozhodnutí jsou v `step-07-design-proposal.md`.

## Oddělení od produkce

- Nová aktivita, téma, barvy, selectory, styly, layouty, texty a Compose
  komponenty jsou pouze v `app/src/debug`.
- `git diff --name-only -- app/src/main app/build.gradle gradle.properties`
  neobsahuje změny. Globální produkční téma a běžné obrazovky se nepřepojují.
- Katalog nemá ikonu v launcheru ani odkaz v navigaci aplikace. Otevírá se
  explicitně z Android Studia nebo přes ADB. Je dostupný pouze v debug APK.
- Používají se již přítomné knihovny: XML Material Components 1.11.0 a Compose
  Material3 z existujícího BOM. Závislosti se neaktualizují.

## Sestavení a vizuální kontrola

```powershell
.\gradlew.bat assembleDebug :app:lintDebug :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

Výsledky finální kontroly:

- **BUILD SUCCESSFUL**: debug APK, kontrola lint a kompilace release Javy/Kotlinu.
- **Lint: 0 chyb, 582 upozornění.** Návrhový katalog nemá lint upozornění.
- Release sloučený manifest neobsahuje `DesignProposalActivity` a release
  seznam resources neobsahuje nové názvy `proposal_`.
- Produkční soubory `app/src/main`, build konfigurace a `gradle.properties`
  odpovídají HEAD. `git diff --check` nehlásí chyby whitespace.
- Na telefonu **Motorola Edge 40, Android 15 / API 35, font scale 1.0** byly
  otevřeny a prohlédnuty obě stránky katalogu v XML i Compose. Sjednoceny byly
  zejména obrysy a barvy vedlejší akce, zakázaná hlavní akce, formulářové
  popisky, chybový stav a plochý FAB.
- Čtyři konečné snímky jsou uložené v `docs/modernization/assets/step-07/`.
  Kopie a lint report jsou také v ignorovaném `app/build/reports/modernization/step-07/`.

Náhledy jsou definované pro XML i Compose, běžnou velikost 360 dp a úzkou
šířku 320 dp s písmem 150 %. Vykreslení na telefonu pokrývá obě stránky
katalogu a obě technologie při aktuálním nastavení telefonu; náhledy s 150%
písmem se mají posoudit také v Android Studiu.

Nové automatické testy se nepřidávají: mění se pouze reverzibilní debug
vzorník a dokumentace, nikoli obchodní logika. Dříve ověřené testy modelu
komentářů se v této návrhové etapě znovu nespouštějí.

## Data telefonu

Před aktualizací debug APK byla soukromá data aplikace uložena do
`app/build/reports/modernization/step-07/device-backup/debug-private-data.tar`.
Archiv byl ověřen pomocí `tar -tf`. Zůstává pouze lokálně v ignorovaném build
adresáři a nesmí se přidávat do Gitu ani zveřejňovat.

Debug APK se aktualizuje přes `adb install -r`, bez odinstalace a čištění dat.
Katalog nemá datový model aplikace, nepřipojuje účtové služby ani repository
a nevolá REST operace. Ukázková pole a přepínače mají pouze místní stav.
Po kontrole byla ověřena přítomnost adresářů `databases` a `shared_prefs`.
Katalog byl zavřen tlačítkem Zpět, aby dál nedržel displej rozsvícený.

## Uživatelský kontrolní bod

Posoudit světlou lištu, upravenou oranžovou, rozlišení hlavní/vedlejší/
destruktivní akce, tvary komponent, formulářové stavy a symetrické odsazení
karet. Návrhový katalog je podklad pro schválení; nepředstavuje dokončenou
modernizaci všech produkčních obrazovek. Krok 8 začne až po potvrzení návrhu.
