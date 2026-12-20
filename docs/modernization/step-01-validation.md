# Krok 1: výchozí stav a ověření

Datum: 7. 11. 2026. Výchozí revize: `13bfc5f` a lokální resources.

## Změna

`auto/util/CarImageLoader.java` doručuje výsledek přes
`ContextCompat.getMainExecutor(carContext)` místo `carContext.getMainExecutor()`.
AndroidX poskytuje main-thread executor i na podporovaných Android API 24–27,
kde původní platformní metoda dostupná není. Zachová se doručení callbacku
na hlavní vlákno. Oprava se týká společného sestavení aplikace včetně Android Auto.

## Výsledky

Spuštěno úspěšně:

```powershell
.\gradlew.bat assembleDebug :app:lintDebug :app:testDebugUnitTest --no-configuration-cache --offline
```

| Kontrola | Výsledek |
| --- | --- |
| `assembleDebug` | úspěch, vytvořeno debug APK |
| `:app:lintDebug` | úspěch, 0 chyb a 601 varování; varování zůstávají jako samostatný technický dluh |
| `:app:testDebugUnitTest` | 1 ukázkový test prošel, 0 chyb/selhání |
| `git diff --check` | bez chyb |

Celý příkaz skončil `BUILD SUCCESSFUL`. Kompatibilitní oprava odstranila
poslední blokující chybu lintu. Závislosti a nastavení sestavení zůstávají
v tomto kroku na původních verzích; Kotlin a Compose se zapojí v kroku 2.

Zařízení: `adb devices -l` nevrátilo připojený telefon ani emulátor.
Instrumentované testy, screenshoty a funkční kontrola na zařízení neproběhly.
Existující unit test je pouze ukázkový aritmetický test a nepotvrzuje chování UI.

## Referenční výstupy

Kopie vytvořeného APK a archiv aktuálního adresáře `app/src/main/res` jsou v
`app/build/outputs/modernization/step-01-baseline/`:

| Soubor | SHA-256 |
| --- | --- |
| `app-debug.apk` | `A0D6D416D53455BFC7743A1F5238861F2B7F6A5187399C18280B3BC0B708C03F` |
| `resources.zip` | `8D66C85FB6BBEF8CBEEC87381EB441DB39A8503E53425970432CDBF69171B672` |

Jde o lokální ignorované build artefakty; příkaz `clean` je může odstranit.
Trvalá zdrojová reference je `ui-baseline.md` spolu s verzovaným zdrojovým kódem
a používanými lokálními resources uvedenými v plánu.

## Kontrolní bod

Krok 1 je implementován a ověřen; čeká na potvrzení uživatele. Dalším krokem je pouze
zapojení Kotlinu a Compose do sestavení (krok 2); pilotní obrazovka následuje
až v kroku 3 po dalším potvrzení.
