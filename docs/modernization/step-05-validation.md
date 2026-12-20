# Krok 5: stav a operace komentářů

Datum: 15. 11. 2026. Krok 4 uživatel potvrdil včetně běhu debug widgetu.

## Výsledek implementace

`CommentsListActivity` nyní vykresluje stav z `CommentsViewModel`, předává
uživatelské akce a zajišťuje Android dialogy a připojení účtové služby.
ViewModel je získaný přes `ViewModelProvider`, takže obnova aktivity již
nevytváří nový model a neopakuje stejný požadavek na načtení komentářů.
Aktivita nedrží vybraný komentář ani nespouští REST operace seznamu.

`CommentsUiState` popisuje načítání, data, prázdný seznam a chybu; samostatně
probíhající načtení hodnocení, uložení, úpravu a smazání. Obsahuje také režim
offline a identitu uživatele pro rozhodování o oprávnění akcí. Seznam nemá
falešný komentář představující prázdný stav — text „Žádné komentáře k dispozici“
je až záležitostí vykreslení adaptéru.

`CommentsGateway` odděluje model od konkrétního zdroje dat. Produkční
`DefaultCommentsGateway` používá stávající REST volání a Room repository.
Offline zdroj v repository je samostatný pro konkrétní místo; online požadavek
má vlastní LiveData a chybu předává modelu, zatímco původní repository tuto
chybu ignorovala. Neaktivní zdroje a odpovědi nahrazených požadavků se neuplatní.

Mazání nyní vrací výsledek přes `CommentDeleteOperationListener` místo odkazu
na konkrétní aktivitu. Callback je držen do dokončení požadavku; neodkazuje
na obrazovku. Ostatní REST operace již potřebná rozhraní měly.

## Chování a zachování vzhledu

- RecyclerView, XML řádky, šálky hodnocení a oba dialogy zůstávají použité.
  Titulek „Komentáře“ byl přesunut do string resource.
- Online FAB zůstává viditelný i pro hosta a při klepnutí vysvětlí nutnost
  přihlášení. Během načítání nebo operace se zamezí opakovanému odeslání.
- Oprávnění úpravy a smazání stále vychází z přihlášeného uživatelského jména
  vlastníka komentáře. Offline režim je pouze pro čtení: FAB i akce úprav jsou
  skryté a model odmítne zápis, i kdyby dostal přímou událost.
- Selhání načtení hodnocení zachovává možnost otevřít dialog s hodnotou 0
  a zprávou o chybě, stejně jako původní obrazovka.
- Při chybě změny komentáře zůstane původní text a hodnocení. Požadavek upravuje
  kopii a seznam se změní až po potvrzení serverem.
- Úspěšné vytvoření použije serverový seznam; úprava nahradí odpovídající řádek.
  Smazání posledního komentáře vede rovnou na prázdný stav, jinak se seznam
  znovu načte. Průběhový indikátor se ukončí i při chybě.
- Jednorázové události pro dialogy a zprávy se spotřebují jen jednou.
  ID upravovaného nebo mazaného komentáře je v argumentech dialogu, nikoli
  v dočasném poli adaptéru. Změna uživatele zneplatní opožděné odpovědi akcí.

## Automatické ověření

Závěrečný příkaz:

```powershell
.\gradlew.bat assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:compileReleaseJavaWithJavac --offline --no-configuration-cache
```

- **BUILD SUCCESSFUL**: debug APK, debug instrumentované APK i kompilace
  Kotlinu a Javy pro release. Podepsaná release distribuce se nevytvářela.
- **19 nových JVM testů komentářů: 0 chyb, 0 selhání, 0 přeskočení.**
  Prošel i 1 původní příklad `ExampleUnitTest`; celkem 20 úspěšných testů.
- **Lint: 0 chyb, 589 upozornění**, stejný počet jako po kroku 4.
  Nový model, stav, události, gateway a jejich testy nemají lint upozornění.
  Adaptér stále má původní upozornění na načítání drawable a `notifyDataSetChanged`.
- `git diff --check`: bez chyb whitespace.

Lokální záznamy v ignorovaném build adresáři:

- `app/build/reports/modernization/step-05/comments-state-tests.xml`
- `app/build/reports/modernization/step-05/lint-results-debug.txt`

Nové JVM testy `CommentsViewModelTest` používají řízený datový zdroj a odpovědi
bez serveru a bez databázových zápisů. Pokrývají skutečné přechody stavů:

- načítání, data, prázdný výsledek, chybu a opakování požadavku;
- zachování dat při chybě obnovy a ignorování nahrazených odpovědí;
- hosta, vlastníka, jiného uživatele, odhlášení a offline režim;
- načtení hodnocení a jeho chybový fallback, jednorázové otevření dialogu;
- vytvoření, úpravu a smazání včetně chyb, posledního komentáře a opětovného načtení;
- ochranu před dvojím odesláním, změnou uživatele a odpověďmi po ukončení modelu.

Testy ověřují model a jeho napojení na datové rozhraní. Nenahrazují ruční
průchod skutečnými dialogy a REST operacemi. V této etapě nebyly prováděny
zápisy komentářů na server ani instalace/odinstalace na telefonu.

## Kontrolní bod pro uživatele

1. V debug aplikaci otevřít komentáře místa s daty a místa bez komentářů.
   Ověřit dosavadní vzhled, šálky, autora a datum.
2. Jako odhlášený uživatel klepnout na přidání: zobrazí se vysvětlení nutnosti
   přihlášení; akce úpravy/smazání u řádků nejsou viditelné.
3. Přihlášený uživatel: vytvořit zkušební komentář, upravit text i hodnocení
   a smazat ho. Ověřit aktualizaci seznamu a ukončení indikátoru průběhu.
4. Zkusit zrušení dialogů, opětovné otevření a obnovu aktivity při načítání
   nebo otevřeném dialogu. Nemá vzniknout druhý dialog ani opakovaný zápis.
5. S dočasně vypnutým internetem ověřit chybovou zprávu a ukončení indikátoru;
   selhání úpravy nesmí změnit původní řádek.
6. V offline režimu ověřit dostupné uložené komentáře nebo prázdný stav;
   ovládání zápisu je skryté. Návrat z obrazovky funguje stejně jako dosud.

Krok 6 (Compose vykreslení komentářů) začne až po uživatelském potvrzení.

## Opravy po uživatelském testu — 17. 11. 2026

- Chybová cesta `GetCommentsOfCoffeeSiteAsyncTask` obsahovala zkopírované
  hlášky „Error saving comment“, přestože pouze načítá seznam. Technické
  zprávy nyní správně popisují načítání. Gateway pro obrazovku převádí chybu
  načtení na resource `comments_load_failed`: „Komentáře se nepodařilo načíst.“
  Příčina síťového selhání zůstává v Logcatu. HTTP chyba bez error body se
  také předá přes callback místo pádu při čtení chybového těla odpovědi.
- RecyclerView měl `scrollbarStyle="outsideInset"` a 8dp scrollbar, který
  rezervoval pruh vpravo mimo bílé pozadí řádků. Používá nyní `insideOverlay`.
  Vodorovné 2dp okraje byly odstraněny, aby řádky vyplnily šířku na obou
  stranách. Vnitřní odsazení textu a svislé mezery zůstávají zachované.
- Statická kontrola XML potvrzuje překryvný scrollbar a absenci vodorovných
  okrajů. Vykreslení na telefonu a zobrazení české zprávy při vypnutém
  připojení zůstává kontrolním bodem pro uživatele.
- Ověření oprav: `assembleDebug :app:testDebugUnitTest :app:lintDebug --offline
  --no-configuration-cache` dokončeno úspěšně, všech 20 JVM testů prošlo.
