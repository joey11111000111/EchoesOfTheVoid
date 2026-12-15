# Játékpróbák

## 2026. december 13. · Suttogó kertek · 0.2.0-dev · első benyomások

Tamás játék közben írt. Ez az első kör, még folytatódhat a megfigyelés.

### Ami bevált

> Nekem ez a biome olyasmi élmény, mint az overworldben a "plains". Nem sok minden van rajta, viszonylag letisztult, egyszerű, de mégis van egyfajta sajátossága. Ez így első egy tök jó átvezető biome az eredeti end és az újítások között.

A türkiz és lila illeszkedik az End Stone és az End City színeihez. A kert nyitottsága érték. Tamás egyelőre figyeli, mennyire dominál az eredeti End. A gyakoriságot ebből még korai megítélni.

- A visszafogott zene, a szél hangja, az áramlatot mutató részecskék és a kristályos hangzás tetszenek. A Tide Pearl önálló fényforrásként, a Star Reed érintésre derengő növényként működik. A Sky Silk neve és kinézete is bevált.
- A dupla ugrás jelenlegi ereje jó alap. Később érdekes lehet a több lépés vagy a nagyobb magasság enchantként. A feláramlás elytrás felszálláshoz is örömet adott.

> Ha nincs rajtam elytra, és magasról zuhanok, akkor nem sokkal a földet érés előtt nyomok egy ugrást, és ez lényegében a fall damage ellen jó. És nem is kell érte lassan zuhanni. Ez tetszik. Váratlan feature :D

Az AirStep valóban újraindítja az eséstávolság számítását. Az érkezés időzítését érdemes megőrizni. A próba mentésében ki van kapcsolva az esési sérülés, így a tényleges sebzéskülönbséget külön, bekapcsolt sebzéssel kell ellenőrizni.

### Ami útban van

> De nem tudom elkülöníteni, hogy most csak duplát akarok ugrani, vagy a szárnyakat nyitnám.

A jelenlegi verzióban a használható elytra letiltja a csizma képességét. Fontos, hogy mindkettőt viselve is azonnal választható legyen a légi lépés vagy a szárnynyitás. Harcban a csizma is felveti a mellvért problémáját. A játékos szeretné megőrizni a védelmet kézi csere és újabb foglalt inventoryhely nélkül.

- A Nacre és a Wind Bloom ténylegesen az ametisztblokk, a Tide Pearl az ametisztfürt hangjait használja. A kristályos karakter maradjon, de érdemes külön lépés- és töréshangokat készíteni.
- A Sky Silk elkészült, a csizma receptjéhez viszont hiányzik a munkapad és a bőr a kezdőcsomagból. A következő próbamásolat kapjon munkapadot és legalább két bőrt. A jelenlegi mentést őrizzük meg.

### Nyitott ötletek a következő körhöz

> Tök jó lenne, hogy ha lehetne úgy is repülni, hogy rakéta nélkül, tisztán az áramlásokat használva.

Tamás ehhez kisebb vagy nulla szárnykopást is el tudna képzelni. A jelenlegi Java 26.1.2 a siklási idő alapján koptat. A mod ezen még nem változtat.

Az alábbiak alkotói javaslatok, még nincs róluk döntés.

1. Mindkét felszereléssel a levegőben az ugrás nyisson szárnyat, a guggolás és ugrás együtt adjon légi lépést. A lépés elhasználása után ugyanaz a kombináció ne nyissa ki váratlanul a szárnyat. Próbáljuk ki építésnél, zuhanásnál, a szélben és Vivecrafttal is.
2. Késői fejlesztésként a csizma képességét lehessen egy meglévő páncélcsizmába foglalni. Az eredeti enchantok, a tartósság és a védelem egyensúlya külön tervezendő.
3. Próbáljunk ki egy rakéta nélkül körberepülhető szigetívet. Távolról is látható, szélesebb feláramlások kellenek a sikláshoz. A helyi Wind Bloom maradhat pontos felszállóhely. A kiemelkedést követő kímélő siklás egy későbbi szárnyhám tulajdonsága lehetne, amit a rakétázás megszakít.

## 2026. december 13. · Második visszajelzés a 0.2.0-dev változatról

> És még egy dolog. Most össze tudtam hozni azt, hogy repültem elytra-val, rámentem egy updraftra, és gyorsan forogtam benne (vr -ban ez nem működne amúgy, a gyors forgás szédítő és egérrel amúgy is könnyebb összehozni), és ott maradtam az updraftban vízszinten momentum nélkül.

Guggolással ki tudott jutni a helyzetből. A szélvirág keskeny, a jelzése messziről nehezen látható, az emelése pedig hosszú repüléshez kevés. Tamás helyi tárgy- és játékosemelőként szívesen megtartaná. Felszállásra is bevált. A helyi geometria és a siklás közbeni megtorpanás a 0.2.1-dev változatban még változatlan.

Tamás kipróbálná a Shift + Space vezérlést. Tetszik neki a halk, helyhez kötött hang és a természetes repülést jutalmazó kisebb kopás. A Windborne egyelőre terv. A helyi szélhangot a biom háttérhangja mellett külön kell megítélni.

> Az is lehet, hogy a void fölé lenne érdemes sokkal szélesebb és sokkal magasabbra vivő updraftokat tenni, amik csak az elytra-val repüléskor emelnek.

### Nagy légáramlatok · megbeszélés alatt

Tamás a biomoktól független, kockázatos, rakéta nélküli utazást szeretné kipróbálni. A távoli áramlatot a sisakba foglalható Echo Lens vagy egy repülősisak mutathatná. A korábbi részecskés olvashatóság a helyi emelőknél marad. A nagy áramlatnál ne takarja el részecskefal a kilátást.

Javasolt első próba egy szigetektől szigetekig vezető út, amely oda-vissza teljesíthető egyenes átrepülésekkel. A fizikai emeléshez elég legyen a nyitott szárny. A lencse távolról a feláramlás alakját és irányát tegye láthatóvá. A széleken gyenge, belül határozott, fokozatos emelés őrizze meg a vízszintes lendületet. A kamera és a látómező maradjon a játékos irányítása alatt. Gyors körözés nélkül is nyerjünk elég magasságot a következő áramlatig.

Az első teszten mérjük meg, mennyi magasságot veszítünk két áramlat között, és mennyit nyerünk középen, illetve szélen átrepülve. Az elvétett megközelítés után legyen választás visszafordulás, alacsonyabb útvonal és tartalék rakéta között. A void maradjon veszélyes. A méretek és gyakoriság még nincsenek eldöntve.

### Második visszajelzés és Void Currents · 2026. december 13.

> Működik a shift+jump -os megoldás. Azon még gondolkozok, hogy érdemes lehet fordítva bekötni, hogy az elytra legyen shift+jumpra kötve, mert azt ritkán kell nyitni, és repülésenként csak egyszer, míg a dupla ugrás sokkal gyakoribb.

Az első hosszú repüléshez megtartottuk a már kipróbált kiosztást, hogy a megszokott szárnynyitással lehessen megítélni az emelést. A fordított változatot később építkezés és váratlan zuhanás közben is érdemes összehasonlítani vele.

A külön rajthely a belső és a külső szigetek közötti üres térben van. Így ugyanaz az út többször kipróbálható terepakadályok nélkül. Az első kérdés, hogy a játékos már az egyik áramlatban észreveszi-e a következőt, és marad-e izgalom az útvonal megválasztásában.

### Első hosszú repülés a kertből · 2026. december 13.

Tamás hosszú távot is repült. A türkiz és a lila együtt különösen tetszett neki. Először az egyes szalagokat próbálta eltalálni, majd ráérzett a köztük lévő széles feláramlásra. A voidba zuhanáskor a lilát leáramlásként értelmezte. Mindkét szín ugyanazt az oszlopot rajzolja ki, a zuhanás pontos oka ismeretlen. Ha később valódi leáramlás kerül be, célszerű az alakjával és mozgásával is megkülönböztetni.

Körözve kb. Y=155-ig jutott, legalább Y=200-ig szeretne emelkedni. A 0.2.6-dev változatban Y=200 fölött kezd el gyengülni az emelés. Az alsó határt, az erősséget és a sűrűséget meghagytuk, így külön megítélhető a magasságtartalék hatása.

### A sárkányrepülés kihívása

> Így nincs meg az sárkányrepüléses kihívás, hogy fel kelljen tekernem magasra ahhoz, hogy elérjem a következőt.

Tamás mérsékelt ritkítást javasolt. A korábbi egyenes próba 1469 blokkon 94 blokk nettó emelkedést adott. A magasabb határ így különösebb útvonalválasztás nélkül is elérhető volt. A cél, hogy rövidebb szakaszokon megmaradjon a kényelmes átsiklás, hosszabb útra pedig megérje magasságot gyűjteni. A kényelmes ív és a gyors helyben forgás között VR-ban különösen nagy a különbség.

### Változó termikek és égi útvonalak · 2026. december 13.

> Eszméletlen jól néz ki, és működik is. A játékélményt már adja.

> Nem is cél hogy nehéz legyen, de legalább egy kicsit el kelljen gondolkodni azon, hogy "Menjek-e még fentebb, ha esetleg nincs új Void current elég közel?"

Tamás továbbra is sűrűnek érzi az áramlatokat. Szeretne eltérő szélességű, erejű és dőlésű termikeket, amelyek idővel elhalnak, és máshol születnek újak. A következő próbán érdemes figyelni, hogy a szalagokról még az elindulás előtt megítélhető-e, melyik emelésre lehet számítani.

Vitaindító a jóval ritkább, akár ezer blokk hosszú, enyhén kanyargó vízszintes sodrás. Aki az irányába repül, magasságvesztés nélkül gyorsabban haladhat. Nyitott kérdés, hogy csak a termikek tetején vagy más magasságokban is elkapható legyen, és visszafelé mennyire lehessen ugyanarra az útvonalra számítani.

### Döntés a Void Streamekről és az életciklusról · 0.2.8-dev

> Idővel a mostani türkizes színre váltana egyre több fény csík.

> Az állandóaknak én a szélességét/helyzetét/erősségét... szintén állandóra hagynám.

Az állandó streameket visszatérő utazásokhoz is meg lehet tanulni. A helyük, ívük, magasságuk, szélességük, irányuk és erejük időben változatlan. Az első próbán gyöngyházfehér és arany fényt kaptak, így már messziről elkülönülnek az átmeneti áramlatok összes fázisától.

Az időszakos stream egy termikből ágazik ki, annak életkorát és színeit követi. Így ugyanazt a jelzést elég egyszer megtanulni. A levendulaszínű szálak fokozatosan türkizre váltanak, néhány lila megmarad. A mélyibolya az elhalást jelzi. A szalagok mozgása a pillanatnyi erővel változik. Az alak mutatja, hogy fölfelé vagy oldalra visz a szél.

A kanyarokat a játékos követi. A sodrás a haladási irányhoz igazodva segít, a kamerát szabadon hagyja. A próba kérdése, hogy kényelmesen tartható-e az ív, és elég korán felismerhető-e az irány és az elhalás. Alacsonyan gyakrabban kelljen mérlegelni még egy kört, magasról pedig legyen idő választani a távolabbi lehetőségek közül.

### A 0.2.8-dev próbája és döntések a 0.2.9-dev változathoz

> Kezd egy új egyénisége lenni az endnek, tetszik amerre tartunk.

> Nem tudom viszont ránézésre megkülönböztetni a születésben lévő és a meghaló emeléseket.

A világoslila születést mentazöld és lime váltja, így már a rövid, gyenge szálak is elkülönülnek az elhaló ibolyától. A játékos a hullámzó áttetszőséget az elmúlás jelének olvasta. Ez korábban végig jelen volt. Most a vége felé külön sötét hullám fut át az összes szálon egyszerre, kizárólag látható jelzésként. Az időszakos streamek saját színsort kaptak a baracktól a korallon és málnavörösön át a bordóig. Az állandó útvonalakon a kedvelt arany megmarad, fehér helyett borostyán és réz társul hozzá. A hosszabb utazásért a végpontok távolsága másfélszeresre nőtt.

> Az elytra durability-je ne fogyjon, amikor emelésben, vagy void stream-ben vagyok.

Az aktív emelésben és a sodrással repülve szünetel a siklási kopás. Ezzel az ügyes útvonalválasztás tartósan kifizetődik. Szabad siklásnál megmarad a tartósság szerepe.

**Wind Spire.** Az End anyagaiból hazavihető és újraépíthető állandó feláramlás összeköti a felfedezést az otthoni építkezéssel. A három méret különböző feladatokhoz jó. Üzemanyag helyett a gyűrű épsége és a szélszívre adott redstone-jel számít. A szabályos spirál és a dimenziónkénti szín segít azonosítani a forrást. Az Echo Lens nélkül a szalagok rejtve maradnak, így több torony sem takarja el az épületeket.

Tamás a fokozatos fékezés után teljesen biztonságos érkezést választotta. Túl késői belépéskor még járhat sérülés. A nagyobb ugrás, az erősebb légi lépés és a zuhanásfékezés csak az épített oszlopok sajátja, hogy a természetes termikeknél maradjon tétje a szárnynyitásnak.

### A sárkánysziget körüli szél · nyitott ötlet

Tamás a harc alatt kizárná az időszakos áramlatokat a központi szigetről. Az oszlopokon kívül alacsony, végtelen körpályát képzel el, amelyről állandó ágak vezetnének át a külső szigetekig. Az üres sávban elsőre csak ezeket hagyná meg. Még nyitott az irányok elosztása, a magasság, az ágak száma és az, mikor jelenjen meg a kör. A 0.2.9-dev ezt nem tartalmazza. A repülési próba jelenleg éppen az üres sávban használ termikeket, ezért változtatáskor a próba útvonalát is át kell gondolni.

### A 0.2.9-dev próbája és az Eternal Current

> Tetszenek a színek, rendesen el is különülnek. Jó az is hogy az elytra nem veszít durability-t a stream-ekben és current-ekben.

> A zuhanás tompítás tetszik ahogy meglett. A nagyobb ugrás is jó. És külön élmény, hogy a cipővel a dupla ugrást is gyönyörűen rá lehet tenni :)

Maradnak az új színek, a spirál, a tartósság és az ugrás beállításai. Tamás a kapcsoláskor mindkét irányban alulról felfelé haladó változást szeretne. A szél fizikai hatása azonnal követi a kapcsolót, hogy a redstone-vezérlés kiszámítható legyen. A Netherben a kisebb oszlopok túl rövidek voltak. A méreteket úgy választottuk, hogy szabad légtérben a legkisebb is legalább 150 blokkot emelhessen, a tető fölött is.

> Nekem is a B és a D tetszik. A D praktukusabb. Legyen a D, ha nem tetszik, akkor meg átalakíthatjuk a B-re.

A választott D változatban a körre öt kivezető és öt visszavezető ág csatlakozik. A párok külső végeit azért hoztuk egymás közelébe, hogy kifelé repülve már látszódjon a hazaút is. A B változatban körben egyenletesebben oszlanának el a felváltva kifelé és befelé tartó ágak, így nagyobb út lenne megtalálni a visszautat. A kör neve Eternal Current. Az első győzelem előtt a harc környezete szélcsendes. Utána a tartós útvonalakra építők miatt az újraidézés nem zárja le a hálózatot.

## 2026. december 14. · Inverted Peaks · 0.3.0-dev

> Összességébe véve az az élményem, hogy már van egy ötletkezdemény, de "még nem járja át a lélek".

Tamásnak bevált a lépték, a szintkülönbség és a sziklán átfutó Void Stream. A barlang és az átrepülőkapu túl szabályos, a híd személytelen, a fennsík felülről üres volt. A zene is hagyott ilyen hiányérzetet. Az új tájon fontos szempont, hogy megmaradjon a csend és az építkezésre hívó üres tér. A kristályoknál az ametiszt sarjadását és a cseppkő hosszú, csúcsba futó alakját képzeli el. A további növekedéshez feláramlást, a szürethez saját nyersanyagot szeretne.

A második próba ugyanonnan indul, hogy könnyű legyen összehasonlítani az elsővel. A legfontosabb visszajelzés az lesz, akadt-e olyan hely, ahol Tamás magától időzött, vagy ahová szívesen visszatérne.

## 2026. december 14. · Inverted Peaks · 0.3.1-dev

Tamás a második bejárást határozott javulásnak érezte. Az egyetlen nagy hegy kis kísérőivel még nem adta meg a kívánt léptéket. Több eltérő alakú és magasságú nagy tömeg, ívesebb hidak, tagoltabb falak és sötétzöld, mászható indák felé indultunk tovább. A feláramlások ritkábbnak tűntek, ezért ellenőriztük az eloszlásukat. Jöhet az első bálna és egyetlen indító a sok külön fájl helyett.

Az első zene lassúsága, csellója és az elmúlás érzése volt közelebb a célhoz. Ami hiányzott, az egy magasabb, halk dallam, a korábbi életekből ismerős otthon és a hála érzése. A következő próbán külön figyeljünk rá, hogy megmarad-e ez a személyesség több bejárás után is.

## 2026. december 14. · Inverted Peaks · 0.3.2-dev

Tamás a léptéket, a dekorációt, a mászható indákat, a lencsés látványt és az íves hidat is szeretné megtartani. A zene mély szólamai, tempója és hangulata beváltak. Még gondolkodik a magas dallamon, addig a harmadik változat marad. A képeken a két oldalstég szögletessége és a kisebb szigetek üres oldala látszik. Ide egy félkész hajót, működő hajógyárra utaló építményeket és a kis szigeteken kevés díszítést kért.

Az emlékbálna alig tért el attól, amilyennek elképzelte. A Shiftes leválás után tapasztalt átesés illik a szellemlényhez. Tamás azt szeretné, hogy a bálna kérésre saját termiket hozzon létre, 15–20 másodperc alatt ússzon oda, majd az utassal körözzön benne. A személyesség és a hátralévő élettartam miatt a közelben lévő másik áramlat mellett is érdemes újat kelteni. A szárny javítása a regenerálódás helyett még felvetés. A void fölött szabadon álló termikek egészen a void pereméről indulhatnának.

## 2026. december 14. · A negyedik hegyvidéki bejárás után

> Az majdnem mögöttem jelent meg. És a bálna rengeteg idő alatt fordul irányba.

Tamás a bálna emelését már kipróbálta. A célpontot ezentúl a bálna előtti sávban keressük, hogy megmaradjon a nagy állat lassú mozgása. Az ugrást tartva legyen ideje a játékosnak meggondolni magát. A megtelt csík azonnal indítsa az emelést. A három perc és az 1,2 másodperces töltés az első kipróbálandó értékek.

> És a fordított hegyes biome egy kicsit még túl élettelen. Ezt most szó szerint értve.

Két különböző méretű és ritmusú, szelíd lakót kapott a hegyvidék. Az idézhető őrző egyelőre [ötlet](VISION.md#az-apályjáró--vitaindító). A következő bejáráson érdemes megfigyelni, elég gyakran akad-e találkozás, és maradnak-e csendes helyek.

Az első győzelem látványát Tamás még nem látta. A kért sorrendet külön próbából lehet megítélni. A korábbi sárkánygyőzelem utáni világ ugyanúgy használható tovább.

## 2026. december 14. · Visszatérés a hegyvidékre

> A sárkány első megölése után tetszik amit láttam.

Az első megjelenés sorrendjét megtartjuk. Az újraidézésnél a külső utaknak végig járhatóknak kell maradniuk.

> Értem hogy spirit animal, de rendesen járjon, a lábaival.

Tamásnak mindkét állat megjelenése tetszett. A képeken forduláskor az őz türkiz háta alól előbukkant a test sötét felső lapja. A leltárban a lencse a fej tetején látszott. Az Endermanek elleni védelem működött. A következő bejáráson a talajfogást, a fordulás közbeni felületeket és a hajóácsok ajánlatát érdemes megfigyelni.

## 2026. december 14. · A külső végpontok és a bálna jelzése

> Plusz furcsállom, hogy a külső szigeteknél ezek az áramlatok aztán tényleg a semmiből erednek, és a semmibe tartanak.

Tamás a gyűrűt kicsit fiatalabb termiknek képzelte el. A mentazöld szálak az elágazásoknál adnak támpontot. A külső végeknél a szalagokat egy-egy kör alakú építmény fogadja. Érdemes megnézni, közeledéskor mennyire egyértelmű a leszállóhely és a hazafelé induló irány.

> Viszont túlságosan szem előtt van. Túl domináns. A csík se kell amíg nem nyomtam le a space bar-t.

A bálna állandó felirata helyett a regenerálódás mellé került a farokúszó. A rövid súgó a leltárból érhető el. A következő bejáráson azt érdemes figyelni, hogy a tájat nézve is elég feltűnő-e a töltés vége.
