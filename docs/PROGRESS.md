# Fejlesztési állapot

## Legfrissebb állapot · 2026. december 31. · Tömör Nacre

A [hetedik változat](BLOCK-REVIEW.md) a gyémánttömb súlyát erősíti, mert Tamás a hatodikban apró darabokat hallott. Az offline build, verifyFieldIndexTest és verifyWindFieldTest sikerült. A JAR-ban 20 különböző monó, 48 kHz-es, túlvezérlés nélküli Nacre mintát és mindkét nyelv számlálóját ellenőriztük. A végleges keverést játékban még nem hallgattuk meg. Tamás hangvisszajelzése után jöhet a kristályok és üvegek köre.

## Előzmény · 2026. december 31. · Szabad Wind Spire

Tamás elfogadta az egyirányú 9 Gravitite Shard → 1 Nacre receptet a táj megóvására és a [szabad építést](WIND-ROUTES.md) számlálóval. A Heart üres kézzel jobb kattintva állapotot mutat, a Crown levétele Shift + jobb kattintás. A szerver a négy érintett chunk változásjelét nézi, a szerkezetet Nacre változásakor vagy chunkcserekor számolja újra. A mélység külön jut el a kliensre, hogy azonos fokozaton is kövesse a torony tövét.

A Wind Spire és Wind Bloom nem vizsgál mennyezetet, a Void Stream eleve folytatódott az akadályok után. A természetes Void Current mindig Y=0-ról indul, a korábbi terepmintavételt kivettük. A Gravitite számára csak a növekedés tényleges helyén szükséges levegő. A falak fizikailag megmaradnak.

Sikerült az offline verifyFieldIndexTest, verifyWindFieldTest, build és a célzott `-PclientTests -PspireShape runClientGameTest`. A külön tesztvilágban működött a két Shard recept, a régi gyűrű, a Crown kezelése, a torony megszakítása, helyreállítása és az azonos fokozaton történő mélységváltás Glass tetővel. A régi mentés újranyitását, a farmot és a repülés érzetét ebben a körben nem próbáltuk. Következő kézi próbán a számláló és a tőből induló emelés a kérdés.

## Előzmény · 2026. december 31. · Nacre

A [hatodik hangpróba](BLOCK-REVIEW.md) gyémántszerű kristályból indul ki, mert a kitartott üveghang fémtálra emlékeztette Tamást. Az offline build sikerült. A 0.4.0-dev JAR mind a 20 különböző monó, 48 kHz-es Vorbis mintája egyezik a forrással, dekódolva egyik sem éri el a kivezérlési határt. Játékot nem indítottunk. Következő lépés a hangérzet visszajelzése és a két nyitott terv egyeztetése.

Tamás a táj megóvására 9 Gravitite Shard → 1 Nacre receptet vetett fel. A 3×3-as minta szabad, a 2×2-es Tideglass. Újra nyitott a Wind Spire alakja is. Javaslat az egyedi, összefüggő Nacre építmény megtartott 12/57/134 küszöbökkel és az akadályig működő feláramlással, hogy a Gravitite farmok használhatók maradjanak. A régi építmények támogatása külön ellenőrzendő, mert az első fokozat gyűrűje nem ér a Heart of the Wind Spire blokkhoz. A receptek és a szerkezet szabályai még változatlanok.

## Előzmény · 2026. december 29. · Bontás lebegés közben

Tamás építkezés közben a talajon megszokott bontási sebességet szeretné. A Player.getDestroySpeed egyetlen onGround ellenőrzésénél mindkét oldalon kihagyjuk az öttel osztást, ha a Sky Anchor tartja a játékost. A valódi talajérintés, a víz, a szerszámok, a hatások és a párbaj szabályai változatlanok. A [Nacre](BLOCK-REVIEW.md) ötödik hangpróbája lágyabb indítású, a korábbi mély koppanás nélkül.

Az offline `-PclientTests verifyFieldIndexTest build` sikerült. A Minecraft 26.1.2 bájtkódjában ellenőriztük a hívást és az osztást, a JAR-ban a mixint és 20 monó, 48 kHz-es Nacre hangot. Az AnchorTrial új kliens- és szerveroldali Diamond Pickaxe ellenőrzése Stone és Dirt blokkokra lefordult, játékot nem indítottunk. Következő R próbán a bontási sebességet és a lebegő tárgyakat is ellenőrizni kell. Az új hangok visszajelzése után új beszélgetésben folytatható a második kör.

## Előzmény · 2026. december 29. · Sky Anchor és Nacre

Tamás most a lebegést választotta. Egy későbbi Gravity Well szerepét nem kell fenntartani, ha egy másik megoldás elegendő. A játékos bontásakor a Block.dropResources által a mezőben létrehozott tárgyak kis lendülettel megállnak. Az aktív párbaj belsejében ez szünetel. A szerver menthető címkével különbözteti meg a tárgyakat, a normál felvétel és élettartam megmaradt. Az eldobott tárgyakkal nem olvadnak össze. Csak a megjelölt tárgyak keresnek helyi mezőt, az utolsó mező megszűnésekor újra leesnek. A más útvonalon keletkező tárgyak, például egy láda tartalma, nem részei a védelemnek.

A [Nacre](BLOCK-REVIEW.md) hangjai a csontzörgés miatt teljesen új forrásból készültek. Az offline `-PclientTests verifyFieldIndexTest build` sikerült, a lefedés, átfedés, eltávolítás és leálló mozgás ellenőrzésével. A JAR-ban 20 monó hangminta és a két új mixin jelenlétét ellenőriztük. Játékindítás nem volt, a mixinek tényleges működése, a visszatöltés és a hangérzet játékban még nyitott. Következő R próbán bontás a peremnél, kézi eldobás, mező kikapcsolása. A Nacre elfogadása után új chatben jönnek a kristályok és üvegek.

## Előzmény · 2026. december 29. · Reefstone lépés és Sky Anchor

Tamás elfogadta a Reefstone mintáját, a lépést játékban különösen halknak találta. Az eredeti B forrásokból újrakódolt négy lépés azonos 400 ms-os mérési ablakkal kb. −38,4 helyett −32,6 LUFS, közel a Strandstone-hoz. Offline build és a négy JAR-erőforrás egyezése rendben. Az out/block-review/01/reef-level.wav sorrendje régi Reefstone, új Reefstone, Shale. A játékbeli hangerőt még nem ellenőriztük.

Tamás tapasztalata szerint a Sky Anchor mezőben bontáskor az itemek lezuhannak. Lebegés, lassú esés és a horgonyhoz gyűjtés is felmerült. Nyitott javaslat, hogy a mezőben játékos által kibontott tárgyak maradjanak a bontás közelében, hogy építés közben rögtön felvehetők legyenek. A szándékosan eldobott tárgyak és a farmok maradjanak érintetlenek. Még nincs döntés vagy kódváltozás a Sky Anchornál. A Nacre hangvisszajelzése és a második blokkcsoport későbbre marad.

## Előzmény · 2026. december 29. · Nacre és Reefstone

A [felülvizsgálat](BLOCK-REVIEW.md) harmadik változatában bekerültek a B lépések, a Nacre öt saját hangja és a kevésbé szemcsés Reefstone. A Nacre textúrája elfogadva. Az offline `-PclientTests compileGametestJava build` sikerült, a JAR hét eseményének 28 hangját dekódoltuk (monó, 48 kHz), a négy Reefstone-képet összevetettük a forrással. Játékindítás nélkül a hangerő és a térhatás még nyitott. A mentésmásolatos ellenőrzés továbbra is hátravan. Következik a Nacre hangjainak és a Reefstone textúrájának elbírálása, majd új chatben a második kör.

## Előzmény · 2026. december 29. · Wind Spire és az első öt anyag

A [blokklista](BLOCK-REVIEW.md) tartalmazza Tamás döntéseit és indokaikat. Aetherstone helyett Nacre, régi azonosítókhoz Fabric-aliasok, Reefstone csákánycímke, Strandstone és Nacre saját lépések. Az Abyssal Shale, Reefstone és Nacre négy-négy előre elkészített modellt használ, új ütemenkénti munka nélkül.

Az offline `-PclientTests compileGametestJava build` sikerült. A JAR-ban 12 modell textúráját és 8 monó 48 kHz-es hangot ellenőriztünk, nincs külön Aetherstone erőforrás. Elkülönített újrageneráláskor minden textúra egyezett. A két hangpárban 4+4 lépést ellenőriztünk. Játékindítás és teljesítménymérés nem volt. A régi torony és tárgyak betöltése mentésmásolaton, valamint a játékbeli hangarány még ellenőrizendő. Következik a három textúra és a két hangpár elbírálása, majd új chatben a kristályok és üvegek.

## Előzmény · 2026. december 29. · Blokkok közös felülvizsgálata

Az [első hat blokk](BLOCK-REVIEW.md) előnézete és öt lépéshangpárja elkészült. Ellenőriztük a modelleket, a recepteket, a bontást, a világképzést és a széltorony alapzatát, valamint a hangfájlokban a nyolc lépést és a szünetet. Az összehasonlítás helyi, a kockák árnyalása szemléltető, a hangok játékbeli térhatása és hangereje még nem ítélhető meg. A mod változatlan. Következik Tamás visszajelzése az első körről. A korábbi R próba nyitott kérdése megmarad.

## Előzmény · 2026. december 29. · Az Éghorgony ikonja

Tamás a Visszhanglencse nélkül is látni szeretné, hogy a mezőben van-e. A jobb felső hatássorban és a leltárban a horgony képe jelzi a mezőt. A játékos lábának aktuális helye számít, a talajon is. Belépéskor és kilépéskor az ikon azonnal vált. A külső határtól két blokkon belül, a kétblokkos határt is beleértve, másodpercenként egyszer 48% és 100% között pulzál a kép. A keret állandó. Az aktív párbaj területén a saját horgony jelzése szünetel. A bálna jelzése és a horgony külön helyet kap.

Az állapotot a kliens a már meglévő helyi mezőindexből olvassa. Nincs új szerveroldali ütemezés vagy hálózati üzenet. Az utolsó helyzetet és az index változatszámát tároljuk, a világváltást az index azonossága különbözteti meg. A gyorsítótár egyetlen eredményt őriz. A legtöbb illesztésnél két téglatest határai elegendők. Csak szabálytalan találkozáskor vizsgáljuk meg a kétblokkos gömböt érintő legfeljebb 36 helyi oszlopot. Így az átjárható illesztésen nem villog az ikon, de egy keskeny rés vagy egy közeli belső sarok már jelez.

**Ellenőrzés és következő lépés.** Az elkülönített `-Panchor` próbán a tárgykép túl korai létrehozása indítási hibát okozott. A javítás után a teljes horgonypróba sikerült. Regeneráció mellett ellenőriztük az elhelyezést, a pulzálás két állapotát, a leltárt, a kilépést, a visszalépést és a bontást. A tárgy képe sötét volt, ezért a végleges változat a horgony színeivel készült, 18 × 18 képpontos saját ikont rajzol a `tools/ebb.mjs` forrásból. Ez a tárgymodell betöltését is kiváltja. Az offline `-PclientTests verifyFieldIndexTest build` sikerült, a 16 méret mind a hat irányban, a rések és az átfedések is rendben voltak. Külön 4000 helyzetben egyezett a jelzés egy független határszámítással. A végleges ikont nagyított előnézetben és a JAR-ban ellenőriztük, újabb játékindítás és teljesítménymérés nélkül. A következő R próbán az a kérdés, hogy építés közben időben észrevehető-e a pulzálás.

## Előzmény · 2026. december 29. · Az Éghorgony szélessége és magassága

Tamás elfogadta a győzelem utáni 12 másodperces zenei szünetet. Az Éghorgonynál külön szeretné állítani a vízszintes és a függőleges méretet, hogy lapos és magas építkezéshez is elég legyen csak a szükséges teret feloldani. A vízszintes választás az X és Z irány közös teljes hossza, a másik az Y irányé. Mindkét sorban 8, 16, 24 és 32 blokk választható. A két szám összege adja a teljes árat, így a kockák ára változatlan, a maximum 64 szilánk. A horgony irányonként őrzi a legnagyobb feloldást. A szerver egyetlen jóváhagyáskor vonja le a két bővítés árát. A mező helyi indexe csak méretváltozáskor, ki- és bekapcsoláskor vagy betöltéskor frissül. A lencse mind a hat lap tényleges határához igazodik.

A menü a hajóács javítófelületének fejlécét, keretét és színeit követi. A kiválasztott méreteket mentazöld aláhúzás jelzi. A szilánk halvány képe mutatja az egyetlen rekesz helyét. Egy köteg minden beállításhoz elég. Tamás a tesztfázisban nem kér külön átállást a korábbi mentésekhez. A régi oldalhosszt és feloldást mindkét irány átveszi, de a megszűnt nyolc rekesz tartalma nem kerül át.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests verifyFieldIndexTest build` sikerült. Mind a 16 méretpárra ellenőriztük a határokat, az árakat és külön a lencse hullámainak geometriáját. Az elkülönített `-PclientTests -Panchor runClientGameTest` próbában a gyors áthelyezés, a 40 + 24 szilánkos vásárlás, a csak magasságot érintő bővítés, a keskeny mező, a redstone, a ki- és bekapcsolás és a bontás is működött. Az angol és magyar képek után a fizetés gombját 16 képponttal szélesítettük, a Ki gomb megőrzi a kijelölést, a feliratokat csak változáskor állítjuk össze. Az utolsó igazításokat fordítással ellenőriztük. Régi világot nem nyitottunk meg. A következő R próbán Tamástól a két sor áttekinthetőségéről és a lapos mező határának érzékelhetőségéről kérünk visszajelzést.

## Előzmény · 2026. december 29. · Hosszabb csend az Özvegy után

Tamás a W próba után így értékelte a harcot. „Elégedett vagyok az új boss fight-al, szerintem sokkal jobb lett.” A két zene között viszont kevésnek érezte a szünetet. Győzelemkor a *Cage* leállásától a *Longing* kezdetéig 6 helyett 12 másodperc (240 játékütem) telik el. Így a győzelmi animáció után is marad néhány másodperc zenei csend. A harc és a tájzene szokásos időzítése változatlan.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests checkMusic build` sikerült. A célzott teszt a teljes várakozást és az indulás ütemét ellenőrzi. A Minecraft zenekezelőjével és szimulált hangkimenettel mindkét harci szakaszban csak győzelemkor indult a *Longing* a 240. ütemben. A W játékpróba időkorlátja is követi az új késleltetést. Játékot nem indítottunk. A következő győzelemnél Tamás visszajelzése alapján derül ki, hogy elég hosszú-e a szünet.

## Előzmény · 2026. december 29. · Tartósabb pajzs és aranyalma a W próbában

Tamás elsőre elesett az átdolgozott harcban. „Eltört a pajzs, még mielőtt a lebegős fázishoz eljutottam volna.” A W friss másolatában az első belépéskor Unbreaking III kerül a pajzsra, az íj mellé a 7-es gyorshelyre pedig 64 sima aranyalma. Így a meglévő közös sablon is használható, az R próba, a korábbi menetek és a harc nehézségi beállításai változatlanok. Halál után ugyanabban a menetben a készlet továbbra sem töltődik újra.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests -Pwidow build compileGametestJava` sikerült. A sablon játékosadatainak másolatán, szimulált játékossal és a Minecraft saját leltárával ellenőriztük a két indítás felszerelését. A W pajzsán visszaolvasás után is III-as volt a varázslat, a 7-es helyre 64 aranyalma került. A többi tárgy és az R kezdőkészlete változatlan maradt. Játékot nem indítottunk. A következő W próbán az a kérdés, meddig bírja a pajzs, és mennyi aranyalma fogy a harcban.

## Előzmény · 2026. december 29. · Az Özvegy két átmenete és az őrök

Tamás a W próbán alig érzékelte a harc kezdetét és a szakaszváltást. Az ébredés 80 ütemes (4 s), a 25% életerőnél induló átmenet 76 ütemes (3,8 s). A másodikban a 32. ütemre esik a lebegés, a hang csúcsa és a látható kitörés. A boss mindkét átmenetben szünetelteti a támadást és védett, hogy legyen idő felismerni a változást és helyezkedni. Az őrök már a második átmenet elején eltűnnek. A harci zene végig folyamatos.

Mindkét egyszeri hang a helyi ACE Music V1 Flash generálásaiból készült. Az ébredés mély hangja a 42121-es, a második átmenet két egymásra vágott hangja a 15388-as és 911653-as magból származik. A térbeli lejátszás miatt monó, 48 kHz-es Vorbis fájlokat használunk. Új modell telepítése nem kellett. A mod csak a két kész effektet kapta meg.

Korábban a sorozat mind az öt szigonya egyetlen régi célpozícióból indult, ezért az egyenes séta elég volt. Most hét ütemenként újra céloz az Özvegy. A rögzített pontot 11 ütemes előkészítés és 8 ütemes repülés választja el a becsapódástól. A szerver ugyanazt a helyet használja, amit a kliens megjelöl. Három dobás a várható útvonalat, kettő a két szélét fedi. Így időben irányt váltva ki lehet térni. A következő sorozatig nem marad aktív korábbi céljel.

Az őrök rájaszerű köpenyt, maszkot és ívelt pengét kaptak. A penge nyugalmi szögét a szemből készült előnézet alapján módosítottuk, hogy a széles éle is látszódjon. Egy játékosnál hárman, több játékosnál legfeljebb négyen vannak. Az üldözés sebessége 0,155-ről 0,255 blokkra nőtt ütemenként. A rövid kitörés a megjelölt helyre tart, a vágás a 10. ütemben érkezik, a 26. ütemben folytatódhat az üldözés. Az életerő 18, a sebzés 12 maradt.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests checkCage checkMusic build` sikerült. A célzott teszt ellenőrzi az átmenetek pályáját, az őrök számát, közelítését és kitérési lehetőségét, valamint a szigonyok célzását 16 haladási irányban. Egyenletes sétánál három becsapódás fedte a játékost, az egyes célzások után időben visszafordulva egyik sem. A rajzoló geometriájából kilenc játék nélküli előnézet készült. A két kész hangot külön meghallgattuk, a dekódolás, a JAR és mindkét nyelv feliratai rendben vannak. A W játékpróba frissült és lefordult, játékot nem indítottunk. A következő W próbán Tamástól az átmenetek olvashatóságáról, a zene melletti hangerőről és a szigonyokkal együtt támadó őrök nehézségéről kérünk visszajelzést.

## Előzmény · 2026. december 29. · Longing a győzelem után

Tamásnak tetszett, amikor a győzelem után az arénában megszólalt a *Longing*. A harcban részt vevő játékosnál az Özvegy legyőzése után 120 játékütemmel, nagyjából hat másodperc csend után indul a szám. A vereség, a harc megszakítása vagy egy másik játékos győzelmének megfigyelése nem indítja el. A várakozás alatt a biom elhagyása vagy a játékos halála törli a győzelmi lejátszást.

Az End betöltése után az első természetes alkalommal egyszer sorsolunk, mert a Minecraft menüből örökölt rövid várakozása miatt túl gyakran azonnal indult a zene. Az esély 10%. A biomhatár átlépése nem ad újabb sorsolást. Ha a szám nem indul rögtön, illetve egy lejátszás vége után 9–14 perc szünetet választunk. A háromperces felvétellel ez körülbelül 12–17 perc két indulás között az eddigi 10–15 helyett. Világváltáskor és kilépéskor a kliens elengedi az ellenfélre mutató hivatkozást és törli az időzítést.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests checkMusic build` sikerült. A célzott teszt mind a tíz indulási lehetőséget, a szünet két határát, a győzelmet, a vereséget és a megszakítást ellenőrzi. A Minecraft zenekezelőjével és szimulált hangkimenettel, alapértelmezett zenegyakoriság mellett 1000 betöltésből 96 azonnali indulást kaptunk. Mindkét harci szakaszban csak győzelem után szólt a hárfa 120 ütemnél. A W próba új ellenőrzése lefordult. Játékot nem indítottunk. A következő W próbán a *Cage* hangerejéről és a győzelem utáni csend hosszáról kérünk visszajelzést.

## Előzmény · 2026. december 29. · Arena

Tamás megtartja a *Cage* felvételt, mert illik az ellenfélhez. A harcban még 1–1,5 dB emelést kért. Az eredeti FLAC-ból 1,25 dB erősítéssel, a kiugró csúcsok korlátozásával készült a 177,8 másodperces másolat. Az eredmény −14,8 LUFS, a valódi csúcsszint −1,0 dBTP.

Az *Arena* lemez ugyanezt a hangot használja. A borostyánszínű címke megkülönbözteti a *Longing* lemeztől, a komparátor jele 13. A kabinban a két lemezt egymástól függetlenül, 15–15% eséllyel sorsoljuk, így a *Longing* esélye megmaradt.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests build compileGametestJava` sikerült. A JAR-ból végig dekódoltuk a zenét a Minecraft JOrbis olvasójával. Ellenőriztük a két külön sorsolást, a címeket, a modelleket és a lemeztextúrákat. Játékban a ládát és a zenegépet nem próbáltuk. A következő W próbán a zene hangerejéről kérünk visszajelzést.

## Előzmény · 2026. december 29. · A ketrecben ne jelenjenek meg szellemállatok

Tamás a párbaj közben megjelenő harangrákokat látott a pályán. A fedett padló egyes kövei a természetes élőhelyükön is előfordulnak. A dagályőz és a harangrák helykeresése most a világépítéshez használt terv alapján kihagyja a ketrec és a lelátók oszlopait, harcon kívül is. A ketrec helyét a két fajhoz közösen, játékosonként egyszer számítjuk ki a három másodpercenkénti kereséskor. A kizárt helyeken a terepet sem kell lekérdezni. Régi medencéknél az aktív párbaj határa külön is védi a küzdőteret.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests checkCage build` sikerült. A kibővített teszt ellenőrizte a teljes tervet, a ketrecen kívülről induló keresés helyszínét és a W környékén korábban megfigyelt két természetes élőhelyet. A meglévő állatokat nem töröljük. Játékot nem indítottunk. A következő W próbán a küzdőtér és a kissé hangosabb zene ellenőrzése következik.

## Előzmény · 2026. december 29. · A Cage hangereje

Tamás a párbaj alatt kicsit hangosabb zenét kért. Az eredeti FLAC-ból újra elkészítettük a játékbeli másolatot a korábbi 1,6 dB-es halkítás nélkül. Az időzítés, a lecsengés és a többi hang változatlan. Az új változat −16,0 LUFS, a valódi csúcsszint −1,1 dBTP.

**Ellenőrzés és következő lépés.** Az offline `jar` sikerült, a Minecraft JOrbis olvasója a csomagból végig dekódolta a 177,8 másodpercet. Játékban még nem hallgattuk meg. A következő W próbán a zene és a harci hangok aránya a kérdés.

## Előzmény · 2026. december 29. · Cage

Tamás a *Cage* című új felvételt szeretné kipróbálni az Özvegy ellen. A korábbi harci zene helyére került, a hangesemény azonosítója és a lejátszás menete változatlan. Így ugyanabban a párbajban összehasonlítható a két változat hangulata. A harci lemez kérdése továbbra is nyitott.

A játékhoz készült 48 kHz-es sztereó Ogg Vorbis másolatot a korábbi hangerőhöz igazítottuk (−1,6 dB, az eredmény −17,7 LUFS). Az ismétlés előtti szünet rövidítéséhez két másodperc csendet levágtunk a végéről. Az eredeti FLAC változatlan.

**Ellenőrzés és következő lépés.** Az offline `build` sikerült. A JAR-ban ellenőriztük a címet mindkét nyelven, és a Minecraft JOrbis olvasója végig dekódolta a 177,8 másodperces felvételt. A játék nélküli próbában a zene a lebegés kezdetén folytatódott, és mindkét szakaszban leállt győzelemkor vagy vereségkor. Játékot nem indítottunk. A következő W próbán az a kérdés, hogyan illik a *Cage* a harc tempójához.

## Előzmény · 2026. december 29. · Longing

Tamás a többi lemez rövid címeihez illő *Longing* nevet választotta a *Tears of the Void* helyett. A lemez és a háttérzeneként is hallható hárfafelvétel címe magyarul és angolul egyaránt *Longing*. A tárgy és a zenegépes szám azonosítója a már megszerzett lemezek miatt változatlan.

**Ellenőrzés és következő lépés.** Az offline `build` sikerült. A JAR-ban mindkét nyelven ellenőriztük a címet és a meglévő hangfájlra mutató hivatkozást. Játékot nem indítottunk. Továbbra is egy lemez van a modban. A harci zene lemezéről Tamás később dönt, miután még játszott az új felvétellel.

## Előzmény · 2026. december 29. · Újabb párbaj a W próbában

Tamás a győzelem után a következő harc hozzávalóit kereste. „Repkedek már egy ideje, de bálnán kívül eddig egyetlen spirit állatot sem láttam”. A közös W/R sablonban a `spawn_mobs` hamis volt. Ezt a dagályőz és a harangrák megjelenése ellenőrzi, a bálna külön útvonalakon jelenik meg.

A W friss másolatában az első belépéskor engedélyezzük a lények megjelenését, a szörnyek természetes megjelenését külön tiltjuk. Így a következő párbajhoz újra lehet gyűjteni, és az Endermanek továbbra sem zavarják a harcot. A meglévő sablon is használható. Az R próba, a korábbi mentések és az állatok általános megjelenési feltételei változatlanok. A [README](../README.md) a már elkezdett W menethez is megadja a két parancsot.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests build compileGametestJava` sikerült. Játék nélkül ellenőriztük a W és R indítási argumentumait. A sablon szabályainak másolatán a belépéskor futó beállításokat a Minecraft saját szabálykezelőjével kipróbáltuk. Visszaolvasáskor a W-ben csak a két kijelölt érték változott, az R-ben egyik sem. Az állatok tényleges megjelenését most nem próbáltuk játékban. A következő W bejáráson az a kérdés, mennyire könnyű megtalálni mindkét fajt a ketrec közelében.

## Előzmény · 2026. december 29. · Egyetlen zene a ketrecharcban

Tamás a teljes harcra egy hosszabb *Battle in the Cage* felvételt választott. A kliens végig ugyanazt a zenét kéri, így a lebegés kezdetén is folytatódik a lejátszás. Hosszabb párbajban a szám ismétlődhet. Az Özvegy legyőzésekor és a játékos halálakor leáll. A két korábbi rész hangfájlját és hangeseményét eltávolítottuk a modból.

A 179,96 másodperces, 48 kHz-es sztereó Ogg Vorbis fájlt a játék folyamatosan olvassa. A korábbi hangerő megtartásához 1,6 dB-lel halkítottuk a játékbeli másolatot (−17,6 LUFS). Az utolsó 120 ms rövid lecsengést kapott, hogy ismétléskor elkerüljük a kattanást. Az eredeti FLAC-ok változatlanok.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests build compileGametestJava` sikerült. A Minecraft JOrbis olvasója a JAR-ból végig dekódolta a felvételt. Ellenőriztük a két korábbi szám hiányát, az új hangeseményt és a címkét mindkét nyelven. A Minecraft zenekezelője szimulált harcban a lebegés kezdetén ugyanazt a hangpéldányt játszotta tovább. Az ismétlés és a leállás mindkét szakaszban működött. Játékot nem indítottunk. A következő W próbán az új szám hangerejéről és a harc tempójához való illeszkedéséről kérünk visszajelzést.

## Előzmény · 2026. december 29. · A harangdallam eltávolítása

Tamás a külön kis dallamot sehol sem szeretné hallani. A `harbour.chime` összes lejátszását, a regisztrációját, a `last_bell.ogg` fájlt és az azt előállító programot eltávolítottuk. Így az idézéskori leállító üzenet is feleslegessé vált. A műveletek és a képi visszajelzések megmaradtak. A két harci zene és a többi hang változatlan.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests build compileGametestJava` sikerült. A JAR-ban a dallam és a rá mutató hivatkozások hiányoznak. Mind a tíz megmaradt hangeseményhez megvan a megfelelő, változatlan Ogg-fájl. Játékot nem indítottunk. A következő rendes játékpróbán érdemes figyelni, hogy a képi visszajelzések önmagukban is jól észrevehetők-e.

## Előzmény · 2026. december 29. · A ketrec hangjai

Tamás a W próbán mindkét zenét rendben hallotta, de időnként „random” hangok zavarták. A pontosítása szerint csilingelésre, külön kis dallamra hasonlítottak. Ez jól illik a kikötő hét másodperces, többhangú harangdallamára. Az idézés fél sebességgel indította, a söprés előkészítése és a lebegés kezdete pedig különböző hangmagasságokon újra megszólaltatta. Így a dallam rájátszhatott a zenére, akár saját magával is átfedésben.

Ezt a három indítást kivettük. A sikeres idézéskor a résztvevők egyszeri leállító üzenetet kapnak a blokkok harangdallamára, hogy az utolsó felajánlás hangja se nyúljon bele az első számba. A két zene, a fegyverhangok, a képi jelzések és a harc utáni hangok változatlanok.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests build compileGametestJava` sikerült. A JAR-ban ellenőriztük a célzott leállítást és a három hangindítás hiányát. A zeneváltás és a leállás játék nélküli próbája ismét sikerült. Játékot nem indítottunk. A következő W próbán az a kérdés, megszűnt-e a csilingelés a harci zene alatt.

## Előzmény · 2026. december 29. · Battle in the Cage

Tamás két felvétele váltotta fel a *The Drowned Waltz* harci zenét. A párbaj elején az *Early Stage* szól. A *Final Stage* ugyanazt a szinkronizált jelet követi, amely a ketrecben engedélyezi a lebegést. Így akkor is vált, ha a játékos a földön marad. A Minecraft zenelejátszója szakaszon belül ismételhet. Az Özvegy legyőzésekor már a lezáró mozdulat elején leáll a zene, a játékos halálakor pedig akkor is, ha más még harcol. A leállítás csak a két harci számra vonatkozik.

A két 48 kHz-es sztereó Ogg Vorbis fájlt a játék folyamatosan olvassa. A váltás gyorsasága miatt a felvételek elejéről 0,66 és 0,70 másodperc csendet levágtunk. A fájlvégeken rövid lecsengés védi az ismétlést a kattanástól. Mindkét szám 1,6 dB-lel halkabb a forrásánál, így a korábbi harci zene −17,6 LUFS hangosságát tartja. Az eredeti FLAC-ok változatlanok, a csomagba csak a játékhoz készült másolatok kerültek.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests build compileGametestJava` sikerült. A Minecraft saját JOrbis olvasója a JAR-ból mindkét számot végig dekódolta (88,38 és 89,22 másodperc). Játék nélkül, a valódi `MusicManager` és a csomagolt `WidowMusic` kódjával, szimulált ellenfelet, játékost és hangkimenetet használva mindkét szakaszban ellenőriztük a váltást, az ismétlést és a leállást győzelem, vereség, illetve a helyszín elhagyása után. A W próba új zenei ellenőrzései lefordultak. Játékot nem indítottunk. A következő W próbán a váltás időzítéséről és a harci hangok melletti hangerőről kérünk visszajelzést.

## Előzmény · Shores of Longing és Tears of the Void

Tamás a táj és az egykori lakók iránti vágyódás miatt választotta a Shores of Longing nevet. Magyarul A vágyódás partjai. A mentett biomkulcs maradt `inverted_peaks`, így a korábbi területeken is az új név jelenhet meg. Mindkét saját End-biom eleve regisztrált biom. Az Endben a teljes F3 nézet a mentett profiltól függetlenül tartalmazza a biomsort. A saját biomoknál a lefordított név mellett a parancsokhoz használható kulcs is látszik.

A Tears of the Void a meglévő hárfafelvétel. A 179,92 másodperces darab után alapbeállításon 8400–14400 tick szünet következik, így folyamatos ott-tartózkodáskor nagyjából 10–15 percenként indul. A lemez ugyanazt a hangot használja, hogy külön hangmásolat nélkül bármikor lejátszható legyen.

A hajó kabinjában világkoordinátára kerekített egyetlen pont jelöli ki a ládát, hogy forgatás és chunkhatár mellett is egy legyen. Csak az új terep építésekor készül, így a régi hajókat és a már elvitt ládákat békén hagyja. A hajóépítő anyagok mellett két független sorsolás ad 15% esélyt a lemezre és 10%-ot az Éjjellátás I könyvre. A külön zsákmánytábla miatt a lemez kizárólag itt található.

**Ellenőrzés és következő lépés.** Az offline `-PclientTests build compileGametestJava` sikerült. A 2612-es elkülönített hajópróba rövidített futásában a kabin egyetlen, felül szabad ládája a saját táblájával generálódott, és a zsákmány kibontása sikerült. Az F3-képen a név és a kulcs is olvasható. A JAR-ban ellenőriztük a két esélyt, a könyv varázslatát, a lemez erőforrásait és a biommal közös hangot. A zenegépes lejátszást és a hosszú várakozást játékban még nem figyeltük meg. A következő bejáráson a zene ritmusáról kérünk visszajelzést.

## 2026. december 29. · A függő hegyek hárfazenéje

Tamás az eredeti hárfás felvételt választotta. A kiegészítő szólamokkal végzett próbák nem adták vissza megbízhatóan a kívánt hangulatot. Az Inverted Peaks háttérzenéje most a `music.harp_echoes` a `music.sea_memory` helyett. A lejátszás időzítése és a többi hang változatlan. Az új darab folyamatosan olvasott, 44,1 kHz-es sztereó Ogg Vorbis. A FLAC-ból a játékhoz készült másolat 1 dB tartalékot és a végén 250 ms lecsengést kapott a túlvezérlés és a kattanás elkerülésére. A forrás és a helyi adatok nem részei a modnak.

**Ellenőrzés és következő lépés.** Az offline `build` sikerült. A kész JAR-ban ellenőriztük a biom, a regisztrált hangesemény és a hangfájl kapcsolatát, a streamelést és a teljes 179,92 másodperc dekódolását. Játékot nem indítottunk. A következő rendes bejáráskor érdemes meghallgatni a hárfát a helyi széllel együtt. Az új megjelenített név kiválasztása még nyitott. A mentések miatt az `inverted_peaks` azonosító marad.

## Előzmény · 2026. december 28. · Éjjellátás könyve

Tamás elfogadta a fényfonalakat és egyelőre a 96 blokkos külső hatótávot is. A könyv már az első End-utazás előtt is ritkán előkerülhet. Az erőd könyvtári, folyosói és kereszteződési ládáiban 5% az esélye. Az End City és az End Ship közös zsákmánytáblájában első körben 20%-ról 10%-ra csökkentettük, mert minden láda külön sorsol, így több láda mellett gyorsan nő a találat esélye.

**Utolsó ellenőrzés és következő lépés.** Sikeres offline `-PclientTests compileGametestJava build`. A kiemelt esélyválasztó függvényt játék nélkül ellenőriztük mind a 149 beépített zsákmánytáblán. Csak a négy kijelölt táblán adott pozitív értéket. A kibővített lencsepróba lefordult, a tényleges sorsolást és az üllőt most nem futtattuk újra. A következő rendes lencsepróba már mind a négy forrást ellenőrzi.

## Előzmény · 2026. december 28. · Az erőd fényfonalai

**Játékpróba.** Tamás könnyen követte a jelzést, de már a felszínről közvetlenül a portál fölé tudott állni. A külső határt ezért 128-ról 96 blokkra vettük vissza. A belső útvonal hatótávja változatlan. Az első vonal túl kék és vázlatos volt. A kanyarokat ívek kötik össze, a Void Currentek szalagjain zöldes türkiz fény fut a cél felé. A távoli íveket ritkábban mintavételezzük, a látótéren kívülieket kihagyjuk.

**B próba.** Az erőd távoli folyosójáról indul, hogy a felszíni keresés és a barkácsolás nélkül is végigpróbálható legyen a vezetés. A sima lencse a fejen van, az éjjellátós tartalék a leltárban, így azonos helyen összevethető a két látvány. Az S és a B sablonja külön marad.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests -Pinside prepareInside`, `build checkPortalPath`, JAR- és gyorsindítási ellenőrzés. A B másolat újranyitásakor a felszerelés megmaradt. A portál 84 blokkra volt, a kliens 212 pontos utat talált áttörés nélkül. Az erődön kívül 97 blokknál nem volt jel, 95-nél volt. Megnéztük a sötét folyosó, az éjjellátásos lépcső és a szaggatott jel képeit.

**Korlátok és következő lépés.** Egy erőd, egyjátékos Fabric, shader, VR és teljesítménymérés nélkül. Az S tábori próbát külön nem indítottuk újra. Tamás visszajelzése következik a későbbi bekapcsolásról, a színről és a mozgásról, különösen a kanyarokban.

## Előzmény · 2026. december 28. · Stronghold

Tamás elfogadta a négy zoomfokozatot (`c10fcec`). Az új [S próba](../README.md#s--stronghold-és-echo-lens) minden alkalommal friss másolatot nyit a természetes erőd közelében. Ennél az indításnál elmarad az automatikus receptosztás, mert Tamás az első Eye of Ender felvételekor szeretné ellenőrizni a feloldást. A táborban láda, munkapad, három bőr, távcső, 64 szem és ásófelszerelés vár.

**Navigáció.** A szerver a betöltött erődök generálási adataiból tart helyi indexet. Ötütemenként a lencsét viselő játékosok közelében ellenőriz, csak változáskor küld célt. A portálterem helyét így a falak bontása után is ismeri. Kívül 128 blokk a hatótáv, a generált helyiségeken belül nincs távolságkorlát. A kliens előbb járható utat keres, aztán szükség esetén nagy költséggel enged át az akadályokon. A halvány, szaggatott szakasz falon át is látszik, az élénk türkiz szál a folyosókat követi.

**Terhelés.** A keresés kliensenként egyetlen helyi útvonalra korlátozódik. Ütemenként legfeljebb 320 keresési lépés, a két menet kerete 8192 és 4096, a minták korlátja körülbelül 65 ezer. A kiszámított útvonalat a játékos haladásakor tovább használjuk. Az érintett terep változása, a vizsgált chunkok betöltése vagy eltávolítása és az útvonal elhagyása új keresést indít. A rövid időn belül érkező változásokat összevonjuk. A keresés nem tölt be új területet. A kliens csak a közeli, látótérbe eső útvonalszakaszokat rajzolja.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests -Pstronghold prepareStronghold`, `build checkPortalPath` és JAR-ellenőrzés. A 2612-es seeden mind a 12 portálkeret egyezett. A sablon újranyitásakor a recept ismeretlen volt, a szem átvételekor megjelent az értesítés. A folyosón 56 ponton át, áttörés nélkül vezetett a fény. A két blokk magas akadályt megkerülte, bontáskor visszaállt az út, a lencse levételekor eltűnt. A tábor, a felszíni jel és a kerülő képeit ellenőriztük. Az S indítás Gradle-beállításaiban a másolat és a gyorsindítás neve egyezett, új indításhoz új azonosító tartozott.

**Korlátok és következő lépés.** Egyjátékos Fabric, egy erőd. Rövid látótávolságnál a kezdő chunk hiányában a jel késhet, hiányos terepnél vagy a keresési korlát elérésekor csak az egyenes irány látszik. A játékban építést és bontást próbáltunk, robbanást, shadert, VR-t és többjátékos módot nem. Teljesítménymérés nem volt. Tamás visszajelzése következik az első receptfeloldásról, a felszíni jel észrevehetőségéről és a folyosói vezetésről. A sárkány röppályája külön feladat marad.

## Előzmény · 2026. december 28. · A lencse négy fokozata

Tamásnak a 4× túl erős, a 2× kissé gyenge volt, a 8× maximum bevált. A C most 3× nagyítással indul. A görgő három egyenlő lépésben visz tovább 4⅔×, 6⅓× és 8× nagyításra.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests checkZoom build`. A játék nélküli teszt ellenőrzi a négy szorzót, a határokat, a tört görgetést, az átmeneteket és az újrakezdést. A frissített kamerateszt lefordult, játékot nem indítottunk. A következő kézi próbán a kezdő nagyítás és a fokozatok közötti váltás kényelme a kérdés.

## Előzmény · 2026. december 28. · A lencse kezdő nagyítása

Tamásnak a recept bevált, de a 4× kezdés túl erős volt. A C most minden lenyomáskor 2× nagyítással indul, a görgővel a korábbi 4×, 6× és 8× is elérhető. Így elsőre több látszik a környezetből.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests checkZoom build`. A játék nélküli próba lefedte mind a négy fokozatot, a határokat, a tört görgetést, az átmenet közbeni irányváltást és az újrakezdést. A kameratesztet is frissítettük, játékot most nem indítottunk. A következő kézi próbán a 2× kezdés kényelméről várunk visszajelzést.

## Előzmény · 2026. december 28. · Blokklerakás

**Javítás.** Tamás az 1-es Inverted Peaks IV próbában munkapadot sem tudott letenni. Az arénavédelem a védett helyeken kívül is felülírta a tárgy használatát. A Fabric `ItemEvents.USE_ON` eseményénél a `PASS` kész eredmény, ezért a tárgy eredeti viselkedéséhez itt `null` kell. A védett helyen marad a tiltás.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests -Pplacement build runClientGameTest`. Elkülönített End-világban túlélő és kreatív módban is sikerült jobb kattintással munkapadot lerakni. A szerver a helyes darabszámot látta, az aktív arénában mindkét módban megmaradt a tiltás. Az 1-es mentéshez nem nyúltunk. Következő lépés a lencse kézi próbája ugyanott.

## Előzmény · 2026. december 28. · Echo Lens

**Nagyítás.** A szabad kéz és a távcső szerepének megőrzése miatt az átállítható C nyomva tartásakor 4× az alap, görgetésre 6× vagy 8× is választható. A váltás 0,1 másodperc, az egér mozgása a látószöggel arányosan csökken. Felengedéskor a nagyítás megszűnik. Távcsőhasználatkor nincs kettős nagyítás.

**Éjjellátás.** Túlélő módban csak a saját egyfokozatú Night Vision kerülhet rá, így a sisak feláldozása valódi döntés marad. Az End City és a hajó közös kincsesládájában külön sorsolással 20% az esély könyvre. Ez első játékegyensúlyi beállítás. A könyv üllőn használható. A kliens a fények és a köd számításakor a játék saját éjjellátását alkalmazza, amíg a lencse a fejen van. Nincs külön kapcsoló, szerveroldali ütemezés vagy bájitalhatás, amely felülírhatná a játékosét. Az órát, iránytűket és bővítőhelyeket félretettük, hogy egyszerű maradjon a kezelés.

**Utolsó ellenőrzés.** A generált recept, a feloldás és a jutalom egyezett. Sikeres offline `-PclientTests checkZoom` a tört görgetésre, átmenetre, határokra és újrakezdésre. A célzott `-PclientTests -Plens runClientGameTest` egyetlen elkülönített világban ellenőrizte a munkapad receptjét, az összes betöltött varázslat alkalmasságát, a könyv forrásait, az End City zsákmánytábláját, a túlélő üllőt, a fényerőt lencsecserekor, a C gombot, a kamerát és a gyorshelyet görgetéskor.

**Korlátok és következő lépés.** A próba közvetlenül a zsákmánytáblát használta. A célzás érzetéről, a nagyítás üteméről és az éjjellátás látványáról Tamás visszajelzése következik. A víz alatti ködöt, a shadereket, a VR-t és a más nagyítómodokkal való együttműködést nem próbáltuk. Teljesítménymérés nem volt.

**Recept.** Tamás elfogadta a három bőrből készült pántot és a két Eye of Ender közé tett távcsövet. Az első Eye of Ender feloldja a receptet, mert már az első portálkereséskor szükség lesz a lencsére. A tárgy és a recept azonosítója változatlan. Az adatgenerátort és a receptkönyvet együtt frissítettük.

**Későbbi külön feladatok.** A portáltól 128 blokkon belül halvány egyenes jelzéssel indulunk, a strongholdban távolságtól függetlenül türkiz útvonal kövesse a járható folyosókat. Ha ez nem lehetséges, szaggatott halvány jel vezessen át az akadályon. A kétlépcsős keresés munkáját korlátozni kell, a helyi útvonal változásait építés, bontás és robbanás után is követni kell. A sárkány becsült pályája néhány másodpercre előre folyamatosan látszódjon, mert íj nélkül is hasznos. Ezek még nincsenek a játékban.

## Előzmény · 2026. december 19.

**A második optimalizálási kör elkészült.** Hat helyi commit, változatlan modverzió és mentési formátum. A természetes termikek helyét, dőlését, méretét vagy hiányát a következő megújulásig őrizzük, mert közben csak a koruk változik. A szálanként legfeljebb 256 bejegyzés világfüggetlen. A terep és a játékban létrehozott áramlatok adatai továbbra is külön érvényesülnek.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests -Pwidow build checkWind checkCage` és JAR-ellenőrzés. A csomagból a próbák, a mentések és a privát jegyzetek kimaradtak. A korábbi szélkóddal 6400 cella 64 000 időmintája egyezett. A tartós ellenőrzés vizsgálja a ciklushatárt, az idő visszalépését és az azonos tárolóhelyre kerülő távoli cellákat is.

**Korlátok és következő lépés.** Játékindítás és teljesítménymérés nélkül. A következő rendes 6-os próbán érdemes figyelni a spirálok áttetszőségére, a kristály felhelyezésére és a kikapcsolt horgony redstone-jelzésére nyitott menüben. A kertben a szélvirágok hangváltása, a W próbában a korábban egyeztetett jelzések maradtak nyitva. Külön játékindítást ezek miatt most nem végeztünk.

### A második kör korábbi lépései

**Kikapcsolt építmények.** A nullára állított Éghorgony a menü megnyitásakor és frissítésekor olvassa a redstone-jelet. A beállított horgony jelét továbbra is minden ütemben figyeljük, így a redstone lekapcsolása azonnal visszaadhatja a mezőt. Az üres szélszív az első ellenőrzés után állapotváltozásig pihen. Eltávolításkor az inicializálást töröljük. Az offline fordítás és a kiemelt kód próbája sikerült 10 000 horgonyállapotban és 440 időzítési mintán. A valódi menüszinkront még nem próbáltuk. Következő lépés a termikek számítása két megújulás között.

**Szélvirág · hang.** Négyütemenként csak a hallgató 32×32-es cellájában hallható jelöltek közül választunk, mert távoli telepek átvizsgálására nincs szükség. Betöltés és bontás frissíti a helyi listát, a késve érkező eltávolítás az azonos helyre újonnan tett virágot meghagyja. Világváltáskor elengedjük a régi listát és hangot. Az offline fordítás és a `verifyFieldIndexTest` sikerült, a teljes és a helyi keresés távolsága 2450 helyzetben egyezett. A tényleges hangváltást nem hallgattuk játékban. Következő lépés a kikapcsolt építmények üresjárata.

**Wind Spire · rajzolás.** Lencse nélkül az indítás után rögtön kihagyjuk az oszlop rajzolását. A kristály és a felvillanás saját látótérvizsgálatot kap, a teljesen átlátszó villanások kimaradnak. A nyolc spirálszál magasságonként egyszer számolja a pulzust, a halványodást és a kapcsolási előzményt. Az offline fordítás sikerült. A szélekkel együtt 985 helyettesített esetben egyezett a látható felületek geometriája és színe. A spirál felületeinek beadási sorrendje változott, a tényleges áttetszőséget és a VR-t most nem próbáltuk. Következő lépés a sűrű szélvirágos kertek hangja.

**Lencsés áramlatok.** A szélrajzoló a ténylegesen áttetszővé kerekített, nulla alfájú felületeket kihagyja, a látható végekhez tartozó átmeneteket megtartja. A növekvő és eltűnő áramlatoknál csak az aktív részt mintavételezi. Egy függőleges oszlop kilenc szála megosztja a magasságfüggő fényerő számítását. Az offline fordítás sikerült. A korábbi rajzolóval 640 játék nélküli esetben 2 384 216 csúcspont helye és színe egyezett, 301 456 láthatatlan csúcspont kimaradt. A tényleges képkockaidőt nem mértük. Következő lépés a Wind Spire rajzolása.

**Eternal Current · helyi keresés.** A közös repülési kód egyszer 64×64-es cellákhoz rendeli a hét rögzített útvonal 1260 szakaszát. A kliens és a kopásvédelmet számoló szerver csak a közeli szakaszokat nézi, az eredeti sorrendben, így az elágazások és a kör záródása is változatlan. Az index nem tartalmaz világadatot. Az offline `verifyEternalGeometry` sikerült, a teljes és a helyi keresés 10 136 mintán egyezett, cellahatárokon és nyíló útvonalakon is. Játékindítás és időmérés nélkül. Következő lépés a szélrajzolás ismételt munkája.

### Előzmény · a párbaj rajzolása

**A párbaj rajzolásának javítása.** Az [animáció](../src/client/java/hu/kovtamas/echoesofthevoid/WidowRenderer.java) a tört ütemet dupla pontossággal adja a világ idejéhez, így régebbi világokban is megmarad a képkockák közti különbség. A két peremgyűrű ugyanazt a 86 előre kiszámított élpárt használja, világra és kamerára mutató hivatkozás nélkül. A fátyol szalagonként egyszer számolja a kilengést és a végpont magasságát. A támadás jelzését attól függetlenül vizsgáljuk, hogy a támadó látszik-e. A mozgó fénycsóvák és a két modell külön látótérvizsgálatot kapnak, mert különböző időpontokban érhetnek a képernyő szélére. A teljesen elhalványult csóvaszakaszok kimaradnak. A harc szabályai és a mentési formátum változatlanok.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests -Pwidow build checkCage` és JAR-ellenőrzés. A [checkCage](../src/gametest/java/hu/kovtamas/echoesofthevoid/CagePlanTest.java) négy világkorban 120–120 időmintát és három indulópontról 38 280 pályaminta befoglalását is ellenőrzi. A régi és az új rajzolóból kiemelt kód azonos animációs idővel 3689 szimulált esetben 4 165 284 látótérbe eső csúcspontmintára egyező pozíciót és színt adott. Az elfordított kameránál a korábban észlelt 240 és 2448 rejtett csúcspont kimaradt. A kamera mögül induló támadások látható jelzései megmaradtak.

**Korlátok és következő lépés.** Játékindítás, FPS-mérés és headsetes próba nélkül, helyettesített harci állapotokkal ellenőriztük a geometriát. A tényleges gyorsulás mértéke ismeretlen. A következő rendes W próbán az emelvény ellenőrzése mellett érdemes figyelni arra, hogy gyors forduláskor is követhetőek-e a képernyő szélén megjelenő jelzések.

### Előzmény · megidézés az emelvényen

**Megidézés az emelvényen.** Tamás első visszajelzése a párbajról „Zseniálisan jó lett!!!” A medence teteje eddig is szabad kellett legyen. Most az emelvény mind a húsz lépcsőeleme felett is ellenőrizzük az Éghorgonyt, így a félretett vagy kikapcsolt jutalommal sem indul a harc. Külön üzenet segít, a beadott tárgyak megmaradnak. Az ellenőrzés csak az utolsó felajánláskor és idézési kísérletkor fut.

**Utolsó ellenőrzés és következő lépés.** Az offline `-PclientTests -Pwidow build checkCage` sikerült. A játék nélküli ellenőrzés lefedi az emelvény alakját. A W próbába bekerült a középső és a szélső Éghorgony esete, ezeket most csak lefordítottuk. A következő W próbán az üzenetet és a horgony levétele utáni indítást is ellenőrizzük. A helyszínenként és játékosonként felvetett 24 órás várakozás még vitaindító, időkorlát nem került a játékba.

### Előzmény · a párbaj teljesítménye

**A párbaj teljesítményének áttekintése.** A szerver a résztvevőket és legfeljebb három őrt követi, az erőteret helyi indexből keresi. A kliens betöltéskor és eltávolításkor frissíti a szereplők listáját. A kód alapján a szerver átírását és a mozgás ritkább szinkronizálását nem látom indokoltnak. A játék kódja változatlan.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests -Pwidow checkCage`. A [rajzoló](../src/client/java/hu/kovtamas/echoesofthevoid/WidowRenderer.java) kiemelt képleteivel 8 388 608 világütemtől kezdve 20 ütem 120 mintájára csak 21 különböző animációs időpont jutott. Az összeadás előtt `double` típusra váltva mind a 120 megmaradt. A fátyol szalagonként állandó két értékének kiemelésekor 168 960, a két rögzített határgyűrű pontjainak előre kiszámításakor 8160 vizsgált csúcspont helye és színe egyezett. A játék látótérvizsgálatával, elfordított kameránál az egyik támadás jelzése 240, egy rövid záróhatás 2448 csúcspontot adott át teljesen a kamera mögött.

**Korlátok és következő lépés.** Helyettesített harci állapotokat vizsgáltunk, játékindítás és futásidőmérés nélkül. Elsőként az animációs idő pontosságát érdemes javítani, hogy hosszú életű világokban is folyamatos legyen a mozgás. Utána újra felhasználhatók a fátyol és a gyűrűk számításai, a teljesen átlátszó vagy a látótéren kívül eső hatások rajzolása pedig kihagyható. A jelzések láthatóságát a saját kiterjedésük alapján kell vizsgálni, mert a támadó a kamera mögött is lehet. A W és R visszajelzési pontok változatlanok.

### Előzmény · a függő ketrec első próbája

**A mélység özvegye · függő ketrec.** Tamás a négy külön lebegő lelátószigetet és az egyforma magasságban rögzített láncokat választotta. „Nehéz harc közben a talajra is figyelni.” Ezért az emelvényen kívül teljes blokkok alkotják a padlót, a bordák a burkolattal egy síkba kerültek. Az Örvényüveg saját, forgatható mintájú áttetsző blokk. A Zátonyrács és az üveg gyártható, hogy az arénát ne kelljen lebontani az építőanyagért. A ketrec alatt nincs sziget. A helyszín hegységenként külön sorsolást kap, nagyjából egynegyedes eséllyel. A kikötő és a hegyek véletlenszám-sorozata változatlan.

**Párbaj és megőrzés.** A szűk térben a repüléshez pontos forduló kell. Az Éghorgony hatását a játékos helyén bírálja felül az aktív harc, így a kívülről benyúló mező sem ad előnyt. A harc végén a saját horgony beállításai megmaradnak. A régi mozgás, rajzolás, vízvédelem, terep és próba változatlan forrása a [legacy/widow](../legacy/widow) mappában van a fordításon kívül. A régi medencék az új párbajt indítják, a már elkészült terepet nem írjuk át. A jutalom, az azonosítójával mentett medence, a zene és a verzió maradt. A W és az R a régi menetek megőrzése miatt külön `run-widow/template-cage` sablont használ.

**Utolsó ellenőrzés.** Sikeres offline `-PclientTests -Pwidow build compileGametestJava checkCage`, JAR-ellenőrzés és a másolás száraz próbája. A geometriai teszt 1257 padlómezőt, 20 lépcsőelemet az emelvénynél, az azonos láncbekötéseket és 360 mozgásirányt vizsgált. 10 000 bemeneti értékre 2506 kiválasztás jutott. A JAR-ban nincs korábbi harc, teszt, mentés vagy jegyzet. Az első W próbán a teszt még halott játékossal akart újra idézni. A tényleges újjászületéssel javított `prepareWidow` sikerült. A 2612-es seeden a természetes medence helye −1721, 82, 7095. A próbában a generált padló sík, alatta üres a tér, mind a négy bekötés Y=92. Az átnyúló horgony letiltása, a teleporthatár, a roham találata, az őrök, a lebegés átvétele, a győzelem, a jutalom egyszeri megjelenése újranyitás után és a vereség utáni újrakezdés működött. A képeken átnéztük a kupolát, a mintát és az ellenfelet.

**Korlátok és következő lépés.** Egyjátékos, egy seed. A teszt állította az életerőt, a teljes harc egyensúlyáról nem dönt. A régi medencét, a többjátékos határokat, a VR-t és a teljes elytrás-lándzsás menetet nem próbáltuk. A hiányos padló feletti leszállás és a fennakadt szigony póza a játékpróba utáni, fordítással ellenőrzött módosítás. Következő mérföldkő Tamás W próbája. Mennyire olvasható a támadás és mennyire könnyű kitérni? A záró párbajban természetes-e a mozgás, maradt-e veszélytelenül ismételhető taktika? A korábbi R visszajelzés még nyitott.

### Előzmény · a teljesítményjavítás lezárása

**Az optimalizálási kör elkészült.** A 11 kódlépést külön commitok őrzik. Az [AGENTS.md](../AGENTS.md) az új funkcióknál is kéri az üresjárat, a sok egyidejű példány és a gyorsítótárak átgondolását. A mod verziója és mentési formátuma változatlan.

**Utolsó ellenőrzés és korlátok.** Sikeres teljes offline `-PclientTests build compileGametestJava --rerun-tasks`, majd `-PclientTests checkWind build`. A [checkWind](../README.md) külön is futtatható játék nélkül. A széltérképet, az útvonalakat és a helyi mezők keresését ellenőrzi. A JAR-ban szerepelnek az új osztályok, a próbakód és a privát jegyzetek kimaradtak. Nem indítottunk játékot, a tényleges FPS, az ütemidő és a memóriahasználat változásáról nincs mérés. Teljesítménymérést Tamás külön kérésére végzünk.

**Következő lépés.** A korábban egyeztetett W és R visszajelzések maradtak soron. A következő rendes játékpróbán érdemes figyelni arra is, mennyire látható a lencsés határ forduláskor, illetve több horgony között. A közeli határon a fényátmenet kissé eltérhet, 48 blokkon túl ritkább a mintavétel, és 64 blokkon túl a szélvirágok már nem indítanak spórákat.

### Az optimalizálás lépései, a legújabbtól visszafelé

**Optimalizálás · aréna.** A kamera látóterén kívüli vízfelületek, hullámsávok és gyűrűk kimaradnak. A körök és a lábak egymáshoz érő felületei újrahasználják a közös él pontjait. Sikeres offline fordítás és játék nélküli ellenőrzés. A kiemelt víz-, gyűrű- és rúdrajzolás 161 664 pontjának helye és színe egyezett a korábbival a vizsgált pontosságon belül, a kamerák 25 447 látható vízmintája megmaradt. Az Éghorgony geometriai próbája is sikerült. A harc látványáról majd a W próbában kérjünk visszajelzést. Következő lépés az összesített build.

**Optimalizálás · élővilág.** A bálna azonos mélységű pontjai közös elmozdulást kapnak, az uszonyok és a törzs nyugalmi formája előre elkészül. A többi lakó rajzolása testrészenként új tömbök helyett ugyanazt a nyolc sarkot használja. Az offline fordítás sikerült. A kiemelt régi és új rajzolók négy modell 32 állapotában 140 672 egyező csúcspontot és színt adtak. A tényleges megjelenítés nem volt része az ellenőrzésnek. A végső build előtt még az aréna gyakran ismételt rajzolási számításai következnek.

**Optimalizálás · termikek és megfigyelés.** A szerver a ferde oszlop alatt kihagyja a biztosan kívül eső és a teljesen üres chunkokat. A hiányzó adatoknál továbbra is vár. Az azonos cellában, azonos ütemben kérdező kristályok és csizmák közösen használhatják a közeli termikeket. A világ vagy a szél állapotának változása érvényteleníti a mintát. Az offline fordítás sikerült. Helyettesített adatokkal 4672 talajvizsgálat egyezett a régivel, az ütem közbeni új áramlat, a feloldás és a világváltás is friss eredményt adott. A hálózati szinkront játékban nem próbáltuk. Következő lépés a teljes fordítás és a kiadási JAR ellenőrzése.

**Optimalizálás · több közeli építmény.** A mezőket és tornyokat változáskor 32×32-es vízszintes cellákhoz rendeljük. A mozgás, a kopásvédelem és a kristálynövekedés csak a helyi jelöltek pontos alakját ellenőrzi. Az átfedésben továbbra is a legerősebb emelés számít. Offline fordítás és a játék nélküli `FieldIndexTest` sikeres 12 000 helyen, negatív koordinátákon, méretváltás és eltávolítás után is. A valódi chunkürítési események és a többjátékos használat még ellenőrizendő. Következő lépés a szerver termikmegfigyelése és a módosítások összesített ellenőrzése.

**Optimalizálás · Inverted Peaks.** Az azonos hegységhez és világhoz tartozó elrendezést egy munkaszálon újrahasználjuk, a peremmagasságokat továbbra is chunkonként külön számoljuk. A kőzetrétegek függőleges mintavétele újrahasználja a már kiszámolt sorokat. Az üres oszlopokban is megmaradnak a hidak. Sikeres offline fordítás. A régi és az új generáló kiemelt kódja két seeden, hat hegységben, 1320 szimulált chunkban egyező blokkkiosztást és peremmagasságokat adott. A helyettesített terep és blokkállapotok nem fedik le a teljes Minecraft-generálást. Következő lépés a sok telepített mező és torony melletti mozgás.

**Optimalizálás · szélvirág.** A kamera és a légoszlop közti 64 blokkon túl nem indítunk spórákat, mert a GLOW részecskék megkerülik a játék távolságszűrését. A hang kiválasztása csak a nyerteshez készít pozíciót. A szerver újrahasználja a keresési területet és a tárgylista tárolóját, a gyorsan eső tárgyak miatt továbbra is minden ütemben friss lekérdezéssel. Az offline fordítás és a kiemelt kód ellenőrzése sikerült változó tárgyszámmal és minden oszlopmagassággal. A távoli spórák látványa és a valódi tárgyemelés játékban még ellenőrizendő. Következő lépés az új hegyvidéki terep generálása.

**Optimalizálás · Wind Spire és kristályok.** A szerver a 134 alapblokkhoz egy ellenőrzés alatt legfeljebb négy betöltött chunkot kér le. Az akadálykeresés átugorja a teljesen üres 16 blokk magas szakaszokat, a többi helyen megmarad az ütközési alakzat vizsgálata. A növekvő kristály is ezt használja. A négyütemes ellenőrzés maradt, hogy bontás és redstone esetén ne nőjön a késés. Az offline fordítás sikerült. Helyettesített világadatokon 39 386 esetben vizsgáltuk az alapkiosztást, a hiányzó blokkokat és chunkokat, valamint a függőleges akadályokat. Valódi chunkbetöltést most nem próbáltunk. Következő lépés a szélvirágok munkája.

**Optimalizálás · lencsés légáramlatok.** A kliens a szalagok előállítása előtt ellenőrzi a látóteret. A hosszú központi utak szakaszonként, közös végponttal rajzolódnak, hogy forduláskor se keletkezzen rés. A vízszintes sodrás kilenc szála megosztja a középvonal számítását. Offline fordítás után a régi és az új rajzolót játék nélkül összevetettük. Három kamerahelyről négy irányban a központi utak 101 958 látótérbe eső csúcspontmintája megmaradt, 43 sodrás pontkészlete egyezett. A tényleges megjelenítés és a VR még nincs ellenőrizve. Következő lépés a tornyok és szélvirágok ismételt blokkellenőrzése.

**Optimalizálás · széltérkép.** A 15×15 forráscella útvonalát vagy annak hiányát a forrás következő megújulásáig tároljuk, a mozgás és az erő továbbra is az adott játékütemből számolódik. A szálanként legfeljebb 1024 bejegyzés világfüggetlen. A hegyek kijelölése kihagyja az időszakos utak előállítását. Sikeres offline fordítás és kibővített `WindFieldTest`. Játék nélkül 6400 cella 64 000 időmintájában megegyeztek a korábbi és új légáramlatok, továbbá a vizsgált hegységek is egyeztek. Nem mértünk futásidőt. Következő lépés a látótéren kívüli szélrajzok kihagyása.

**Optimalizálás · lencsés határ.** A kamera látóterén kívüli mezőket és oldallapokat kihagyjuk. A kétoldalas Minecraft-felülethez egyetlen rajzolás elég, a hullámgerinc átlátszóságát a korábbi két rétegből számoljuk. Egy teljes 32-es mező alaphullámai közelről 43 008 helyett legfeljebb 21 504 csúcspontot igényelnek. A 48 blokknál távolabbi lapokon a mintavétel ritkább. Sikeres offline fordítás és játék nélküli geometriai ellenőrzés mind a négy méretre, a kamera mögött, közel és távol, a fodrok egy ciklusán át. A fényátmenet és a távoli részletek látványát még nem néztük játékban. Következő lépés a szél számítása és rajzolása.

**Optimalizálás · az Özvegy követése.** A kliens a betöltési és eltávolítási eseményekből tartja nyilván az Özvegyeket. Így a rajzoláskor elmarad a 150 blokkal kibővített tér lekérdezése, a zeneválasztáskor pedig a többi lény bejárása. A távolsági feltételek megmaradtak. Az offline `compileClientJava compileGametestJava` sikerült. A dimenzióváltást és a zeneváltást játékban még nem ellenőriztük. Következő lépés az Éghorgony mezőjének kirajzolása.

**Teljesítmény.** Tamás az erős gépén eddig nem tapasztalt szaggatást. Az [AGENTS.md](../AGENTS.md) rögzíti, hogy a szerényebb gépek teljesítményét már kódolás közben vegyük figyelembe. A mostani kódáttekintés alapján elsőként az Özvegy képkockánkénti keresését és több közeli Éghorgony lencsés határának kirajzolását érdemes felülvizsgálni. Játékot nem indítottunk. Mérés nélkül nem tudjuk, okoznak-e észrevehető lassulást. Külön mérést csak Tamás kérésére végzünk. A W és R próba következő visszajelzési pontjai változatlanok.

**Az Özvegy utolsó mozdulata és a medence.** Tamás szerint az utolsó ütéskor „egyből eltűnik a boss”, így nem érződik az átalakulás. A korábbi tíz másodperces védett időben az utolsó testtartásból indulunk. A lábak sorban behajlanak, a fátyol visszahúzódik, majd a szív a medence felé viszi a tekintetet. A 150. ticknél már a tényleges Éghorgony kerül a medencére. Az átmenet a horgony eredeti kristályát és karjait rajzolja, hogy egyetlen folytonos mozdulat legyen. Az Éghorgony kinézete és rendes működése változatlan.

**A jutalom.** Az utolsó találatkor a medence menthető állapota és ütemezett blokkfrissítése őrzi a győzelmet, mert az ellenfél kilépéskor eltűnik. A horgony egyetlen normál, helyben beállítható blokk, a megszokott szilánkköltséggel. Nem igényel üres leltárhelyet. Ha a helyét elfoglalják, másodpercenként újrapróbálja a lerakást. Régi, át nem vett győzelemnél a medence megérintése beütemezi a hiányzó frissítést.

**[Árapálymedence](tidal-basin.png) és [emelvény a horgonnyal](sky-anchor-dais.png).** A képek játék nélkül, a modellekből és textúrákból készített előnézetek. A süllyesztett blokk helyett az újonnan generált helyszíneken egy blokk magas, aranyszegélyű jádeberakásos emelvény jelöli a középpontot. A negyed- és félblokkos lépcső minden oldalról járható. Az aréna és az esés utáni visszatérés talajszintje változatlan. A W és R indítás csak a friss próbamásolatban emeli meg a régi medencét, hogy a sablont ne kelljen újragyártani. Más bejárt világokat nem építünk át a játékos építményeinek megőrzése miatt. Ott a meglévő medence is megkapja az új modellt és jutalmazást.

**Utolsó ellenőrzés.** Sikeres offline -PclientTests -Pwidow build compileGametestJava, újragenerálás és JAR-ellenőrzés. Játék nélkül ellenőriztük a húsz lépcsőelem kiosztását, három indulópontról a kristály pályáját és helyettesített világadatokkal a foglalt helyet, sikertelen lerakást és az egyszeri jutalmat. A WidowTrial most a győzelem utáni újranyitást és a helyben feloldható horgonyt ellenőrzi, de nem indítottuk el. A mozgás ritmusa, az új kezdőnézet, a lépcsőkön haladás, a tényleges mentés és a többjátékos szinkron még játékban ellenőrzendő. Következő visszajelzés a W próba után az átalakulás követhetőségéről és arról, útban van-e a medence. Az R közvetlenül a kész horgonyt mutatja.

**Vitaindító, a harcon még nem változtattunk.** Tamás szerint a bossnak használnia kellene a lebegést. Az Özvegy a saját szívét rövid időre egy helyre rögzíthetné. A körülötte kialakuló, lencse nélkül látható mezőben mindketten megállhatnátok a levegőben. A játékos eldönthetné, hogy felmegy-e a szívhez, vagy lent marad és a kifeszülő lábízületeket támadja. Visszahúzódás előtt a fény a talaj felé futna, a mező biztonságosan visszaeresztené a játékost. Így a találkozás előre megtanítaná a jutalom használatát, és megmaradna a közelharci út. Ez még nem elfogadott terv.

**Éghorgony · hatótáv és sprint.** Tamásnak tetszik a design és az animáció. A 32 blokk fölötti oldalhosszt túl erősnek érezte, nagyobb építkezéshez több horgonyt szeretne. A négy méret 8/16/24/32 blokk, a teljes ár 16/32/48/64 szilánk. Az egyenletes lépések miatt változatlanul elég a különbözetet fizetni. A régi feloldások 32-ig megmaradnak, az ennél nagyobb mező és feloldás 32-re csökken. A korábbi blokkállapotok olvashatók maradnak. Az öt gomb 30 képpont széles, hogy az angol „Off” is elférjen.

**Mozgás.** Korábban a sprint a levegőben csak a vanilla gyorsítást emelte 0,020-ról 0,026-ra, az Éghorgony 0,075-ös rásegítése változatlan maradt. Most lebegéskor a teljes vízszintes gyorsítás kétszeres, azonos fékezéssel. A kamera sebességszámításából csak a sprint szorzóját vesszük ki. A talajon álló játékos is a mezőben van, ezért a változtatás feltétele külön az, hogy a lába ne érjen talajt. A függőleges irányítás változatlan.

**Utolsó ellenőrzés és következő lépés.** Játékindítás nélkül sikeres offline build és compileGametestJava. Az árképzést minden korábbi fokozatról végigpróbáltuk. A mozgás és a látószög kiemelt metódusait helyettesített játékosadatokkal 16 állapotban, három alaptempóval ellenőriztük, a sebességarányt 100 szimulált ticken át. A tényleges kliensbeli illesztés, a gombok megjelenése és a régi mentés betöltése nem volt része a próbának. A következő R játékpróbán a sprint tempójáról és a talajra érkezéskor tapasztalt kameraváltásról kérj visszajelzést.

**Aktív Éghorgony.** Tamás az elfogadott forma mellett mozgást és lassú fénylést kért. Csak az aktív blokk közepén mozog a kristály, így a horgony karjai szilárdan állnak. Ugyanazt a csiszolt formát rajzoljuk külön, 24 másodperces fordulattal és hat másodperces lebegéssel. A mentazöld derengés kissé késve követi az emelkedést. A környezet fényereje állandó, hogy az építkezés közben ne változzon a megvilágítás. Az animációhoz nem kell lencse. A redstone letiltja az animációt is.

**Utolsó ellenőrzés és következő lépés.** Sikeres offline build és JAR-ellenőrzés. Játékindítás nélkül, a renderelőből kiemelt képletekkel egy teljes ciklus nyolcad tickenkénti mintái folytonosak. A kristály 4,45 és 14,25 közötti tartományban marad a 16 egység magas blokkban. Az aktív kristály külön kirajzolásának határa 128 blokk. A mozgást, a derengést és az inventory olvashatóságát még nem láttuk játékban. A következő R játékpróbán kérj visszajelzést Tamástól a fény erősségéről és a mozgás tempójáról.

**Éghorgony · közös térbeli modell.** Tamásnak tetszik a név, a határ és az Endben készült képeken látott forma. A külön ikon és a kocka helyén egyetlen modell van, hogy a tárgy lehelyezve is felismerhető maradjon. Három jádezöld kar és keskeny aranyszegély fogja körbe a lebegő magot. A kijelölés és az ütközés lépcsőzetes közelítés, hogy a vékony részeket is könnyű legyen eltalálni. A paletta forrása a tools/ebb.mjs.

**Ellenőrzés.** Sikeres offline build. A már leállított klienspróbából két képen ellenőriztük a nyugalmi formát. A próba az inventory képe előtt megszakadt. Az ideiglenes képkészítést kivettük a Wind Spire-próbából. Tamás kérésére az AGENTS.md rögzíti a takarékos, célzott tesztelést.

## Előzmény · 2026. december 18.

**Wind Spire · indulás az alapnál.** Tamás kérésére az épített torony feláramlása a legalsó hiánytalan réteg aljától hat, így a piramis mellett állva is elérhető. Eddig a szélszív Y-szintjétől emelt, a spirál egy blokkal feljebb indult. Most az emelés és a lencsés spirál közös kezdőszintje a szélszívhez képest 0, −1, −2 blokk. A felső határ és a sugár megmaradt, hogy a már kiépített útvonalak tovább működjenek.

**Ellenőrzés és következő lépés.** Sikeres offline -PclientTests -Pspires build runClientGameTest elkülönített világban, újranyitással. Az első próba után javítottuk a kikapcsolt állapot tesztjét. Mindhárom fokozatnál a tengelytől hat blokkra az alsó határon teljes erőt, 0,001 blokkal alatta nullát mértünk, bontás és visszaépítés során is. A mérés az erőfüggvényt vizsgálja. A piramis tövénél oldalról belépve a spirál láthatósága és az emelés érzete még kézi próbára vár.

**Sky Anchor · Éghorgony.** Tamásnak az Ebb névről az „eb” jutott eszébe. A vízióban már szereplő Sky Anchor illik a helyhez kötött építkezéshez. A mentések miatt az azonosító továbbra is ebb_core. „A lebegési működés tetszik, jó lett.” A mozgás és a Wind Spire változatlan.

**Lencsés határ.** „Ez most túl technikai, mintha bekapcsolnám a chunk borders nézetet.” A rács helyén mind a hat oldalon áttetsző hullámok futnak. A láb helyétől öt blokkon belül az Özvegy lépteit idéző fodrok erősödnek fel a határon, hogy építés közben észrevehető legyen a kilépés. Lencse nélkül továbbra is szabad a kilátás.

**Utolsó ellenőrzés és következő lépés.** Egy elkülönített offline -PclientTests -Pspires runClientGameTest sikeres, újranyitással, a vásárlás, lebegés, süllyedés, redstone és bontás ellenőrzésével. A 32 blokkos tér két képén világos ég előtt gyenge volt a kontraszt és hézagos a kör. A javítás után a build és a compileGametestJava sikerült. A végleges árnyalatokat, a kis és nagy méretet, az Endet és a VR-t még látni kell. Az R próbában kérj visszajelzést Tamástól, hogy időben észreveszi-e a határt és mennyire zavarja építés közben.

**[Obeliszkek a 6-os világban](wind-spire-gallery.png).** Tamás kérésére a működő piramis mellett mindhárom terv körbejárható. A Play.bat 6 most a WindSpireGallery mentést nyitja, amelyet az eredeti WindSpireUpdraft másolatából készítettünk. A kezdőhely mögül délre vezet a híd. A tornyok 17 blokkra vannak egymástól, a piramis szélterén kívül, működő emelés nélkül. A gyártás csak a gametest része, hogy a normál világok változatlanok maradjanak.

**Ellenőrzés és következő lépés.** Egy kliensindítás, offline -PclientTests -Pspires -PgalleryFrom prepareSpires. Újranyitás után mind a 3194 blokk a terv szerinti állapotban maradt, az út szabad, a három koronás szív inaktív, a próba központi tornya teljes erővel működik. A közös nézőpontot és a visszaállított kezdőhelyet ellenőriztük. A C hasítéka a középső nézőpontból takarásban van, a saját betűjétől érdemes megnézni. Tamás visszajelzése alapján később lehet dönteni a sziluettről. A piramis működése most változatlan.

**Széljáró csizma és Apálymag · 0.4.0-dev.** Tamás célja, hogy a bázis központi üregében elytra nélkül lehessen emeletet váltani. A [6-os próbában](../README.md#wind-spire--saját-feláramlás) négy pár erkély és négy csizma vár, a II. fokozat van felvéve. A külön WindSpireUpdraft mentés megőrzi a korábbi WindSpirePyramid világot. A piramis és három mérete marad az egyszerű építhetőség és a kisebb helyigényű feladatok miatt. Az új tárgynevek Heart of the Wind Spire és Crown of the Wind Spire, az azonosítók változatlanok. Az [építhető Void Stream és az obeliszk](WIND-ROUTES.md) későbbi tervek.

**Irányítás.** „Shift+space legyen, tehát a C opció. És e mellett a sima space is nyissa az elytra-t, amíg nem viselünk drift boots-ot.” Az ugrásbónusz megszűnt. A zuhanásvédelem a csizmához kötött a természetes termikekben, a központi emelésben és a Wind Spire-ban. Aktív termikben azonnal véd, kilépéskor új esés kezdődik. A vízszintes sodrás és a szélvirág külön mechanikája marad. A csizma levegőbeli irányítási rásegítése termikben kétszeres, nyitott szárnnyal nincs. A varázsasztalnál megszerezhető Feláramlás I–III termikben a légi lépés helyett tartott Space-re 3/6/9 blokkot emel másodpercenként. Elengedve 1,2 blokk/másodperc a süllyedés, Shifttel legfeljebb 20. Ezek első próbaértékek.

**Apálymag.** Építéshez stabilan tart a térben felszerelés nélkül is, a korábbi járható kör megszűnt. A lebegés a játékos lábának helyét nézi. A kocka határai blokkrácshoz igazodnak, lencsével látszanak. Space emel, Shift süllyeszt. A csizma nélküli szárnynyitás itt is érvényes, ezért ha lebegés közben újra Space-t nyomsz felszerelt elytrával, kinyílhat. A méret 8–64 blokk nyolcas lépésekben, csak a már feloldott legnagyobb oldalhosszhoz képest fizetendő különbség. Nincs fenntartási díj, hogy ne kelljen üzemanyagot ellenőrizni. Bármilyen redstone-jel letiltja a mezőt a beállítás megtartásával. Bontás nullázza a feloldást. A régi kilenc tárolóhely megmaradt, az üzemanyagos változatot újra be kell állítani.

**Utolsó ellenőrzés.** Sikeres offline build és compileGametestJava. Tamás kérésére egyetlen kliensindítás, -PclientTests -Pspires prepareSpires. Új, elkülönített világ, újranyitással. Ugrás mindhárom dimenzióban 1,25 blokk. Aktív torony mellett csizma nélkül 13 blokk esés után 10 életpont, csizmában 61 blokk után 20. Sima Space és Shift + Space szárnynyitása a megfelelő felszereléssel, légi lépés, mindhárom Updraft sebessége, lassú és gyors süllyedés sikeres. Az Apálymag vásárlás, elégtelen készlet, különbözeti fizetés, lebegés, ereszkedés, redstone és újralerakás ellenőrzése is sikerült. A menüképet átnéztük. A JAR-ban nincs próbakód vagy privát jegyzet.

**Korlátok és következő lépés.** A természetes termiket csizmával, a varázsasztal ajánlatait, a lencsés kockahatárt, a régi Apálymag betöltését, a külön szervert és VR-t most nem próbáltuk játékban. A 6-os világban az esési sérülés a mérés után kikapcsolt állapotban maradt. Tamás visszajelzése következik az erkélyek megközelítéséről, a WASD-ról és az R próbában a lebegésről. A további tényleges játékindításokat csak a szükséges ellenőrzésekre használjuk.

**Inverted Peaks · [Hívás](../music/hivas.mp3) · külön dallampróba.** Mivel az első két felvétel Tamásnak hasonló élményt adott, a teljes harmadik darab mellé készült egy másik, 42 másodperces zenei ötlet. A cselló és a pengetett hang külön kíséret nélkül adja át egymásnak a dallamot. Így összehallgatható, hogy a kitartott emelkedést körülvevő gazdagabb harmóniák vagy a magukra hagyott szólamok állnak-e közelebb a keresett hangulathoz.

**Ellenőrzés és következő lépés.** A rövid próbát végighallgattuk. A két új felvétel MP3 és FLAC formában dekódolható. A közös visszhangkezelés módosítása után mindkét újragenerált WAV mintánként egyezett a hozzá tartozó FLAC-kal. A játékban továbbra sincs változás. A következő lépéshez Tamás visszajelzése kell arról, melyik felvételben volt számára személyes pillanat.

**Inverted Peaks · [Még itt vagyok III](../music/meg-itt-vagyok-iii.mp3).** A második változat Tamásnak kicsivel jobb volt, összességében mégis hasonló élményt adott. „Van benne néhány olyan lépés, tipikusan mélyről magasabbra, amiben már megcsillan valami szikra (pl a legelején).” Az első felugrás után a cselló tovább tartja a felső hangot, alatta megváltozik a harmónia. A pengetett dallam oktávugrásból indul, és önálló, ringó ritmust kap. A középrész más hangnembe tér ki, hogy a visszaérkezésnél újra súlya legyen a kezdő hangköznek. Az utolsó halk szóló után a cselló visszaidézi a nyitást.

**Ellenőrzés és következő lépés.** Az új zenét végighallgattuk, majd a cselló magas belépéseinél ritkítottunk a pengetéseken. Az átdolgozott részeket újra meghallgattuk. A két 122 másodperces, 44,1 kHz-es sztereó export dekódolható. A FLAC mintánként egyezik a 24 bites WAV-val. Az MP3 hangossága −17,0 LUFS, valódi csúcsa −3,8 dBTP. A korábbi változatok és a játék változatlanok. A meghallgatás kérdése, hogy az első emelkedésen túl is megmarad-e a személyes hang.

**Inverted Peaks · [Még itt vagyok II](../music/meg-itt-vagyok-ii.mp3).** Az első változatban Tamásnak tetszett a hangszerelés, a hossz és az, hogy a mély szólam az utolsó dallam előtt elhalkul. A két dallamot túlságosan szerkesztettnek érezte. „De még hiányzik belőle a Lélek.” Az új cselló- és pengetett dallam közös ritmusát egy ének nélkül is elképzelt kérés adja. „Még… még egy kicsit. Hadd legyek én.” A cselló kétszer indítja ugyanazt a hangot, majd felugrik és visszahajlik. A pengetett szólam a végén visszaveszi ezt a kezdést, és most először végigmondja a kérést. A vonó nyomása, a hangok közti átcsúszás és a szünetek hossza a mondat hangsúlyait követi.

**Ellenőrzés és következő lépés.** A második változatot végighallgattuk, két zárlatot is összevetettünk. A halk, félhangos visszalépést tartottuk meg a feloldás előtt. A 122 másodperces, 44,1 kHz-es sztereó MP3 és a helyi FLAC teljesen dekódolható. A FLAC mintánként egyezik a 24 bites WAV-val. Az MP3 hangossága az elsőével azonos (−16,9 LUFS), valódi csúcsa −2,6 dBTP. Az első felvétel megmaradt. A játék változatlan, játékpróba nem volt. Tamás meghallgatása után derül ki, személyesebbnek érzi-e valamelyik dallamot, és hol maradt még idegen. Csak a végleges változat kerülhet játékba.

**Inverted Peaks · [Még itt vagyok](../music/meg-itt-vagyok.mp3) · első meghallgatás.** Tamás önállóan is hallgatható, személyes zenét kért, a korábbi daraboktól függetlenül. A mély csellószólam fölött először csak néhány hang szólal meg. A hárfával lágyított csembaló 0:34 körül bontja ki a saját dallamát. Az énekszerű távoli szólamok 1:06 körül előrelépnek, majd 1:38 után szinte magára marad a pengetett dallam. Így a végén egészen közelről hallatszik, ami kezdetben alig volt kivehető. A Necropolis befejezése a hangszínhez és az elcsendesedéshez adott támpontot. A kotta új.

**Ellenőrzés és következő lépés.** Mindkét keverést végighallgattuk. A másodikban szelídebbek a kiugró pengetések és halkabb a vonósok visszhangja. Az [előállítás](../tools/still_here/README.md) üres mintatárral is azonos WAV-ot adott. A 122 másodperces, 44,1 kHz-es sztereó MP3 és a helyi FLAC teljesen dekódolható. A FLAC mintánként egyezik a 24 bites WAV-val. Az MP3 mért hangossága −16,9 LUFS, valódi csúcsszintje −3,4 dBTP. Tamás kérésére csak a végleges változat kerülhet játékba. Most a mod és a mentések változatlanok, játékpróba nem volt. A következő döntéshez az a fontos, hogy a halk befejezésben megszólal-e az a személyes hang, amelyet Tamás keres.

**Wind Spire · lépcsőzetes alap és szélkristály.** Tamás három elrendezést próbált ki, a harmadik, beaconre emlékeztető, lekerekített sarkú piramisformát választotta. A tartós, nagy hatótávú feláramlás így érezhető beruházás. Minden fokozat felső része az 5×5-ös, 12 éterkőből álló gyűrű a szélszívvel. A második és harmadik fokozat ennek a szintje alá egy-egy tömör 7×7-es és 9×9-es réteget igényel, a négy sarok mindkettőn kihagyható. A minimális költség 12, 57, illetve 134 éterkő. A szél szabad útját a szélszív fölött vizsgáljuk, így a gyűrű talajszintbe süllyeszthető. A korábbi 40/100/200 blokkos emelési fokozatok megmaradtak.

**Recept és látvány.** Tamás a négy Gravitite Shard gyémántmintájában középre rakott Tide Pearl receptet választotta. A szélkristályt (Gale Crystal) jobb kattintással szereljük fel, üres kézzel visszavehető és az építmény bontásával is visszajár. A szerkezet ezzel aktiválódik, és a kristály állapota a szélszívvel mentődik. A felszerelt kristály a kikapcsolt szerkezet fölött is lebeg. A szilánk új felhasználása a felfedezésnek és a későbbi kristálytermesztésnek ad további célt. Az End épített spiráljában a fiatal természetes termik türkiz, mentazöld és lime színei jelennek meg, mert Tamás szerint az ibolyás-magenta sáv nem illik a tájhoz. Az Overworld és Nether korábbi palettája érvényes.

**Próba.** A `Play.bat` 6-os menüpontja külön WindSpirePyramid mentésben indul. Az eredeti WindSpire világ megőrzése miatt új nevet kapott. A leírás a [README](../README.md#wind-spire--saját-feláramlás) fejezetében található. A régi, egyszintes tornyok az új rétegek és kristály felszerelése után adják a megfelelő emelést.

**Ellenőrzés és következő lépés.** Sikeres offline `jar compileGametestJava`, `-Pspires prepareSpires`, `-Pcrystals runClientGameTest` és `-Pmigration runClientGameTest`. Az első klienspróba észrevette, hogy az ismételt használat az üres másik kézen át kivette a kristályt. A javítás után a felszerelés egy tárgyat fogyasztott, az ismételt kattintás megőrizte a kristályt, és az üres kézzel végzett kivétel egy darabot adott vissza. Mindhárom dimenzió, a besüllyesztett szerkezet három fokozata, a hiányos alapréteg miatti visszaváltás, a redstone, a lezárt tengely, az ugrás, a leszállás, az elytra és az újranyitás működött. A kristályfarm próbáján a szélszív kibányászásakor a felszerelt kristály is visszajárt. Az End új palettáját képen ellenőriztük. A nyolc korábbi próbavilág és két sablon külön másolata megnyílt, a győzelmi állapot egyezett. A kiadási JAR-ban az új tárgy, recept és textúra szerepel, próbavilág vagy privát jegyzet nincs benne. A következő játékpróbán az End spiráljának színe és a maximális fokozat tényleges survival anyaggyűjtési ideje vár visszajelzésre. A 15–25 perces becslést ismert lelőhelyek feltételezésével adtuk, időmérés és headsetes próba nélkül.

## Előzmény · 2026. december 15.

**R próba és a szellembálna távoli hívása.** A [Play.bat](../Play.bat) R pontja a W sablonból külön EbbReward másolatot nyit. Az első belépéskor a harcra kész medence átvehető jutalomra vált, a játékos 64 gravititszilánkot és a perem ellenőrzéséhez lencsét kap. Így a normál átvétel harc nélkül próbálható. A W és a sablon változatlan. Tamás a bálna hátterét gépiesnek, a hívást földinek érezte. A kilenc másodperces változatban a szabályos lebegést egymástól független, énekszerű hangfoszlányok váltották fel. A visszhang megelőzi a mély szólamot.

**Ellenőrzés.** Az R beállításaival az offline `jar` sikerült, a `copyWidowTrial` feladatot csak `--dry-run` módban ellenőriztük. A teljes hangot meghallgattuk, az OGG csúcsa −2,6 dB. Játékindítás nem történt. A következő próbán az R első belépését, az átvételt és a bálna hangját kell ellenőrizni.

**A szellembálna új hangja.** Tamásnak túl fizikai volt a csobbanás, a hívást hosszabban, éterikusabban képzelte el. A 7,6 másodperces válaszban a mély, hajlított hangot lassan szétúszó, énekszerű felhangok kísérik. A hang a bálnát követi, hogy a lovas a lecsengést is hallja. A teljes felvételt meghallgattuk, dekódolt csúcsa −2,7 dB, az offline `jar` fordítás sikerült. Játékindítás nélkül a hangerő és a térbeli követés ellenőrzése a következő lovaglásra maradt.

**Önálló Apálymag és bálnaválasz.** Tamás építkezéshez, külön torony és látható adagoló nélkül szeretné használni a jutalmat. Az azonos tárgyazonosítójú blokk tetején járható kör jön létre. Kilenc rekesze van, választható a kikapcsolás és három hatósugár. A 8/16/32 blokkhoz 120/60/30 másodperc tartozik szilánkonként. Csak a viselt lencse mutatja a vékony peremet, így középen szabad a látótér. A korábbi szélszívekből kivehető a régi jutalom. A bálna sikeres emelését külön szintetizált vízhang és mély válasz jelzi. A legutóbbi két zenét Tamás később újra szeretné gondolni, most változatlanok.

**Ellenőrzés és következő próba.** Az offline `-PclientTests jar compileGametestJava` sikerült, a módosított JSON-fájlok olvashatók, a bálnahang 3,35 másodperces, csúcsa −3,4 dB. Tamás kérésére játékindítás nem történt. A menüt, fogyasztást, mentés utáni állapotot, lencsés peremet és a lovaglás közbeni hangerőt még játékban kell ellenőrizni. A [kezelés](../README.md) leírja a guggolás és a kifogyás hatását.

**Inverted Peaks · két új zene.** Tamás próbáján a nehézség bevált, de elytrával könnyű elhagyni a harcteret. A harc határain most nem változtattunk. A magas dallam súlya miatt a *What the Sea Remembers* az eredeti cselló és tempó felett új, felfelé ugró és félhangot visszalépő témát kapott. A *Returning Tide* eredeti hangfájlja és hangeseménye megmaradt. Az Özvegynek eddig nem volt önálló zenéje. A *The Drowned Waltz* a közös dallamkezdetet váltakozó lüktetéssel, dobokkal és szintetizált kórussal idézi fel. A kliens a játék saját zenelejátszójában vált, így a tájzene nem szól alatta. Egy rövid kirepülés alatt a már elkezdett darab folytatódhat, amíg az Özvegy aktív.

**Ellenőrzés és következő próba.** Az offline `jar` fordítás sikerült. A két új OGG dekódolható, részleteiket meghallgattuk. A tájzene 156 másodperc, −17,4 LUFS, a harci zene 120 másodperc, −17,6 LUFS. Tamás kérésére játékindításos teszt nem futott. Még ellenőrizendő a váltás idézéskor és a harc végén, a hosszabb harc alatti ismétlés és a hangerő a játékhangok mellett. A [README](../README.md) tartalmazza mindhárom meghallgatási parancsot.

**W próba · íj és nyilak.** Tamás kérésére Power V-ös íj került a 6-os gyorshelyre, két 64-es köteg nyíl a leltár első sorába. A korábbi kiosztást és a már elkezdett meneteket megőriztük. A külön `run-widow/template-bow` sablon miatt a korábban elkészített próba mellett is az új felszereléssel indul a W. A `-PclientTests -Pwidow prepareWidow` sikeres volt, az újranyitás után az íjat, a varázslatot és mindkét köteget is ellenőriztük. A `copyWidowTrial` elkülönített célmappába másolt játékosadata egyezett az ellenőrzött sablonéval. A harc hangolása változatlan. Az íjjal elérhető tényleges nehézség a következő játékpróbán értékelhető.

**0.4.0-dev · A mélység özvegye és az első győzelem előtti szélcsend.** A [Play.bat](../Play.bat) W menüpontja előkészített, győzelem utáni, normál nehézségű túlélővilágot másol. A [kezelés és a rajthely](../README.md) a README elején van. A korábbi [átadó](INVERTED-PEAKS-BOSS.md) történeti javaslat. Tamás még nem játszotta a mostani változatot.

**Döntések és indokok.** Tamás a második látványtervet választotta. A mélytengeri, fátylas alak az Inverted Peaks álomszerűségének nyugtalanító oldalát képviseli. „Szerintem legyen opcionális. Lehet úgy is, de lehet repülés nélkül is”. A találati felületek ezért a földről is elérhető lábakon, a fejen és a szíven vannak. A közelharci ütemezés, a 380 életpont és a három szakasz első hangolás. Tamás a Wither nehézségét kéri a megadott felszereléssel. A folyamatban lévő harcot nem mentjük el. A medence négy külön jelzővel őrzi a felajánlásokat, így vereség után nem kell újra gyűjteni. Egy további érték őrzi az át nem vett Apálymagot, ezért a jutalom nem eshet a voidba. Az alap Wind Spire építhető maradt, a kivehető mag az építéshez ad tartós járószintet.

**Víz és mozgás.** „Ez viszont valamilyen módon látszódjon a harc közben, ne csak az legyen hogy megfogott lent valami.” Az alsó vízréteg, a lépések fénykörei és a támadások jelzései felszerelés nélkül látszanak. A 44 blokk sugarú aréna alatt Y=70-en fog meg a víz, rövid idő után visszavisz a medencéhez. A védelem a győzelem után 200 ütemig marad. A játékos mozgásának lefelé eső részét a SurfaceMixin vágja le. Minecraft-verzióváltásnál az Entity.collide hívást és az esési sérülést ellenőrizzük. A sziklákon a boss kijelölt ívet követ. Új terep generálásakor kerül a hegységbe a medence. A frissítés nem épít a már bejárt területre.

**Szél.** Az első győzelem feltételét a vanilla sárkányharc adja. A megfigyelés, a repülés, a kopásvédelem, a lencse és a növekedés azonos aktív szélmezőt kap. Az útvonalak számítása megmarad, mert a hegységek elhelyezése épít rá. Az épített tornyok és a bálna ajándéka külön működnek. A régi 1–4-es és 7-es próba győzelem előtti mentés, ezért ott most nincs természetes szél. Az 5-ös és a W győztes világ. Az újonnan előkészített repülési és hegyvidéki próbákat a tesztben tényleges sárkánygyőzelem előzi meg.

**Utolsó ellenőrzés.** Sikeres `build -PclientTests -Pwidow prepareWidow`. A 2612-es seeden a természetesen generált medence −1721, 81, 7083. A négy hozzávaló, az újratöltött felszerelés, a jobb kattintás, a lencse nélküli modell, a víz, a gyalogos kardtalálat, a magasból esés és a visszatérés működött. A kliensből indított találat 380-ról 370-re vitte az életpontokat és megjelölte az ízületet. A támadás után a próba 15,43 játékos-életpontot mért. A szívtalálat megszakította az áradást. A mászás, a győzelem, a teli leltár, az újranyitás utáni egyszeri jutalom, a toronyba illesztés, a járószint, a guggolás, a kivétel, a kettős megidézés elutasítása és a vereség utáni ismétlés is kapott próbát. A sablon a harc előtti állapot. A W és 9 választást külön mappában helyettesített Gradle-hívással, a W futtatási sorrendjét száraz futtatással ellenőriztük.

A `-Pcurrents` először túl korán építette a távoli platformot. A célterület betöltésének kivárása után sikerült a feloldás mindkét oldalon, a körözés Y=200 fölé, az állandó és az időszakos sodrás. A `-Pwhale` a győzelem előtt csak a kért termiket találta. A `-Pspires` külön igazolta az alap Wind Spire működését a győzelem előtti Endben, a Netherben és az Overworldben. A `-Pmigration` a nyolc korábbi tartós próba és a sárkányos sablon külön másolatát betöltötte, és a győzelmi állapot egyezett. A kiadási JAR-ban nincs próbavilág, tesztkód vagy privát jegyzet.

**Korlátok és következő lépés.** Egyjátékos Fabric, egy seed, shader és headset nélkül. Az automata a fázisokat életpont-beállítással gyorsította, álló helyzetben időnként gyógyította a játékost. A lándzsa varázslatait ellenőriztük, a teljes lándzsás és elytrás harcot nem. Kilépés előtt a vízről vissza kell jutni szilárd talajra. Az aréna határán túl nincs védelem. A következő mérföldkő Tamás W próbája. A Witherhez képest mekkora a kihívás, lencse nélkül látszik-e már fentről a víz és a lábak jelzése, működik-e a gyalogos küzdelem, van-e veszélytelenül ismételhető taktika?

### Előzmény · a kikötők és a bálna jelzése

**0.3.6-dev · Az Eternal Current kikötői és a bálna jelzése.** A [Play.bat](../Play.bat) 5-ös pontja már győztes világ, a 9-es az első győzelem előtti állapot, az 1-es a hegyvidék. A [kezelés](../README.md) és a [játékosi tapasztalatok](PLAYTESTS.md) frissültek.

**Kör és kikötők.** A türkiz gyűrű több mentazöld és sárgászöld szálat kapott, hogy könnyebb legyen megkülönböztetni a leváló ibolyás ágaktól. A sodrás változatlan. Az utolsó szakaszon a fény az ívig ér, miközben az erő fokozatosan elengedi a sikló játékost. A hat külső ághoz hat külön kikötő tartozik, mert az ellentétes irányú utak végei 156 blokkra vannak egymástól. Mindegyiknek 69 blokk átmérőjű kör alapja van, az Y=94-es padlóba rakott nyilak a haladási irányt jelzik. A középvonal szabadon átrepülhető. A természetes, időszakos áramlatokat ez nem érinti.

**Mentés.** A vanilla első győzelme oldja fel az építést. Az akkor betöltött részek és a később meglátogatott végpontok azonos módon készülnek el, ütemenként legfeljebb három chunkban. Így nem kell a sárkány halálakor távoli terepet betölteni. A régebbi győztes világokban is működik. Csak levegőt töltünk ki, az ott álló játékosnak is helyet hagyunk. A kész jelzés magával a chunkkal mentődik, hogy a sárkány újraidézése és a terület újranyitása megőrizze a játékos átalakításait.

**Bálna.** Az állandó feliratot és az üres csíkot egy színes vagy szürke farokúszó váltja a regenerálódás mellett. A szám a hátralévő másodperceket mutatja. A várakozás letelte után is szürke marad az ikon, ha ezen az úton már kértünk emelést. A leltárban a rövid súgó az effektoszlopot követi. A keskeny töltésjelző az ugrás nyomva tartásakor jelenik meg, a teljes töltés felvillan és megszólal. Az egy út és három perc korlát változatlan.

**Legutóbbi ellenőrzés.** December 14-én a `-Pwhale` klienspróbában ellenőriztük az ikont, az egérrel előhívható súgót, a töltést, a számlálót, az újrafelszállást és a várakozás mentését. A `-Pharbours` próbában a győzelem előtt üres volt a végpont, utána mind a hat kikötő elkészült. Az előre lerakott blokk megmaradt. Az egyik hazatérő ág pereméről rakéta nélkül sikerült elindulni. A bontási próba először betöltetlen területre küldött parancsot. A javított próba ellenőrizte a tényleges bontást és az üres helyet újratöltés után is.

Mind a nyolc tartós próba és a sárkányos sablon megnyílt külön másolaton. Ugyanazon a végponton a FirstVictory másolatán levegő, az EternalCurrent másolatán árapályüveg volt. December 15-én ismét sikeres volt a `build -PclientTests compileGametestJava`. A 0.3.6-dev JAR tartalmazza a kikötőket és mindkét ikont. Tesztkód, mentés és privát jegyzet nem került bele.

**Korlátok és következő lépés.** Egyjátékos Fabric, egy seed, shader és headset nélkül. A hat helyszínen a középvonalat ellenőriztük, a felszállást egy kikötőnél próbáltuk ki. Korábbi építmény megszakíthatja a burkolatot, mert a meglévő blokkokat meghagyjuk. A következő bejárásnál a kör színéről, a leszállásról és a bálna jelzésének feltűnőségéről kérjünk visszajelzést. A szellemboss tervezése külön beszélgetésben folytatódik.

**[Az Inverted Peaks szellembossa · átadó az új beszélgetéshez](INVERTED-PEAKS-BOSS.md)** külön jelöli Tamás felvetéseit és a még nyitott javaslatokat. Az első tervezési kérdés a jutalom szerepe a Wind Spire építésében.

### Előzmény · a hajógyár lakói, járás és receptkönyv

**0.3.5-dev · A hajógyár lakói, járás és receptkönyv.** A [Play.bat](../Play.bat) meglévő mentései használhatók. A [kezelés és a lencse receptje](../README.md) és a [játékosi tapasztalatok](PLAYTESTS.md) frissültek.

**Hajógyár.** A félkész hajó fedélzetén és a két pallón három helyhez kötött hajóács dolgozik. Az árbóc és a járófelületek alapján jelennek meg, hogy a már bejárt hajógyár is életre keljen, de a régi, hajó nélküli terepen ne álljanak a levegőben. A munkapontok azonosítója állandó. A megjelenéshez lénymegjelenés és ép munkafelület kell. A bálna az utasát gyógyítja, a szárny javítása a hajóépítők mestersége. Egy gravititszilánkért teljes javítás jár, mert a helyi kristály újratermeszthető, és így hazafelé is érdemes kikötni. A jobb kattintás ajánlatot mutat. A fő kézben tartott elytrával lehet választani, egyébként a sérült viselt pár az első. A szerver megerősítéskor ellenőrzi a távolságot, rálátást, tárgyat és fizetséget. Csak az eredeti tárgy sérülését törli, így megmaradnak a komponensei.

**Látvány.** A négyütemű lépés és a rák váltott háromlábú támasza a megtett úthoz igazodik. A térd, a lábfej és az olló külön mozog. A modellek mélységírással rajzolódnak, a fedőrétegek eltérő síkra kerültek a forduláskor bevillanó felületek miatt. A lencse felszereléstextúrája a játék 64×32-es kiosztását követi, így a szem elé kerül. A tekintetvédelem változatlan.

**Receptkönyv és sárkány.** A kiválasztott próbamappa nevéhez kötött belépési esemény a mod összes munkapados receptjét feloldja, így régebbi világban is lehet kísérletezni. A játékos receptszűrőjét meghagyjuk. A második győzelem már a kívánt módon működött. Külön próbát kapott, hogy a kapu emelésének visszatérése később se indítsa újra a körutat.

**Legutóbbi ellenőrzés.** Sikeres `build -PclientTests compileGametestJava`, az 1-es és 9-es indítás Gradle-feladatainak száraz futtatása és három klienspróba. A `-Prematch` négy kristállyal újraidézte a sárkányt, a két győzelmet parancs gyorsította. A kör és az ágak kezdőideje végig állandó maradt. A `-Pspirits` próbán feloldódott hét recept, leltárképen ellenőriztük a szemüveget, járás közbeni képpárokon mindkét állatot. A `-Pshipwright` próbán jobb kattintás, hiányzó fizetség, megszakítás, kicserélt elytra elutasítása, névmegőrzés, 122-ről 432-re javítás egy szilánkért, ép tárgy és újranyitás után három hajóács. A nyolc korábbi próba és a sárkányos sablon külön másolata betöltődött. Az InvertedPeaksIV másolatán mindhárom munkás és mind a hét recept megjelent a klienspróbában. A JAR-ban nincs mentés, tesztkód vagy személyes jegyzet.

**Korlátok és következő lépés.** Egyjátékos Fabric, egy seed, shader és headset nélkül. Képkockákat ellenőriztünk, minden nézetből folyamatos mozgást és többjátékos használatot nem. A következő bejáráson a talajfogás természetességéről, a felületek stabilitásáról és a javítás áráról kérjünk visszajelzést.

### Előzmény · az első győzelem és a hegyvidék élővilága

**0.3.4-dev · Az első győzelem és a hegyvidék élővilága.** A [Play.bat](../Play.bat) 9-es pontjának sablonja elkészült. Minden indítás külön, megőrzött másolat, így a győzelem tetszőleges alkalommal újrajátszható a korábbi utak felülírása nélkül. Az 1–8. menüpont ugyanazokra a világokra mutat. A [kezelés](../README.md) és a [játékosi tapasztalatok](PLAYTESTS.md) frissültek.

**Az első győzelem.** A próbában a sárkány a kilátó előtt lebeg 1 életponttal. Mind a tíz kristály hiányzik. Töltött Quick Charge III-as nyílpuska, 64 darab hétcsillagos rakéta a másik kézben, felvett elytra és Echo Lens. A távolabbi, magasabb kilátót a képek alapján választottuk, hogy a teljes oszlop egy nézetbe férjen. A valódi győzelmet továbbra is a játék állapota jelzi. A szigeten a középső spirál 64 ütem alatt ér fel, a kör utána 100 ütem alatt egyetlen irányban zárul be, majd a három ág mindkét sávja 120 ütem alatt fut kifelé. A kör és az ágak szalagjainak erősödését és sodrását ugyanaz a függvény adja. Az Echo Lens a vanilla gaze_disguise_equipment címke része lett. Így a tekintet elleni védelemhez nem kell módosítani az Enderman viselkedését, és nincs képernyőmaszk.

**Bálna.** Az ugrás 24 ütemig tölt, a szerver fogadja el a kérést. Teljes töltésnél világos felvillanás, csengés és részecskék jelzik az indulást. Egy sikeres kérés jár utanként, a 3600 ütemes várakozás a játékossal mentődik. Ezzel az azonnali visszaszállás sem ad új kérést. A bálna legfeljebb 60 fokot néz oldalra mindkét irányban. A szabad út keresésénél elsőbbséget kap a kisebb forduló, hogy megmaradjon a lassú úszás és a 17,5 másodperces megközelítés. Ha nincs hely, a gomb felengedése után újra lehet próbálni.

**Élővilág.** Két saját, passzív szárazföldi lény külön mozgással és modellel. A benépesítés a játékos közelében, betöltött terepen működik, így a régi hegyekre is vissza lehet menni. Fajonként helyi létszámkorlát van, a felszíni és fedett élőhely eltér. Új tárgyat vagy kötelező harcot egyelőre nem vezettünk be. Az [Apályjáró](VISION.md#az-apályjáró--vitaindító) egy lehetséges, önként vállalható találkozás. A jutalom a magasban építést segítené, ezért a rendes szélszív elkészítése független maradna tőle.

**Legutóbbi ellenőrzés.** Sikeres `-PclientTests -Pdragon prepareDragon`, majd `build -PclientTests -Pdragon runClientGameTest`. A két végső próbán az újranyitott mentésben egyetlen lövés után megnyílt a kapu. A kliens a győzelem előtti állapotot és a 32., 102., 160., 205. és 290. ütemet rögzítette. A geometriai próba ellenőrizte a sorrendet, a teljes kört, az ágakat és az irányokat. A játék beépített tekintetvédelmi feltételét a felvett lencsével ellenőriztük. A menü választásait külön másolaton helyettesített Gradle-hívással, a tényleges másolási feladatot kétszer, eltérő célmappával ellenőriztük. A nyolc korábbi próbavilág és az új sablon másolata megnyílt az új kóddal. A JAR-ban nincs mentés, tesztkód vagy privát jegyzet.

A `-Pwhale` klienspróbában a rövid töltés törlődött, majd a csík megtelt, az irányeltérés kb. 14° volt. Működött a körözés, leszállás, siklás, az újbóli felszálláskor a várakozás és mentés után a hátralévő idő. A `-Pspirits` első próbáján hiányzott a csalogatási távolság attribútuma. Javítás után mindkét lény természetesen megjelent békés módban a megfelelő élőhelyen, a mentés újranyílt. A kliensképeken ellenőriztük a két modellt és a töltésjelzőt.

**Korlátok és következő lépés.** Egy seed, egyjátékos Fabric, headset és shader nélkül. A szárnyvégre eső találat nem biztos, hogy sebzi a sárkányt. A teljes három perc kivárását, a hang érzetét, az állatok hosszú távú eloszlását és a többi moddal való együttműködést ebben a körben nem mértük. A következő bejáráson a spirál és a kör elkülönüléséről, a bálna válaszáról és a találkozások gyakoriságáról kérjünk visszajelzést. A főellenség és a jutalom külön megbeszélendő.

### Előzmény · negyedik hegyvidéki próba

**0.3.3-dev · Inverted Peaks, negyedik játékpróba.** A [Play.bat](../Play.bat) 1-es pontja az előkészített `run-yard/saves/InvertedPeaksIV` világot nyitja. A 2–4. pontban a korábbi hegyvidéki mentések érhetők el. A rajthely maradt, így összehasonlítható a két legutóbbi látkép. A [harmadik bejárás](PLAYTESTS.md) után megtartottuk a híd főívét, a hegyek léptékét, az indákat és a *Returning Tide* zenét.

**Hajógyár.** Minden új hegycsoportban egy helyet kap a félkész hajó. Az egyforma oldalstégek helyére két különböző ívű munkajárda került. A nyitott bordák, a gerinc és az emelők oldalról is megmutatják, hol tartott az építés. A kis szigetek oldalán megszakadó gyöngyházréteg és néhány rövid inda töri meg a nagy lila felületet. A bejárt chunkok változatlanok maradnak.

**Emelés a bálnától.** Egy másodpercig nyomva tartott ugrással kérhető. Saját termik indul akkor is, ha a közelben van már egy másik, így egy elhaló termik sem rövidíti meg a fuvart. A bálna 48–60 blokkra keres szabad utat és felszállóhelyet. Ha nincs ilyen, később újra lehet kérni. Az út 350 játékütem, a kör sugara 9,5 blokk. A bálnát a szél nem sodorja. Leszállás után visszaúszik a parthoz, közben kerüli az áramlatokat. A termik alapból 150 másodpercig él, hosszabb körözéskor a teljes erejű szakasza nyúlik meg, hogy leszállás után is maradjon idő emelkedni. A közös széladatokat használja a lencse, a repülés és a kristálynövekedés. Az életregeneráció maradt, az elytrajavítás egyelőre felvetés.

**A void pereme.** A szerver a ferde oszlop teljes szélességének vetületét vizsgálja a már betöltött terepen. Szabad vetületnél Y=0, akadálynál Y=12 a kezdet, az első húsz blokkban erősödik az emelés. A felső határ Y=235 maradt. Hiányos terepadat mellett az alap Y=12 érvényes az első biztos döntésig, hogy távoli termikek miatt ne kelljen chunkokat betölteni. A döntés az oszlop élettartamáig megmarad.

**Legutóbbi ellenőrzés.** Sikeres `build -PclientTests -Pyard prepareYard`, valamint a `-Pwhale` és a `-Pcrystals` klienspróba. A 2612-es seeden a hajógyárat két nézetből ellenőriztük, a magas és a mély átrepülés végén Y=108,56 és 40,03 volt. Siklásból sikerült a ráérkezés, a regeneráció és az emeléskérés. A termik 47,99 blokkra indult, a körözés után Shifttel le lehetett válni és elytrával emelkedni. A bálna elhagyta az oszlopot, a termik újranyitás után is megvolt. Y=8-on volt emelés a szabad oszlopban, a ferde oszlop szélén egyetlen blokk is kizárta a mély indulást. A kristály növekedése, szünete és aratása működött. A három régebbi világ másolata betöltődött, az új másolatán újraéledés után is ép szárny és csizma volt a rajthelyen. A menü minden ágát és a JAR tartalmát ellenőriztük.

**Korlátok és következő lépés.** Az időbeli lecsengést számított időpontokkal ellenőriztük. A fuvar közbeni kilépést, a többjátékos használatot, a VR-t és a shadereket külön nem próbáltuk. A következő bejáráson a hajógyár olvashatóságáról, a fuvar tempójáról és a leszállásról kérünk visszajelzést. A magas dallamról és a szárny javításáról ezután érdemes dönteni.

### Előzmény · harmadik hegyvidéki próba

**0.3.2-dev · Inverted Peaks, harmadik játékpróba.** A [Play.bat](../Play.bat) 1-es menüpontja az előkészített `run-range/saves/InvertedPeaksIII` világot nyitja. A [kezelés és a korábbi mentések](../README.md) ugyanott találhatók. A 2-es és a 3-as a korábbi két hegyvidéki próba. A régi indítók nevei lent történeti hivatkozások. A korábbi próbák mentései a helyükön maradtak. A harmadik indulópont hátrébb és feljebb került, a 22 chunkos látótávolság együtt mutatja meg a belső tenger két partját.

**Lépték és élet.** A [második bejárás](PLAYTESTS.md) után a biom sugara 394-ről 566 blokkra nőtt. Az öt további hegy eltérő arányokkal és sziklaprofillal épül. A szomszédos hegységek és állandó útvonalak előtt elvékonyodnak a külső gerincek. A híd vízszintesen kanyarodik, középen megemelkedik. Az egységes lila falat zátonykő, üledékrétegek és mászható éginda tagolja. Az első képeken túl sok szál takarta a hegyet, ezért ritkítottunk rajtuk. A peremre kapaszkodó indák tetején van lehetőség kilépni.

**Feláramlások.** A Void Current képletében nincs biomfüggés. A 368 blokkos cellákban maradt a korábbi élettartam és változó dőlés. A második rajthelyhez a 1800. ütemnél Y=110-en két tengely esett 350 blokkon belül, 181 és 235 blokkra. A kőzet eltakarhatja vagy megszakíthatja a használható utat. A vízszintes időszakos streamek a nagyobb területre tekintettel szélesebb körzetben kerülhetnek a hegyek alá vagy fölé. A számuk változatlan.

**Emlékbálna.** Az első változat egyes magas kapuk kikötői közelében jár körbe a régi vízszint alatt. A sávot a streamtől függő magasság és külön ellenőrzés választja el a sodrástól. A szerver kezeli az útvonalat és a leszállást. A mozgó háton az utazáshoz és a regenerációhoz ténylegesen utassá válik a játékos, Shift után öt másodpercig szabadon távozhat. Az eredeti átmeneti entitásra a játék nem engedett felszállni, így a bálna menthető és megőrzi az útvonalon elfoglalt helyét. A további interakciók a próba után mérlegelhetők.

**Zene.** A *Soundings – Returning Tide* az első változat csellójára épül. A mély alap halkabb lett, a pengetett dallamot később magasabb vonós idézi fel. A kikötő rövid motívuma is megmaradt. A 156 másodperces saját szintetizált zene több részletét meghallgattuk. A dekódolt csúcs −5,1 dB. A régi zenével azonos szűrők mellett a 130 Hz-es aluláteresztő kimenetének átlagszintje 3,1 dB-lel csökkent, a 350 Hz-es felüláteresztőé 5,7 dB-lel nőtt.

**Legutóbbi ellenőrzés.** Sikeres `build -PclientTests -Prange prepareRange` és `-PclientTests -Pwhale runClientGameTest`. A 2612-es seeden a központi felszín és a kikötő Y=195 és 77. Az öt külső mintapont Y=153, 205, 139, 203, 94. A magas és mély áthaladás végén Y=108,56 és 40,05. A 6400 cellás ellenőrzés 6371 termiket, 408 állandó és 524 időszakos streamet adott. Az első látványt, a kikötőt, a sziklafalat és a mozgó bálnát kliensképeken ellenőriztük. A külön próbában működött a ráérkezés, a regeneráció, az utazás, a leszállás és a 100 ütem alatt 11,26 blokkos mászás. A bálna útvonalán 120 ponton ellenőriztük az utas helyét. A két előző hegyvidéki mentés másolata betöltődött. Az új mentés másolatán halál után is a −1591,5 / 138 / 6709,5 ponton állt a játékos ép elytrával és csizmával. A menü mindegyik választását külön próbában ellenőriztük. A JAR-ban nincs tesztkód, mentés vagy privát jegyzet.

**Korlátok és következő lépés.** A bálna kijelölt íven úszik. A ráérkezés rövid eséssel és nyitott elytrával is sikerült. A meredek, közeli megközelítést teszteltük. A nagy sebességű érkezés és az utazás közbeni kilépés még vizsgálandó. A régi és új chunkok határán a táj megtörhet. A több seed, a hosszabb távú terhelés, a többjátékos mód, a shader és a headset még vizsgálandó. A Fabric tesztkliens anizotropikus szűrési hibajelzése változatlan. A következő mérföldkő a bejárás után a lépték, a visszaemelkedési lehetőségek, a bálnával való találkozás és a dallam személyességének értékelése.

### Előzmény · második hegyvidéki próba

**0.3.1-dev · Inverted Peaks, második játékpróba.** A `Play-Shore.bat` a már előkészített `run-shore/saves/InvertedPeaksII` mentést nyitja. Az első próba mentése külön maradt. Ugyanaz a seed és az induló nézőpont, hogy a [visszajelzés](PLAYTESTS.md) után közvetlenül össze lehessen hasonlítani a terepet. A régi mentésben is az új zene szól. A [kezelés és a termesztési útmutató](../README.md) az indító mellett van.

**A táj.** A méret és a repülés bevált, ezért a kapuban megtartottuk a szabad légsávot. A két fal, a mennyezet és a talaj eltérő rétegeket követ. A fennsíkon az egykori medrek mentén gyűlik össze az élet, a kiemelkedéseken marad hely házat építeni. Az első képek után ritkítottunk a növényeken. A hidakon az egykori használat nyomait és a megállásra alkalmas helyeket kerestük. A 152 másodperces saját *The Lights We Left* visszatérő zongoradallama a kikötőhöz kapcsolódik. Az első bejárás előtt a részleteket hagyjuk Tamásnak felfedezni.

**A kristály.** A tömör déropál alatt a sarjadó tömböt át lehet ültetni. A Gravitite a következő szakasz helyén igényel szabad feláramlást, így a Wind Spire farmot is táplálhat. A természetes termik alatt Y=12-ig, az építettnél a szélszív síkjáig ellenőrizzük a légutat. A generált fürtök korábbi növekedést őriznek. Az időszakos szél elültével a szál megmarad. A 14 blokkos határ első hangolás. Az üres kezes szüret hely esetén a játékosnak adja a szilánkot, mert a mélység felett nehéz elkapni. A két első recept az építkezést szolgálja.

**Legutóbbi ellenőrzés.** Sikeres `build -PclientTests -Pshore prepareShore` és `-PclientTests -Pcrystals runClientGameTest`. A 2612-es seeden a kiválasztott magaslatok Y=195 és 77. A 96×80-as mintában 491 sarjadó tömb és 491 csúcs volt, a leghosszabb szál 14 blokk. A híd, a kapu és a szabad sáv ellenőrzése, a két 340 blokkos irányított elytrás áthaladás (Y=108,56 és 40,03) és az újranyitás sikerült. A kaput, a barlangot, a hidat, a fennsíkot és az első látványt kliensképen is ellenőriztük. A régi próba másolata megnyílt. Az új másolatban halál után az indulóhelyen ép szárnnyal és csizmával éledt újra a játékos. A JAR-ban nincs tesztkód, mentés vagy privát jegyzet.

**Korlátok.** A kristálypróba közvetlenül hívja a véletlen blokkfrissítést. Az épített és a természetes feláramlás, a takarás, a redstone-szünet, a szüret, a visszanövés, a támaszvesztés és a lámpás kialvása működött. A várakozási idő és a hozam hosszú játékban még értékelendő. Mindkét új hang dekódolható, a hangarányokat hallás alapján még nem ellenőriztük. A Fabric tesztkliens anizotropikus szűrési hibajelzése megmaradt. Az új terepet egy seeden néztük, a korábbi chunkhatár, a headset, a shader és a többjátékos mód továbbra is nyitott kérdés.

**Következő lépés.** Tamás szabad bejárása után a megállásra csábító helyekről, a túl szabályos részletekről és a dallam hatásáról kérjünk visszajelzést. A szellembálnák és az Echo Lens viselési képe külön témák, a hajógyár és a Gravity Well későbbi lehetőség.

### Előzmény · első hegyvidéki próba

**0.3.0-dev · Inverted Peaks, első játékpróba.** A `Play-Peaks.bat` a külön, tartós `run-peaks/saves/InvertedPeaks` mentéshez tartozik. A [kezelés és a visszatérés](../README.md) az indító mellett olvasható. A két [hangulatkép](INVERTED-PEAKS.md) tervezési referencia marad. A játékbeli első látványt hagyjuk meg Tamásnak.

**Döntések.** Tamásnak tetszett a második kép és a zenei irány, a távoli szigetek formáját ismétlődőnek látta. Ezért a kísérőszigetek szélessége, dőlése, gerince és öblei változnak. A főgerincek közt átjáró, szoros és magasan nyíló ív is van. A generálás a világ magjából és az állandó szélből számol, csak a saját chunkjába ír. A helyet a közös széltérkép adja, hogy a kliensnek ne kelljen hozzá távoli terepet betöltenie. A középpontok a kezdőszigettől 4700 blokknál távolabb vannak. A teljes térség saját biomot kap a TheEndBiomeSource mixinjével, mert a hegység a vanilla felszín és az üresség határain is átér. A mixint verzióváltásnál ellenőrizni kell.

**Hangulat és repülés.** A kezdeti túl tömör, kerek nyílású hegyet a kliensképek alapján hegyesebb gerincekre bontottuk. A lencse az első pillantáskor sokat takart, így a gyorselérési sávban vár. A *Soundings* 144 másodperc saját zene, a helyi háttérhang 55 másodperces. A természetes és a megépített feláramlások működése változatlan. A kiválasztott állandó útvonalakon a magasság, az érintett időszakosakon a magasság és a ferde termikhez illeszkedő kiindulópont változik. A szélső magasságokon laposabb a változó áramlat, hogy maradjon hely a sziklák és a légsáv között.

**Ellenőrzés.** Sikeres önálló build és `-PclientTests -Ppeaks preparePeaks`. A korábbi és új képlet 6400 cellában, a 0. ütemnél 408 állandó és 524 időszakos streamet adott. Az új változatban 11 állandó és 42 időszakos futott Y=55 alatt. A 2612-es seeden a kiválasztott két felszín Y=197 és Y=77. A természetes kapu, a híd és a kapu közepén 24 blokk sugarú sáv pontmintái megfeleltek. Két külön belépéssel, túlélő módban, a teszt által vezérelt fordulással és rakéta nélkül két 340 blokkos áthaladás végén Y=108,56 és Y=40,03 volt a magasság. A teszt közvetlenül a sodrásba helyezi a játékost. Az első látványt, a kikötőt és a kaput képen is ellenőriztük. A mentés újranyílt. A próbavilág külön másolatán halál után is a −1661,5 / 116 / 6780,5 pontra érkeztünk ép szárnnyal és csizmával. A négy korábbi tartós próbavilág másolata is betöltődött. A két hangsáv dekódolható. A JAR-ban nincs tesztkód, mentés vagy privát jegyzet.

**Korlátok.** A régi és új chunkok határán félbeszakadhat a sziget. Korábban generált területeken is változhat az áramlatok magassága. Az időszakos utak elhalását, az elvétett megközelítést, a termikek és a sziklafalak összes találkozását nem ellenőriztük repülés közben. A gyakoriság, a hosszabb távú teljesítmény, az End Cityk eloszlása több seeden, a zene szubjektív hangereje, az aktív shader, a headset és a többjátékos mód még vizsgálandó. A két új kristályblokk most építőanyag. A hajógyár, a Gravitite termesztése és a Gravity Well a táj értékelése után következhet.

**További ellenőrzés.** A Vivecraft helyi modkészletével külön tesztvilágban, headset nélkül is sikerült mindkét átrepülés és az újranyitás. A Fabric tesztkliens az anizotropikus szűréshez továbbra is érvénytelen alapértéket kér. A játékpróbát ez nem akadályozta.

**Következő lépés.** Tamás első szabad bejárása után a sziluettet, a merülés örömét, a visszajutást és a letelepedésre csábító helyeket értékeljük. A játékélmény alapján finomítsuk a tájat a gazdasági funkciók előtt.

### Előzmény · a második hangulatkép

**Inverted Peaks · [az elhagyott kikötővidék](INVERTED-PEAKS.md).** Tamásnak tetszett az első látványterv. A szigetfelszínek között is lehet 100–150 blokk eltérés. A régi hidak és kikötők a hegy oldalához kapcsolódnának. Mélyen is fussanak állandó és időszakos streamek, a magas utak és az összesített sűrűség megtartásával. A ritka hajógyár és a kizárólag aktív feláramlásban növő kristályok későbbi lehetőségek.

**Utolsó ellenőrzés, korlát és következő lépés.** A WindField, a VoidCurrents és a WindSpire alapján a vízszintes sodrás önmagában nem visz vissza a magasba. A második kép és a terv még koncepció, kódváltozás és játékpróba nélkül. Az első tereppróbán egy állandó ív köré alakított sziklakapu, egy oldalra bekötött híd és egy alsó leszálló együtt mutathatná meg, mennyire élvezetes a merülés és a hazatérés. Az időszakos sodrás megszűnését külön vizsgáljuk.

### Első koncepció

**Világépítés · [Inverted Peaks](INVERTED-PEAKS.md).** Tamás a repülést egyelőre elég jónak tartja. Elsőként a messziről felismerhető, repülve felfedezhető és otthonnak is vonzó tájat kéri. A régi partvonal és a hozzá készült hangulatkép alkotói javaslat. A Gravitite, a farmolás és a Gravity Well későbbi lehetőségek, hogy a tájat önmagáért is meg lehessen ítélni.

**Utolsó ellenőrzés és korlátok.** A GardenFeature a meglévő felszínt díszíti, a WindField a terep ismerete nélkül számol. A két rendszer kódját és a korábbi repülési próbák eredményeit néztük át. A mod változatlan, új fordítás vagy játékpróba nem volt. A képen szereplő terep még nincs a játékban.

**Következő lépés.** A koncepció megbeszélése után egy szigetcsoport tömegét és átrepülhető tereit próbáljuk ki külön világban. A legfontosabb ellenőrzés a távoli megközelítés, az aláfordulás és a visszaút eltérő szélviszonyok között.

## Előző állapot · 2026. december 13.

**0.2.10-dev · Három útvonalpár.** Tamás a szigetre visszanézve túl sűrűnek találta az öt párt. A három pár tengelye 0°, 120° és 240°. Az első pár a helyén maradt. Mindegyikhez külön kiút és visszaút tartozik, a korábbi ívekkel és színekkel.

**Ellenőrzés és következő lépés.** A geometriai ellenőrzés és a repülési próba útvonala az új kiosztást követi. Fordítás és teszt a kérésnek megfelelően nem futott. A következő repüléskor a látképet és a visszaút megtalálhatóságát érdemes megítélni.

### Előző színváltozat

**0.2.10-dev · A központi áramlatok új színei.** Tamás a Heart of the Void B változatát választotta. A mélylila szálak levendulán át a kör türkizébe futnak, így a kapu és a gyűrű színben összekapcsolódik. A kör maradt a fiatal termik színeiben. A hozzá csatlakozó ágakon az idősebb termik ibolyás árnyalatai dominálnak, néhány türkiz szállal. A színek állandók, az elmúlást jelző sötét hullám nélkül.

**Ellenőrzés és következő lépés.** Csak a kliens színezése változott. A módosításokat kódban néztük át, fordítás és játékpróba nélkül. A következő repülésnél a kaputól felfelé haladó színátmenetet és az ágak elkülönülését érdemes megnézni.

### A Heart of the Void első színpróbája

**0.2.10-dev · Heart of the Void.** Tamásnak bevált a 100 blokkos magasság. A túl széles, szabályos spirál helyén 20 blokk sugarú ősi emelés van, amelyet az épített Wind Spire utánoz. Az A paletta hét szála mély ametiszt, ibolya, levendula és visszafogott magenta. A kapunál összefutnak, feljebb eltérő íveken nyílnak szét. A tíz másodpercenként felfutó fényimpulzus és a lassú tágulás csak a látványt módosítja.

**Működés.** Az első győzelem továbbra is végleg megnyitja az Eternal Current körét és ágait. A Heart külön követi a sárkány halálát, az újraidézést és a kapu aktív blokkjait. A szerver a kapu betöltése nélkül az utolsó ismert állapotot őrzi. Újraidézéskor azonnal leáll az emelés és eltűnik a spirál. Nyitott kapuval a sárkány halála után újra megjelenik. A tojás és az épített oszlopok ettől függetlenek.

**Ellenőrzés és következő lépés.** A helyi Minecraft-osztályokban ellenőriztük a dragonKilled és respawnStage mezőket. Tamás kérésére fordítás és teszt nem futott. A következő próbán érdemes megnézni a színeket a körről, a fordulót a keskenyebb spirálban, majd külön tesztvilágban az újraidézést, annak megszakítását és az ismételt győzelmet.

### A kapu első változata

**0.2.10-dev · Emelés a hazatérő kapunál.** Tamásnak tetszett a keskenyebb kör, ezért maradt a 150 blokkos pályasugár. A kapunál az első sárkánygyőzelem után állandó emelés indul. A közepes Wind Spire méretét választottuk, hogy legyen hely körözni és elég magasság a gyűrű eléréséhez. Az oszlop sugara 28 blokk, magassága 100. Az End spirálját és az épített oszlop játékhatásait használja, kristály és építmény nélkül. A kapu oszlopa és a tojás nem zárja le a szelet. A játékos feletti akadály továbbra is leállítja a rásegítést.

**Ellenőrzés és következő lépés.** A szerver az EnderDragonFight.exitPortalLocation mezőből olvassa a kapu helyét, így az emelés a tojás elvitele és az újraidézés után is megmarad. A dragon_wind üzenet a kapu helyét is átadja, a kliens és a szerver azonos változatot igényel. A mezőt a helyi Minecraft-verzióban ellenőriztük. Az EternalTrial új ellenőrzései a győzelem előtti és utáni állapotot, a szerveroldali emelést és a mentés újranyitását fedik le. Tamás kérésére fordítás és teszt nem futott. A következő próbán a kapu mellől indulást és a kör elérését érdemes kipróbálni.

### A gyűrű méretezése

**0.2.10-dev · Keskenyebb Eternal Current.** Tamásnak az új színek jobban tetszettek, de a kör sokat takart a látképből, és repülés közben is túl tágas volt. A 150 blokkos pályasugár egyelőre maradt, hogy ugyanazon az íven lehessen összehasonlítani a két szélességet. A sodrás átmérője 54-ről 36 blokkra csökkent, a kör fénycsíkjai is vékonyabbak. A középvonal Y=96-ról Y=100-ra került az ágakkal együtt, hogy szintben találkozzanak. Az ágak szélessége változatlanul 48 blokk.

**Ellenőrzés és következő lépés.** A közös geometriát és a kliens rajzolását kódban átnéztük. Fordítás és teszt a kérésnek megfelelően nem futott. A következő játékosi próbán a szigetről látható kör méretét és a szűkebb sávban tartott fordulót érdemes megítélni. Ha még mindig sokat takar, a következő lépés lehet a pályasugár növelése.

### Előző színpróba

**0.2.10-dev · Az Eternal Current új színei.** Tamás próbáján a repülés jól működött, de a csatlakozásoknál összefolytak az aranyszálak. A kör a fiatal termik türkiz, világoslila, menta és lime színeit kapta, állandó arányban. A választott B színváltozatban mindkét irány halvány aranyat, pezsgőszínt, rózsaaranyat és kevés borostyánt használ, hogy a külső szigetekről felismerhető legyen a központhoz tartozó útvonal. A kör szálainak átlátszatlansága az eddigi 80%-a, az ágaké 70%. Az ágak a körtől mérve 38 helyett 64 blokk alatt érik el a teljes fényüket.

**Ellenőrzés és következő lépés.** A színváltás csak a kliens megjelenítését érinti. Tamás kérésére fordítás és játékpróba nélkül mentettük. A következő repülésnél a kör és a leágazások elkülönülését, illetve a központi útvonalak távoli felismerhetőségét érdemes megnézni.

### A színváltás előtti állapot

**0.2.10-dev · Eternal Current.** A `Play-Eternal.bat` külön próbamásolata a `run-eternal/saves/EternalCurrent` alatt van. A [kezelést és a rajthelyeket](../README.md), illetve [Tamás visszajelzéseit és a döntések indokait](PLAYTESTS.md) frissítettük. A régebbi világokban a platformok nem mozdulnak el. Az előző repülős rajt körül most szélcsend van, a platformról változatlanul elindulva szükség lehet rakétára.

A sárkány első legyőzését a vanilla `hasPreviouslyKilledDragon` jelzi. A szerver a kialakulás kezdőidejét küldi át, a győzelmet nem tároljuk külön. A hálózat az újraidézés idején is megmarad. A 150 blokk sugarú, Y=96 magasságú körön felülről nézve az óramutató járásával egyező a sodrás. Öt útvonalpár csatlakozik hozzá érintőlegesen. A külső végpontok páronként 156 blokkra vannak egymástól. Az 1024 blokk sugarú belső téren kívül maradnak a többi stream teljes ívei és a dőlt termikek szélei is. A játékos építhet saját oszlopot a belső térben.

**Wind Spire.** A kliens 64 ütemnyi kapcsolási előzményt használ, így a be- és kikapcsolás is alulról fölfelé fut, gyors kapcsolásoknál is. A fizika az eddigi ellenőrzési ütemet követi. A Netherben a három magasság szabad térben 160, 180 és 200 blokk. Az építési határ felett is van levegő. A tényleges akadály továbbra is lezárja a tengelyt.

**Utolsó ellenőrzés.** A külön Fabric-próbában a kis gyűrű Y=60-ról a Y=124-es bedrock mennyezet alatt Y=119,28-nál, a tetőn Y=128-ról Y=280,29-nél is emelt. Ezeken a magasságokon külön nyitottunk szárnyat. A kapcsolási hullámokat képen ellenőriztük. A külső szigetek új rajthelyéről az egyenes siklás Y=125-ről Y=80,98-ig, a dőlt oszlopban körözés Y=200,31-ig jutott. A természetes termikek és streamek kopásvédelme működött. Az öt pár mindegyikét geometriai próbával ellenőriztük. A külön Eternal Current világban parancs győzte le az első sárkányt. A kliens a győzelem előtt nem kapott sodrást. Utána egy teljes kört és egy kivezető ágat egyben repültünk végig, külön belépéssel a pár másik ágán visszacsatlakoztunk a körre. A próba csak a fordulást vezérelte. Mindkét szakaszon állandó maradt az utazómagasság, a szárny ép maradt. A mentés a győzelem után újranyílt. A repülés a Vivecraft modjaival, headset nélkül is sikerült. Mind a négy indítási mód betöltötte a megfelelő mentést külön másolatokon. A JAR-ban nincs tesztkód, mentés vagy privát jegyzet.

**Korlátok és következő lépés.** A külső végpontok a szigetöv kezdetéhez igazodnak. A terepet a szél nem vizsgálja, előfordulhat, hogy a közelben sincs jó leszállóhely. Az újraidézést, többjátékos módot és aktív headsetet nem próbáltuk. A következő játékosi próba kérdése, hogy jól felismerhető-e a kiágazás és kényelmesen tartható-e a forduló. A kétirányú kapcsolat megítélése után döntsünk az öt párról.

## Előző változat · 0.2.9-dev

**0.2.9-dev · Wind Spire és új áramlatszínek.** A `Play-Spires.bat` külön tartós próbája a `run-spires/saves/WindSpire` alatt van. A [README](../README.md) tartalmazza a mintákat, a recepteket, a kezelést és a visszatérést. A [játékpróba jegyzete](PLAYTESTS.md) őrzi Tamás visszajelzéseit és a döntések indokait.

A szélszív 4 játékütemenként ellenőrzi a legnagyobb teljes gyűrűt és a redstone-jelet. A csúcsmagasságot a tengely fölötti szabad tér korlátozza. A siklási rásegítés a játékos feje fölött is ellenőrzi az akadályt. A szerkezet újra felépíthető, a kristály és az aktiváláskor körbefutó fény lencse nélkül is látszik. A szalagokhoz minden dimenzióban lencse kell. Az ugrást és a légi lépést csak az épített oszlop erősíti. A teljes erejű oszlopban legalább 7 ütemnyi fékezés és eléggé lelassult esés után a szerver lenullázza a felhalmozott eséstávolságot. Gyenge jelenségnél a védelem lassabban épül fel.

A siklási kopást a szerver a tényleges pozíció, a szél és a haladási irány alapján engedi vagy kihagyja. A külön mixin csak a `LivingEntity.updateFallFlying` tartóssági hívására vonatkozik. A sima ugrást a `getJumpPower()F` visszatérési értékénél módosítjuk. Minecraft-verzióváltáskor mindkettőt ellenőrizni kell. Az állandó streamek korábbi íve folytatódik, a végpontok távolsága 600–1800 blokkra nőtt. A központi arénát keresztező útvonalakat továbbra is kizárjuk.

**Ellenőrzés.** A `-PclientTests -Pspires prepareSpires` valódi Fabric-klienssel mindhárom dimenzióban ellenőrizte az épített emelést. A 3,46 blokkos ugrás megszakított gyűrű, kikapcsolt forrás vagy lezárt tengely mellett ismét 1,25 blokk volt. A két recept, a 7-es jelerősség, a kar, a csizma légi lépése és az álló helyzetből elrugaszkodva indított siklás is működött. Bekapcsolt esési sérülés mellett 61 blokk esés után −1 blokk/ütem sebességnél 20 életerő maradt. A külön késői bekapcsolásnál 11 életerő maradt. A tartós próbamásolatban utána kikapcsoltuk az esési sérülést. Az elkészült világ újranyílt. A repülős és a kerti próba régebbi mentéseinek másolata is betöltődött. A repülős mentés másolásakor a használatban lévő session.lock kimaradt. A csomag nem tartalmaz tesztkódot, privát jegyzetet vagy mentést.

**További ellenőrzés.** A külön Wind Spire-másolat a halál utáni visszatéréskor is a 8,5 / 116 / 15,5 pontra érkezett ép szárnnyal, lencsével és csizmával. A kerti klienspróba sikerült. A repülés alap Fabric-készlettel és a Vivecraft modjaival, headset nélkül is sikerült. A termikben, az épített oszlopban és a két streamben az elytra nem kopott, a szabad szakaszon igen. Az állandó streamben 1500 blokk után is Y=200,09, az időszakosban Y=204,83 maradt a mért magasság. A helyi szélvirág kopásvédelmét külön nem mértük.

**Korlátok.** A nagy áramlatok továbbra is a helyi kliensen mozgatnak. A természetes szél nem kerüli ki az épületeket. Az épített spirál magasságát egy központi függőleges vizsgálat adja, szabálytalan barlangokban oldalt falba érhet. Aktív headsettel és többjátékos módban nem volt próba.

**Következő lépés.** Tamás próbája után nézzük meg, kényelmes-e az elrugaszkodás és a fékezés, illetve az új színekből első pillantásra felismerhető-e a születés és az elhalás.

## Előző változat · 0.2.8-dev

**0.2.8-dev · élő termikek és Void Streamek.** A [játékpróba jegyzete](PLAYTESTS.md) őrzi a döntéseket és az indokokat. A [repülési próba](../README.md) a meglévő indítóval folytatható. A termikek helye megváltozik. Az állandó streameket arany és gyöngyházfehér, az időszakosakat a hozzájuk tartozó termik életciklusának színei jelzik.

A rács térköze 224-ről 368 blokkra nőtt, egységnyi területen így kb. 63%-kal kevesebb a termik. A sugár 35–80 blokk, az emelés célsebessége a korábbi 65–155%-a, a dőlés legfeljebb kb. 25°. Az 5–20 perces ciklusok egymástól függetlenek, az eltelt játékidőt használják. A szalagok és a fizika közös képletet követnek, így az elhaló termik alja mindkettőben eltűnik. A lencse hatótávja 350-ről 530 blokkig nő a magassággal, hogy a plusz kör több útvonalat is megmutasson.

A vízszintes útvonalak hossza a végpontok között 400–1200 blokk, szélességük 40–70 blokk. A középvonal Y=110–211 között fut, gyakrabban a felső sávban. Elsőre a szigetek közvetlen közelét kerültem, mert a számítás nem kér le távoli terepet. A széleken és a végeken fokozatosan gyengül a hatás. Kereszteződésben a rásegítések nem adódnak össze. A szél csak elytrás siklás közben hat, a Shift mindkét hatást elengedi.

**Eloszlás.** A 6400 cellás ellenőrzésben induláskor 6397 termikből 5085 dőlt, 410 állandó és 528 időszakos stream keletkezett. A próba ellenőrzi a termikek cseréjét, az állandó útvonalak változatlanságát, az időszakosak kapcsolatát a termikkel és a haladási irányt. A 10–109 indexű 10 000 külső termik tengelyéről, nulla játékidőnél átlagosan 1,49 másik termik esett a lencse geometriai határán belül Y=65-ön, 2,47 Y=106-on és 6,03 Y=200-on. A szalagok halványodása és a látómező tovább csökkenti a ténylegesen látható számot.

**Utolsó ellenőrzés.** Sikeres fordítás és elkülönített Fabric-repülés (`-PclientTests -Pcurrents runClientGameTest`). A rajtról egyenesen Z=−170-ig Y=106-ról Y=75,30-ra jutottunk. A második induláskor az első termikben körözve Y=200,23-ig emelkedtünk rakéta nélkül. Külön belépéssel, vízszintes kamerával és a kanyarokban csak a teszt által vezérelt fordulással az 1156 blokkos állandó útvonalon Y=200,09, a 853 blokkos időszakoson Y=204,83 maradt a mért utazómagasság. Sebességük kb. 56 és 46 blokk/másodperc volt. Mindkét esetben működött a Shift és a próbamentés újranyílt. A kerti klienspróba is sikerült. A két tartós próbavilágot külön másolatokon betöltöttük. Az eredeti mentések érintetlenek. A JAR-ban nincs próbakód vagy privát jegyzet.

**Korlátok.** A szél térképe azonos játékidőnél minden világban azonos. A terepet és az építményeket nem kerüli ki. Az élettartamot számítással, a szalagokat képen ellenőriztük. A két streambe a teszt külön helyezte be a karaktert, a termikből átfordulás kényelme játékosi próbára vár. A mozgás továbbra is helyi kliensoldali. Ez a verzió headsetben és többjátékos módban még nincs kipróbálva.

**Következő lépés.** Tamás próbája alapján döntsünk arról, megéri-e néha még egy kört tenni, és kényelmesen követhetők-e a streamek kanyarjai. Érdemes megnézni, hogy az elhaló és a születő szalagok rossz látószögből is megkülönböztethetők-e.

## Előző visszajelzés · 0.2.7-dev

**Új [játékosi visszajelzés](PLAYTESTS.md) és ellenőrzés.** A további ritkítás célja, hogy időnként megérje még egy ívet tenni indulás előtt. A 0.2.7-dev elhelyezési képletével az i és j tengelyen egyaránt 10–109 közötti 10 000 oszlop közepéből 8393 esetben hét vagy nyolc másik középpont esett az Echo Lens 340 blokkos határán belül. Ez geometriai számítás. A halványodást, a látómezőt és a ténylegesen elérhető távolságot nem vizsgálta. A játékkód változatlan.

**Következő lépés.** Egyeztessük, milyen magasságban és mennyire tartósan jelenjenek meg a ritka vízszintes sodrások. A változó termikek próbáján hasonlítsuk össze ugyanazt a hosszabb átkelést egyenes átrepüléssel és egy plusz széles ívvel. Az elhaló termik megközelítésekor is legyen idő másik útvonalat választani.

## Ritkább áramlatok · 0.2.7-dev

A **0.2.7-dev** változat a [sárkányrepülés élményét](PLAYTESTS.md) célozza. Az oszlopok átlagos távolsága a rács tengelyei mentén 192-ről 224 blokkra nőtt, így azonos területen kb. 27%-kal kevesebb van. Nagyobb az oldalirányú eltérés. A rács eltolása a meglévő próbahelyről megőrzi az első megközelítést. Az áramlatok máshová kerültek, érdemes még a régi változatban leszállni újraindítás előtt. A mentés változatlanul használható.

A ritkítás önmagában a becslés szerint még folyamatos emelkedést adott volna. Az emelés célsebességét ezért 0,64-ről 0,46-ra csökkentettük. A szélesség, a vízszintes rásegítés és a felső határ változatlan. Az oszlop közepén marad idő a magassággyűjtésre, míg a rövid áthaladás kevesebbet ad.

**Ellenőrzés.** A fordítás és a külön Fabric-próba sikeres. A rajthelyről egyenesen Y=106-ról három áramlaton át Y=95,83-ig jutott a karakter. A negyedikben kormányzással, rakéta nélkül kb. 20 másodperc alatt Y=88-ról Y=200 fölé emelkedett. A mentés újranyílt. A fordulást csak a teszt vezérli. A mérés egy útvonalra érvényes, az új beállításokat headsetben nem próbáltuk.

**Kertes próba helyreállítása.** A halál után hiányzott az újjáéledési pont, az elytra sérülése 431/432 volt. A kopás magyarázhatja a zuhanást, az időpontja nem ismert. Biztonsági másolat után a kertes próbában a karakter helyét és az újjáéledést a szabad Y=65 szintre állítottuk, az elytrát megjavítottuk. A felszerelés többi része és a hátizsák megmaradt. Másolaton a belépést és a tényleges halál utáni visszatérést is ellenőriztük. Egyszeri mentésjavítás történt, a vanilla kopás és a játék szabályai változatlanok.

**Következő lépés.** Tamás visszajelzése alapján ítéljük meg, elég-e néha egy széles ív az út folytatásához, illetve marad-e idő elvétett megközelítést korrigálni. A magasságért ne legyen kötelező minden oszlopban körözni. Új próbavilág előkészítésénél érdemes külön ellenőrizni a halál utáni visszatérést, a kezdeti újjáéledési pont megléte önmagában kevés.

## Magasabb áramlatok · 0.2.6-dev

A **0.2.6-dev** változatban a [játékpróba](PLAYTESTS.md) alapján Y=200-ig megmarad a teljes függőleges rásegítés az oszlop közepén, Y=235-ig fokozatosan elfogy. A korábbi felső sávban körözve kb. Y=155 volt elérhető. A lila és a türkiz ugyanazt a feláramlást jelzi, leáramlás nincs. Az indítók és a meglévő mentések használhatók újraindítás után.

**Ellenőrzés.** A fordítás és az elkülönített Fabric-klienspróba sikeres. A korábbi három áramlat mérései változatlanok. A meghosszabbított, egyenes útvonalon Y=106-ról indulva kb. 1469 blokk után Y=200,34-ig jutott a karakter rakéta nélkül. A szalagok ekkor is látszanak, a tesztmentés újranyílt. A körözést és a headsetes élményt nem mértük.

**Következő lépés.** Érdemes megfigyelni, elég-e a tartalék a következő áramlat elvétésekor, és hogyan lehetne egyértelműbben jelezni a közepet és az alsó határt a két kedvelt szín megtartásával.

## Első Void Currents próba · 0.2.5-dev

A **0.2.5-dev** első Void Currents próbája a `Play-Currents.bat` fájllal indul. Saját, tartós mentés a `run-currents/saves/VoidCurrents` alatt. A kertet változatlanul hagytuk. Az előkészítés és a kézi játék lépései a [README-ben](../README.md) vannak.

Az Endben a központi térségen kívül 192 blokkonként kissé eltolt, 50–57 blokk sugarú áramlatok vannak Y=12 és 177 között. A helyük egyelőre minden világban azonos, így mentésmódosítás és távoli chunkok lekérése nélkül kipróbálható a mozgás. Sziget fölött is előfordulhatnak. Az emelés csak siklás közben működik, guggolással elengedhető. A vízszintes rásegítés a meglévő lendületet követi, hogy egyenes átrepüléssel is tovább lehessen jutni. Az Echo Lens önálló fejfelszerelésként mutatja a szalagokat. Így külön vizsgálható a tájékozódás és a repülés. A kopás változatlan. Az emelés a helyi kliensen fut, többjátékos használatra még nincs hitelesítve.

**Ellenőrzés.** A `-PclientTests -Pcurrents prepareCurrents` próba valódi klienssel, túlélő módban, a peremről lesétálva, egyszeri szárnynyitással, vízszintes kamerával teljesült. A három áramlaton át 549 blokk alatt Y=106-ról Y=139-re jutottunk. A két köztes szakaszon kb. 8 és 6 blokkot vesztettünk. A távoli szalagokat induláskor és siklás közben képen is ellenőriztük. A világ újranyílt a felszereléssel, az indító a rajthelyre vitt. Az asztali és a Vivecraft-modkészlet elkülönített másolatával is azonos végmagasságot mértünk, a szalagok mindkét képen látszanak. Headset nem volt a próbában. A fordítás sikerült, a csomagban nincs tesztkód vagy privát jegyzet.

**Következő lépés.** Tamás próbája után döntsünk a sűrűségről, az emelésről és a láthatóságról. Külön mérendő a szélét súroló út, az elvétett megközelítés, a visszaút és a headsetes élmény. A szélvirágban körözve tapasztalt megtorpanás még nyitott kérdés. A Windborne és a gombok felcserélése továbbra is ötlet.

## Előző játékpróba · 0.2.1-dev

A [játékpróba](PLAYTESTS.md) alapján a 0.2.1-dev változatban a használható elytra mellett a guggolás és ugrás együtt a csizmáé. A sima ugrás a szárnyat nyitja, így nem kell időzítéssel vagy felszereléscserével választani. A kliens a szárnynyitás hívásánál foglalja le a kombinációt, a légi lépést a szerver engedélyezi. A kliensoldali mixin célpontját verzióváltáskor ellenőrizni kell.

A szélvirág térbeli, monó szélhangja a nyitott légoszlophoz kötődik, a blokkok hangerőszabályzója kezeli. Egyszerre egy oszlop szólhat, hogy a közeliek ne erősítsék fel egymást. A biom háttere változatlan. Új próbamásolatban munkapad és két bőr is jár. A meglévő mentés változatlan, ugyanazzal az indítóval folytatható.

Az elkülönített Fabric-próba, az asztali és a Vivecraft-modkészlet tesztje is sikeres a két felszereléssel, az elhasznált lépés ismétlésével, ugyanazon ugrásból szárnynyitással és a helyi hang ellenőrzésével. A hangerő érzete és a headsetes vezérlés még nincs kipróbálva.

## Ütemezés

1. **Technikai alapok.** Elkülönített fejlesztői környezet, fordítás és klienspróba.
2. **Első játszható részlet.** Egy biom, légáramlatok, kezdeti repülési eszközök és hangulat. Itt jön az első játékosi próba, hogy még egy kis területen kiderüljön, jó érzés-e a mozgás.
3. **Világ.** További tájak, élővilág, struktúrák, források és zene.
4. **Összefüggő survival élmény.** Fejlődés, teleportáció, redstone, építkezés és tárolás. Hosszabb játékosi próba.
5. **Véglegesítés.** Egyensúly, teljesítmény, kompatibilitás, headsetes ellenőrzés és utolsó játékpróba.

## 2026. december 13. – 1. szakasz

Az első JAR (`0.1.0-dev`) a közös és kliensoldali belépési pontot tölti be. Még nincs új tartalom vagy világgenerálási módosítás. A [futtatási leírás](../README.md) tartalmazza az ismételhető próbákat.

- A játékos mindkét profilja Minecraft Java 26.1.2, Fabric Loader 0.19.2, Fabric API 0.150.0+26.1.2. A helyi fordító Java 25.0.5.1. Gradle 9.8.2 és Loom 1.19.7 mellett a korábban elakadt függőségletöltés és a fordítás sikerült.
- A külön tesztmod új, normál generálású világot hoz létre 2612-es seeddel. Spectator módban átviszi a játékost az Endbe, ellenőrzi a kliensen a központi sziget egy End Stone blokkját, majd visszalép az Overworldbe. A tesztmod és a jegyzetek kimaradnak a kiadási JAR-ból.
- A próba sikerült önmagában, az asztali modkészlettel (27 JAR, köztük Iris, Sodium, Voxy) és a Vivecraft-készlettel (8 JAR, köztük Vivecraft 1.3.15). A számok a Fabric API-t is tartalmazzák. A tesztek külön-külön futnak, mindig friss világgal.
- A Fabric tesztkódja az anizotropikus szűréshez 0 értéket kér, amit a kliens elutasít. A tiszta asztali tesztprofilban a Presence Footsteps egy hiányzó konfigurációs könyvtárat is jelez. Ezek mellett a kliens teljesítette a próbát és szabályosan leállt.
- Korlátok: fejlesztői kliens, alapértelmezett konfigurációk, helyi egyjátékos mód. A tényleges headsetes vezérlés, aktív shadercsomag, hosszú játék és régi mentés frissítése még nincs tesztelve. Az eredeti asztali világ End-könyvtárában csak adatfájlokat találtunk, tereprégiót nem. A világot nem nyitottuk meg a játékban.

**Következő lépés** a 2. szakasz megkezdésekor egy biztonságos, kis teszthelyszínen kipróbálni a feláramlást, annak látható jeleit és a játékos mozgását. A megbeszélt első játékpróbához már egy bejárható, hangulatos terület készüljön. A konkrét ötletek státuszát a [vízió](VISION.md) őrzi.

## 2026. december 13. – 2. szakasz, mozgás

A `0.2.0-dev` első ellenőrzőpontján működik a szélvirág feláramlása és a széljáró csizma egyszeri légi lépése. A meglévő ugrásgombot használja, használható elytra mellett a szárny kap elsőbbséget. A guggolás szabályozott süllyedést ad az áramlatban. A saját sprite-ok forrása a `tools/` alatt van. A `.\dev.ps1 test` sikeresen végigpróbálta a dupla ugrást, az emelkedést, a süllyedést és a dimenzióváltást ideiglenes platformon. A természetes lelőhely, a biom és a kézi próbahelyszín még hátravan.

### Természetes kert

A Whispering Gardens a külső End Highlands és Midlands egy részén jelenik meg Fabric segítségével. Az End City és a visszaút átjárója továbbra is generálódhat. A biomon belül moha, gyöngyház, fényforrások, növények, természetes feláramlások, helyi szélhang és egy 96 másodperces eredeti zene készült. A csizmához az égselyem csillagnádból készíthető, így nem kell elpusztítani a természetes feláramlásokat. Az alapanyagok hordozhatók, a légi lépés minden dimenzióban használható. A látvány, ritkaság és mozgás játékpróbára szánt első változat.

A `.\dev.ps1 test` az eldobott tárgy emelkedését, az érintésre világító növényt, a természetes szélvirágot és az elkülönített világ újranyitását is ellenőrizte. A próbahely koordinátája a 2612-es seeden 1928, 64, 351. Az első biomkeresési kísérlet túl kis súlyt használt. A Fabric abszolút zajmintát vesz, a jelenlegi 1,8-as súly nem százalék. A vizsgált helyszínen End City is létrejött. A gyakoriságot több seeden kell majd értékelni. Következő ellenőrzés a két helyi modkészlet és a tartós tesztpéldány indítása.

### Első játékpróba – átadás

**A 2. szakasz elkészült az első játékosi visszajelzéshez.** A korábbi Play-Gardens.bat helyét a [Play.bat](../Play.bat) 8-as pontja vette át. Az indító a külön, tartós, csak Fabric API-t és a projektet használó fejlesztői példányt nyitja meg. A [README](../README.md) tartalmazza a kezelést és a visszatérési parancsot. A helyi példányt létrehoztuk, ténylegesen elindítottuk az indítóval, és ellenőriztük a betöltött pozíciót. A `run-gardens/saves/WhisperingGardens` mentés a játékosé, ne írd felül. A mentés és a beállítások a Gitből kimaradnak. Új klónban az indító elkészíti az első példányt.

- **Utolsó ellenőrzés.** Sikeres build és klienspróba a tiszta környezetben, valamint az asztali és Vivecraft-profil JAR-jaival. A teszt ellenőrzi a normál ugrást, a légi lépést, a növény fényét, az áramlatot tárggyal és játékossal, a süllyedést, a szárnynyitást, a dimenzióváltást, egy természetes kertet és az újranyitott mentést. Az indítóhoz használt egyszeri ellenőrző segéd csak a tesztfolyamatban volt aktív. Nincs a modcsomagban vagy az indítóban. Az eredeti profilok és játékosi világok változatlanok.
- **Próba és survival.** A csizma alapból fel van véve, az elytra a második helyen van. A békés mód, a kerti újjáéledés, a megtartott felszerelés és az esési sérülés kikapcsolása csak a próbamentésre érvényes. Így a kísérletezés gyors. A végleges survival egyensúlyra ebből még nem lehet következtetni. A normál recept két csillagnádból egy égselyem, két égselyem és két bőr a csizma. A csizma egy légi lépést ad páncélvédelem nélkül.
- **Korlátok.** A teszt egyetlen seedet fed le. A headsetes vezérlés, aktív shader, hosszú játék, többjátékos mód, a zenék szubjektív hangereje és a korábbi világok frissítése még nincs ellenőrizve. A felszerelésváltás kényelmesebbé tétele, a szabad lebegés és a további biomok későbbi feladatok. A Fabric grafikai alapbeállítására és a Presence Footsteps könyvtárára vonatkozó korábbi naplóüzenetek a tesztkörnyezetben továbbra is előfordulnak.
- **Következő lépés.** Tamás játékélményéről kérj visszajelzést. Milyen az emelkedés és a légi lépés érzete? A kertben lenne kedve építeni? A visszajelzés eredeti mondatait és a belőlük születő döntéseket őrizd meg. Előbb a mozgást és a hangulatot finomítsuk, utána következhet a 3. szakasz. A rejtett felfedeznivalókat ne sorold fel.
- **Új beszélgetéshez.** Az AGENTS.md és az általa hivatkozott fájlok elegendők az induláshoz. Tamás végig önálló technikai munkát kér, helyi commitokkal. Kódellenőrzés helyett játszani szeretne. A friss, még nem rögzített játékosi tapasztalatokat érdemes átadni.
