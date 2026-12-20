# Krok 2: Kotlin a Compose v sestavení

Datum: 7. 11. 2026. Krok navazuje na uživatelem schválený krok 1.

## Konfigurace

| Část | Nastavení |
| --- | --- |
| Android Gradle Plugin / Gradle | původní 9.0.0 / 9.1.0 |
| Kotlin | vestavěný v AGP, 2.2.10; `android.builtInKotlin=true` |
| Compose compiler plugin | `org.jetbrains.kotlin.plugin.compose`, 2.2.10 |
| Java / Kotlin JVM target | Java 17; vestavěný Kotlin přebírá `compileOptions.targetCompatibility` |
| Compose BOM | stabilní `2026.01.00`, pro aplikaci i instrumentované testy |
| Compose UI / Foundation / tooling / UI testy | BOM vybírá 1.10.1 |
| Compose Material 3 | BOM vybírá 1.4.0 |
| Activity Compose | 1.10.1, potřebná integrace pro následující pilot |
| compileSdk / targetSdk / minSdk | původní 36 / 36 / 24 |

Volba verze compiler pluginu odpovídá Kotlinu zabudovanému v současném AGP.
BOM je záměrně připnutý na stabilní sadu pro tuto konfiguraci. Aktuální řada
Compose 1.12 už vyžaduje compileSdk 37; taková širší aktualizace není součástí
tohoto kroku. Verze BOM neřídí verzi Kotlinu, compiler pluginu ani Activity Compose.

Konfigurace používá současný Groovy build a vestavěný Kotlin; nepřidává
`org.jetbrains.kotlin.android`, kapt ani KSP. Room a ButterKnife dál zpracovávají
existující Java třídy přes původní `annotationProcessor`. Při případném budoucím
převodu anotovaných tříd na Kotlin bude potřeba samostatně vyřešit jejich procesory.
Přepínač legacy Android DSL zůstává v této etapě na dosavadním nastavení.

## Interní náhled

Soubor:
`app/src/debug/kotlin/cz/fungisoft/coffeecompass2/activity/ui/compose/ComposeSetupPreview.kt`.

Obsahuje soukromou funkci `ComposeSetupPreview`, `@Composable`, `@Preview`,
Material 3 text a tlačítko na pozadí CoffeeCompass. Používá stávající `R.color`,
`R.dimen` a `R.string`, čímž kompilace ověřuje propojení Kotlinu s Android resources.
Náhled nemá vlastní aktivitu ani odkaz v navigaci, nepoužívá síť, databázi ani
uložená uživatelská data. Tlačítko slouží pouze k zobrazení komponenty.

Náhled, Preview anotace, tooling a hostitelská aktivita Compose UI testů jsou
v debug závislostech. Soubor ze `src/debug` se nekompiluje do release varianty.
Základní Compose knihovny jsou připravené pro produkční pilot v kroku 3.

## Ověření

Úspěšně dokončeno:

```powershell
.\gradlew.bat assembleDebug :app:lintDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest --no-configuration-cache
```

| Kontrola | Výsledek |
| --- | --- |
| `assembleDebug` | úspěch, APK v `app/build/outputs/apk/debug/app-debug.apk` |
| `:app:lintDebug` | úspěch, 0 chyb a 619 varování |
| `:app:testDebugUnitTest` | 1 ukázkový test prošel, 0 chyb/selhání |
| `:app:assembleDebugAndroidTest` | úspěch, APK v `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk` |
| `git diff --check` | bez chyb |

Celý příkaz skončil `BUILD SUCCESSFUL`; bylo provedeno všech 81 úloh.
`compileDebugKotlin` zkompiloval náhled, `compileDebugJavaWithJavac` znovu
vygeneroval a zkompiloval 6 ButterKnife `*_ViewBinding` tříd a 13 Room
`*_Impl` tříd (databáze a DAO). Tím se ověřila současná Java annotation processing
konfigurace bez zavedení kapt/KSP.

Inspekce `ComposeSetupPreviewKt.class` pomocí `javap` potvrdila class-file verzi 61
(JVM 17) a metodu `ComposeSetupPreview(androidx.compose.runtime.Composer, int)`.
Parametr `Composer` vzniká transformací Compose compileru, takže byl ověřen
skutečný překlad `@Composable`, nikoliv jen stažení knihoven.

Původní lint měl 601 varování, nynější sestava má 619. Varování zůstávají
technickým dluhem; nejsou skrytá baseline souborem ani vypnutím kontrol.

Sestavení instrumentovaných testů neznamená jejich spuštění na zařízení.
Existující unit test je pouze ukázkový test; skutečné UI testy pilotu přijdou v kroku 3.
V tomto kroku nebyly provedeny IDE sync, vykreslení náhledu v Android Studiu
ani funkční kontrola aplikace na telefonu.

### Vyřešené závislosti

Následně prošel i offline výpis `:app:dependencies --configuration debugRuntimeClasspath`.
Úplný strom je lokálně v `app/build/reports/modernization-step-02-dependencies.txt`.
Nové Compose závislosti způsobují také sjednocení některých tranzitivních AndroidX
verzí. Ve vyřešené konfiguraci byly ověřeny:

| Knihovna | Vyřešená verze |
| --- | --- |
| Kotlin stdlib | 2.2.10 |
| Activity Compose | 1.10.1 |
| AndroidX Core | 1.16.0 |
| Lifecycle runtime | 2.9.4 |

Přímé deklarace stávajících knihoven v `app/build.gradle` zůstaly zachované.
To však neznamená, že všechny jejich tranzitivní závislosti zůstaly na původní verzi;
proto je součástí kontrolního bodu i běžné spuštění aplikace uživatelem.

Debug APK má přibližně 22,9 MB oproti 13,6 MB v referenčním kroku 1,
protože obsahuje také Compose a vývojové nástroje. Toto není měření velikosti
minifikované release aplikace; debug tooling se do release závislostí nepřidává.

## Co zkontrolovat v Android Studiu

1. Spustit **Sync Project with Gradle Files** a ponechat build variantu `debug`.
2. Otevřít `ComposeSetupPreview.kt` a přepnout editor na **Split** nebo **Design**.
3. Použít **Build & Refresh**, pokud náhled není vykreslený. Má se zobrazit
   béžové pozadí, název aplikace a oranžové tlačítko Zavřít.
4. Spustit debug aplikaci běžným způsobem a ověřit dosavadní hlavní obrazovku
   a nastavení widgetu. Stále jde o původní XML implementace.

IDE sync, vykreslení náhledu a kontrolu na telefonu nelze zaměňovat
za úspěšnou kompilaci z příkazové řádky; jejich skutečný stav uvést při předání.

## Podklady

- [Vestavěný Kotlin v AGP 9](https://developer.android.com/build/migrate-to-built-in-kotlin)
- [Výchozí Kotlin 2.2.10 v AGP 9.0](https://developer.android.com/build/releases/agp-9-0-0-release-notes)
- [Compose compiler a závislosti](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler)

## Kontrolní bod

Krok 2 byl uživatelem schválen 8. 11. 2026, včetně vykreslení náhledu a běhu
na telefonu. Krok 3 převádí nastavení widgetu
na Kotlin a Compose a je samostatnou změnou.
