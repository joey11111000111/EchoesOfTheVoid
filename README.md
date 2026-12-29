# Echoes of the Void

Minecraft Java 26.1.2-höz készülő Fabric-mod az End felfedezéséről, a repülésről és az otthonteremtésről.
A 0.4.0-dev változatban megidézhető A mélység özvegye. Az Eternal Current külső végpontjain kör alakú kikötők várnak. A bálna hátán egy kis ikon jelzi, mikor kérhetsz emelést. Az Eternal Current köti össze a sárkányszigetet a külső szigetek övezetével. Az aktív emelésben és a sodrás irányában használt Void Streamben megáll az elytra repülés miatti kopása. Szabad sikláskor és a rásegítést elengedve a szárny a szokásos módon kopik.

## B – Az erőd belsejében

A [Play.bat](Play.bat) **B** gombja az S próbából ismert erőd egyik távoli folyosóján indít, minden alkalommal külön másolatban. A sima Visszhanglencsét, a gyémántmellvértet, nadrágot és csizmát már viseled, a másik kezedben pajzs van. A gyorshelyeken kard, csákány, ásó, fáklya, építőkő, létra, vizesvödör, aranyrépa és 64 Eye of Ender vár.

Az **éjjellátós lencse** a leltár első sorának bal szélén van. Mellette baltát, íjat, nyilakat, endergyöngyöket és gyémántsisakot találsz. A próba békés túlélő módban indul, tárgymegtartással és esési sérülés nélkül. A sablon helye `run-inside/template`.

## S – Stronghold és Echo Lens

Indítsd el a [Play.bat](Play.bat) fájlt és nyomd meg az **S** gombot. Minden alkalommal a felszíni tábor friss másolatát kapod az Overworldben. A korábbi próbák külön mentésben maradnak. Békés túlélő mód, bekapcsolt tárgymegtartás, kikapcsolt esési sérülés.

1. A jobb oldali munkapadnál ellenőrizd a receptkönyvet. Kapcsold ki a csak elkészíthető receptek szűrőjét. A Visszhanglencse receptje kezdetben ismeretlen.
2. A bal oldali ládából tedd a leltáradba az első Eye of Endert. A receptet már ekkor meg kell kapnod. Összesen 64 szem, három bőr és egy távcső van a ládában.
3. Készítsd el a [Visszhanglencsét](#receptkönyv-és-echo-lens), és vedd fel a sisak helyére. A tábor még kívül esik a hatótávon. Az első szakaszon használd az Eye of Endert. A C csak nagyít.
4. A portál középpontjától 96 blokkon belül halvány, szaggatott türkiz fény mutatja az irányt. Ez a vonal a földön is átvezet, ezért ásáskor figyelj a lábad alá. Az erőd járataiban a folytonos fény távolságtól függetlenül a járható utat mutatja. Próbáld ki, hogyan változik, ha elfalazod, majd újra megnyitod az utat.

A szaggatott rész akadályt vagy bizonytalan útvonalat is jelezhet. A lencse csak betöltött tereppel dolgozik. Az S próba sablonja a `run-stronghold/template` mappában marad.

## A mélység özvegye · párbaj a függő ketrecben

Indítsd el a [Play.bat](Play.bat) fájlt és nyomd meg a **W** billentyűt. A szerkezet már készen áll. Ha indulhat a harc, kattints jobb gombbal az [emelvény közepén álló medencére](docs/tidal-basin.png). Ha eltávolodtál, a rajthelyre az `/execute in minecraft:the_end run tp @s -1720.5 82 7092.5 0 12` paranccsal térhetsz vissza.

**R – Éghorgony kipróbálása a győzelem után.** A [Play.bat](Play.bat) R gombja minden alkalommal a W sablon friss másolatát nyitja meg. Az Éghorgony a medence tetején áll. Jobb kattintással rögtön megnyithatod a menüjét. A felszerelésed mellé 64 gravititszilánkot és egy Echo Lenst kapsz. A perem megtekintéséhez vedd fel a lencsét a sisak helyére.

**Sky Anchor és bontás.** Lebegés közben minden szerszámmal és üres kézzel is a talajon megszokott sebességgel bonthatsz. Az aktív mezőben a játékos által kibányászott blokkokból kieső tárgyak kis lendület után a bontás közelében lebegnek. A kézzel eldobott tárgyakra ez nem hat. A lebegő tárgyak felvehetők és a szokásos idő után eltűnnek. Ha az utolsó lefedő mező megszűnik, újra leesnek. A párbaj belső terében a horgony ezt a védelmet sem adja.

A W próbában a békés állatok megjelenhetnek, a szörnyek természetes megjelenése ki van kapcsolva. Így a következő párbajhoz is összegyűjtheted a hozzávalókat. Az R próbában a természetes mobmegjelenés továbbra is ki van kapcsolva.

Korábbi W mentésben előbb a `/gamerule minecraft:spawn_monsters false`, majd a `/gamerule minecraft:spawn_mobs true` paranccsal állíthatod be ugyanezt. A dagályőzet a magas fennsíkokon, a harangrákot fedett üregekben keresd. Időzz a talaj közelében, mert a játék néhány másodpercenként a közeledben keres megfelelő helyet az állatoknak.

A próbában normál nehézségű túlélő mód, bekapcsolt esési sérülés és megtartott felszerelés vár. A szigeten a sárkányt egyszer már legyőztük. Mind a négy gyémántpáncéldarabon Protection IV van. A pajzs a másik kézben, a két Sharpness V-ös gyémántfegyver, a 64 aranyrépa, a 16 endergyöngy és az első 64 repülési rakéta a gyorselérési sávban van. A Power V-ös íj a 6-os gyorshelyre került. Az elytrát, a második 64 rakétát és a két 64-es köteg nyilat a leltár első sorában találod. A repülés választható. A lencsét bátran otthon hagyhatod.

A **W** próbában a pajzson Unbreaking III van, az íj mellett a 7-es gyorshelyen pedig 64 aranyalmát találsz.

**A párbaj kezdetén a ketrec bezárul.** Mindenki a medence közelében, a küzdőtéren készüljön fel. Aki csak nézné, a négy különálló lelátó egyikéről figyelhet. A harc végéig a belső térben a saját Éghorgonyod hatása szünetel, akkor is, ha a mező kívülről nyúlik be. A kitéréshez nem kell lépcsőkkel számolnod a központi emelvényen kívül. A ketrec alatt a void van. Kilépés előtt állj szilárd talajra. Megszakított harc után a felajánlások megmaradnak.

Halál után ugyanabban a világban ismét megérintheted a medencét. A készleteid fogynak és a tárgyaid kopnak. A **W** minden új indításkor friss másolatot készít a `run-widow/template-cage` sablonból, így azonos felszereléssel is újrakezdheted. A korábbi menetek megmaradnak a `run-widow/saves` könyvtárban.

<details>
<summary>Megidézés másik világban és a jutalom használata</summary>

Az új Shores of Longing-hegységek nagyjából negyedében található ketrec. A már bejárt területeken a meglévő medencénél lehet elindítani a párbajt, a régi terep megmarad. Üres főkézzel kattints jobb gombbal egy dagályőzre és egy harangrákra. Egy állat egy játéknap után ad újra tárgyat. Az agancságat, a levedlett lemezt, a gravititszilánkot és egy endergyöngyöt tetszőleges sorrendben helyezd be jobb gombbal. A következő kattintásra indul a harc. Békés módban az Özvegy alszik.

Az idézéshez túlélő módban kattints a medencére. A közvetlenül fölötte lévő blokk legyen üres, és az emelvény lépcsőin se legyen Éghorgony. A kikapcsolt horgonyt is vedd le. A már beadott tárgyak megmaradnak, amíg szabaddá teszed a helyet. Győzelem után a következő párbajhoz újra össze kell gyűjtened a négy hozzávalót.

Nyolc üveg közé tett gravititszilánkból nyolc Örvényüveg készül. Négy blokkot negyedfordulatonként más irányba nézve tegyél le, hogy a minta összeálljon. A 16 Zátonyrácshoz rakj alulra három vasrudat, föléjük középre egy gravititszilánkot, a két szélére még egy-egy vasrudat.

A győzelem után az [Éghorgony a medence tetején](docs/sky-anchor-dais.png) jelenik meg. Hagyd szabadon a felette lévő blokkot. Ha valami útban van, a horgony megvárja, amíg felszabadul a hely. A helyén beállíthatod, vagy kibányászhatod és magaddal viheted. A korábbi mentésben szélszívbe illesztett horgony üres kézzel, jobb kattintással visszavehető.

Az Éghorgonyon jobb kattintással nyisd meg a menüt. A **Vízszintes** sorban a mező szélességét és mélységét együtt állítod (X és Z), a **Függőleges** sorban a teljes magasságát (Y). Mindkét sorban 8, 16, 24 vagy 32 blokkot választhatsz. A mentazöld vonalak mutatják a választást, a cím alatt az aktuális és a már feloldott méretet látod.

Tegyél gravititszilánkokat az egyetlen rekeszbe, majd a fizetés gombbal hagyd jóvá a két méretet. Az első feloldás ára a két szám összege. Például egy 32 × 32 blokkos, 8 blokk magas mező 40 szilánkba kerül. Ha később 32 blokk magasra bővíted, még 24 szilánkot fizetsz. A teljes ár legfeljebb **64 szilánk**. A két irányban külön megmarad a legnagyobb feloldott méret. Ezen belül az átméretezés és a **Ki** gombbal a kikapcsolás ingyenes. A horgony működés közben nem fogyaszt. Kibányászáskor a feloldások elvesznek, a fel nem használt szilánkok kiesnek.

A mezőben felszerelés nélkül is lebegsz. Space emel, Shift süllyeszt, elengedve megállsz. Lebegéskor a sprint kétszeres vízszintes tempót ad a látószög tágítása nélkül. Talajon marad a megszokott séta és sprint. A nyitott elytrát a mező nem fékezi. A Visszhanglencsén át halvány hullámok jelzik a határokat. Ha öt blokknál közelebb érsz valamelyikhez, a lábadhoz legközelebbi pontján körök futnak szét. **Bármilyen redstone-jel kikapcsolja a lebegést**, a jel megszűnésekor visszatér a kiválasztott méret.

**Lencse nélkül is látod, hol ér véget a mező.** Belépéskor az Éghorgony ikonja azonnal megjelenik jobb felül a pozitív hatások mellett, kilépéskor rögtön eltűnik. Ha a lábadtól legfeljebb két blokkra van a mező széle, az ikon finoman pulzál. Ez az alsó és felső határra is érvényes. Egymásba érő mezőknél csak a közös terület külső széle számít. A leltárban az ikonra mutatva is ellenőrizheted a jelzést.

</details>

## Szélcsend az első sárkánygyőzelem előtt

Az End teljes területén az első győzelem oldja fel a természetes Void Currenteket és minden állandó és időszakos Void Streamet. Saját Wind Spire és bálnától kért emelés előtte is működik. Az újraidézés nem zárja vissza a természetes szeleket. Régi, győzelem előtti világban csak rakétatartalékkal indulj el a peremről, akkor is, ha korábban ugyanott volt szél. A már létező mentéseket az indító nem módosítja. Az 5-ös próba eleve győzelem utáni.

## Receptkönyv és Echo Lens

A [Play.bat](Play.bat) próbáiban az **S és B kivételével** belépéskor megkapod a mod munkapados receptjeit, korábban elkezdett világban is. Nyisd ki a munkapadnál a zöld könyvet. Ha csak az alapanyagokból éppen elkészíthető tárgyakat látod, kapcsold ki a szűrőt. A két erődpróbában és a normál világokban a szokásos receptfeloldás működik.

A Visszhanglencsét (Echo Lens) már az első End-utazás előtt elkészítheted. A receptet normál játékban az Eye of Ender megszerzése oldja fel. A munkapadon két egymás alatti sort tölts ki.

| Bal | Közép | Jobb |
| --- | --- | --- |
| Bőr | Bőr | Bőr |
| Eye of Ender | Távcső (Spyglass) | Eye of Ender |

A sisak helyére felvett lencsével tartsd nyomva a **C** gombot a háromszoros nagyításhoz. A görgővel a 3×, 4⅔×, 6⅓× és 8× fokozatok között válthatsz. Közben az egér finomabban céloz, a gyorshelyed változatlan marad. Felengedéskor visszatér a normál látószög. A billentyűt a játék vezérlési beállításaiban átállíthatod.

Az **Éjjellátás (Night Vision)** könyvére minden kincsesláda külön esélyt ad. A stronghold könyvtárában, folyosóin és kereszteződéseiben ez ládánként **5%**, az End City és az End Ship ládáiban **10%**. A már kisorsolt zsákmány változatlan marad.

Üllőn tedd a lencsét balra, a könyvet jobbra. A hatás viselés közben folyamatos. Ha a természetes fényeket szeretnéd látni, vedd le vagy cseréld sima lencsére. A bájitalod ideje közben a megszokott módon telik. Túlélő módban ez a lencse egyetlen varázslata. A lencse nem ad páncélpontot és nem kopik.

## Az első sárkánygyőzelem · ismételhető próba

A [Play.bat](Play.bat) **9-es** pontja minden alkalommal a győzelem előtti állapotból indít. A sárkány a kilátó előtt lebeg, egy életponttal. Mind a tíz kristály eltűnt. Az Echo Lens és az elytra rajtad van, a Quick Charge III-as nyílpuska töltve, a másik kezedben 64 rakéta. Minden rakétában hét tűzijátékcsillag van, a repülési idő 1. A sárkány törzsét célozd. A szárnyvég találata túl messze lehet a testtől.

Maradj a kilátón a halálanimáció végéig. A kapu megnyílásától számítva kb. 3,2 másodperc alatt emelkedik fel a spirál. Utána 5 másodperc alatt fut körbe a gyűrű egy irányban, majd 6 másodperc alatt nyílnak ki az ágak a külső szigetek felé. A kör közeli szakaszához nézz hátra is. Az F1 elrejti a kezelőfelületet.

Normál nehézség, megtartott felszerelés, kikapcsolt esési sérülés. A lencse minden világban véd az Endermanek tekintet miatti haragjától, szabadon hagyja a látómezőt. A már feldühített lényeket nem békíti meg. A kilátóra az `/execute in minecraft:the_end run tp @s -88.5 114 24.5 -90 0` paranccsal térhetsz vissza.

A sablon a `run-dragon/template` könyvtárban marad. Minden indítás új `run-dragon/saves/FirstVictory-…` mentést hoz létre, így a korábbi próbák is megmaradnak. Ezek idővel sok helyet foglalhatnak. Az 5-ös menüpont továbbra is a győzelem utáni, tartós repülési próba.

## Shores of Longing · negyedik játékpróba

Indítsd el a [Play.bat](Play.bat) fájlt, majd nyomd meg az **1**-et. A negyedik próba a `run-yard/saves/InvertedPeaksIV` mappába ment. A **2–4** menüpontban a három korábbi hegyvidéki mentésedet találod, a legújabbtól a legrégebbi felé. Minden világ a friss moddal nyílik meg. Az első látképhez érdemes megvárni a távoli szigetek betöltését. Az új világ 22 chunkos látótávolsággal indul, ezt a videóbeállítások között csökkentheted.

Az elytra és a csizma már rajtad van. A lencse a gyorselérési sávban vár, hogy először szabadon láthasd a tájat. Sétálj le a peremről, majd nyomj Shift + Space-t, és engedd fel a Shiftet. A szélhez vedd fel a lencsét a sisak helyére. A mély sodrásokból kilépve kevés magasságod marad, legyen kéznél rakéta. Békés túlélő mód, megtartott felszerelés, kikapcsolt esési sérülés. A void továbbra is halálos.

A harmadik és a negyedik próba rajthelyére az `/execute in minecraft:the_end run tp @s -1591.5 138 6709.5 0 5` paranccsal térhetsz vissza. A két régebbi világban a cél `-1661.5 116 6780.5 -20 1`.

Az End betöltése után a biom első felkeresésekor 10% az esélye, hogy a *Longing* rögtön elindul. Egyébként 9–14 percet vár. A biom határának átlépése nem indít új sorsolást. Ha végig itt maradsz, két természetes indulás között nagyjából 12–17 perc telik el. A szélhangot a környezeti hangok, a zenét a zene hangerőszabályzója kezeli. A tájzenét és a korábbi változatokat külön is meghallgathatod.

- *Longing* – `/playsound echoes_of_the_void:music.harp_echoes music @s`
- *What the Sea Remembers* – `/playsound echoes_of_the_void:music.sea_memory music @s`
- *Soundings – Returning Tide* (eredeti) – `/playsound echoes_of_the_void:music.soundings music @s`

Az Özvegy elleni harc alatt végig a *Cage* szól. A lebegés kezdetén megszakítás nélkül folytatódik, győzelemkor és vereségkor leáll. Ha győztél és a biomban maradsz, körülbelül 12 másodperc múlva elindul a *Longing*. A *Cage* külön is meghallgatható a `/playsound echoes_of_the_void:music.battle_in_the_cage music @s` paranccsal.

<details>
<summary>Hajógyár és elytrajavítás</summary>

A hajó kabinjának ládájában a *Longing* és az *Arena* lemezre külön-külön 15% az esély. Akár mindkettőt megtalálhatod egy ládában. Az *Arena* a ketrecben hallható *Cage* felvételt játssza le.

Az 1-es próbában keresd a félkész hajót és a mellette futó pallókat. Jobb kattintás egy hajóácsra megmutatja a javítás árát és az elytra tartósságát. Egy gravititszilánkért (Gravitite Shard) teljesen helyreállítja a szárnyat. A neve és a varázslatai megmaradnak. Csak a megerősítéskor fizetsz.

Ha több pár van nálad, vedd a fő kezedbe azt, amelyiket javíttatnád. Egyébként a sérült, viselt elytrát ajánlja fel először. A szilánkot a függő kristály csúcsáról gyűjtheted. Gyors próbához használható a `/give @s echoes_of_the_void:gravitite_shard` parancs is.

</details>

<details>
<summary>Mászás és a szellembálna</summary>

Az égindán tartsd nyomva a Space-t. A peremre kapaszkodó indák tetején lépj a szikla felé. A boltozatról lógó szálak végén nézz körül, mielőtt elengeded őket.

A két új lakót a korábbi hegyvidéki mentésekben is megtalálhatod. Érdemes gyalog körülnézni a magas fennsíkokon és a fedett üregekben is. Békés módban, bekapcsolt lénymegjelenéssel is előjönnek.

A bálna hátának közepére érkezz felülről. A hátán ülve regenerálódsz. A regenerálódás mellett színes farokúszó jelzi, hogy kérhetsz emelést. A szürke ikonon a hátralévő másodperceket látod. A leltárban vidd az egeret a farokúszóra a rövid súgóért.

Tartsd nyomva az ugrást (alapból Space) 1,2 másodpercig. A vékony csík töltéskor jelenik meg, korai felengedéskor eltűnik. Teljes töltésnél automatikusan elhangzik a válasz, a csík felvillan és a bálna elindul. A lencsén át láthatod az új termiket. Ha a bálna előtt nincs elég hely, engedd fel a gombot és kicsit később próbáld újra.

Egy utazás alatt egyszer kérhetsz sikeresen emelést. A következőhöz újra fel kell szállnod, és az előző sikeres kérés óta három percnek kell eltelnie a világban. A várakozás játékosonként számít, másik bálnára szállva és újranyitás után is.

A bálna nagyjából 17,5 másodperc alatt úszik oda. Amíg rajta maradsz, köröz a feláramlásban. A Shift megnyomásával szállhatsz le róla. Legyen rajtad elytra, és amikor zuhanni kezdesz, nyisd ki Shift + Space-szel. Engedd fel a Shiftet, hogy működjön az emelés. A termik egy ideig tovább él, később fokozatosan elcsendesedik.

</details>

<details>
<summary>Gravitite termesztése és a szilánkok felhasználása</summary>

A próba felszerelésében három sarjadó déropál van. Építs egy 5×5-ös Wind Spire-t, és helyezd az egyik sarjadó tömböt 20 blokkal a szélszív fölé. Bontsd vissza az ideiglenes támaszokat. A csúcs alatt maradjon szabad a levegő útja. Természetes Void Current is jó, amíg aktív. A vízszintes Void Stream nem táplálja a kristályt.

A közelben maradva a kristály véletlenszerű időközönként egy blokkal nyúlik lefelé, legfeljebb 14 blokkig. A szél elültével megmarad az addigi hossz. Üres kézzel jobb kattintás a csúcsra egy szilánkot ad, ha van helyed, rögtön a felszerelésedbe. A tő tovább nőhet. Négy szilánk négyzetben árapályüveget ad. Egy purpurblokk körül keresztben négy szilánkból kikötői lámpás készíthető.

</details>

**Régebbi próbavilágok.** A hegység a külső End újonnan generált területein jöhet létre. A már elkészült terepet nem alakítjuk át. A régi és új területek találkozásánál éles határ maradhat. Egyes távoli streamek magassága a már bejárt helyeken is változik, ezért verzióváltás előtt érdemes leszállni. A próbaindító a többi világtól elkülönítve fut.

## Eternal Current · a sárkánysziget körül

A [Play.bat](Play.bat) 5-ös menüpontjában már megvolt az első győzelem. A fénycsík mentén sétálj le a peremről, nyiss szárnyat és nézz vízszintesen. Ha a körön maradnál, folyamatosan kanyarodj jobbra. Kifelé a balra leváló ibolyás szálak ívét kövesd. A visszaúthoz a szomszédos, ellenkező irányú ágat keresd. A platformra az `/execute in minecraft:the_end run tp @s 150.5 106 0.5 0 0` paranccsal térhetsz vissza.

Normál játékban az első sárkánygyőzelem után alakul ki a hálózat. A későbbi újraidézéskor is megmarad. A kör sugara 150 blokk, a sodrás 36 blokk széles. A kör és az ágak középvonala Y=100 magasságban fut. A három útvonalpár tengelyei 120°-onként követik egymást. A külső végek nagyjából 1100 blokkra vannak a középponttól, egymástól páronként 156 blokkra. A kör mentazöld és türkiz árnyalatai segítenek elkülöníteni a gyűrűt az ibolyás ágaktól. Az 1024 blokk sugarú belső térben nincsenek véletlenszerű termikek és streamek. Saját Wind Spire-t itt is építhetsz.

Az első győzelem után a hat külső végponton a terület betöltésekor egy-egy 69 blokk átmérőjű kikötő épül. A burkolat nyilai mutatják az irányt. Érkezéskor ereszkedj néhány blokkot, ha le szeretnél szállni. A hazatérő ág kikötőjében kövesd a nyilakat a peremig, sétálj le, nyisd ki az elytrát, és nézz vízszintesen. A két kikötő között nincs híd.

A régebbi, már győztes világokban is megjelennek a kikötők. Az építés csak levegőt tölt ki, így meglévő építményeknél megszakadhat a minta. A később kibontott részeket a sárkány újbóli legyőzésekor sem építi vissza a játék. Az időszakos áramlatok végpontjai változatlanok.

## Heart of the Void · a hazatérő kapu

A Wind Spire ennek az ősi emelésnek a működését utánozza. A Heart of the Void csak nyitott hazatérő kapunál működik, amíg a sárkány halott. Az újraidézés kezdetén elcsendesedik, a kör és az ágak megmaradnak. Minden későbbi győzelemkor csak a középső spirál épül fel újra. A tojást nyugodtan elviheted.

A kapu mellett ugorj fel, a csúcsponton nyisd ki az elytrát, és körözz a 20 blokk sugarú, 100 blokk magas emelésben. Az Echo Lens láthatóvá teszi a mélylilából levendulán át türkizbe váltó spirált. A felfelé futó fényhullám közben is egyenletesen emelkedhetsz.

## Wind Spire · saját feláramlás

A [Play.bat](Play.bat) 6-os menüpontja a WindSpireGallery próbavilágot nyitja meg. A WindSpireUpdraft és a WindSpirePyramid mentés külön megmarad. A középső térből négy szinten érhetsz el erkélyeket. A kapcsoló a torony szívénél van. Induláskor a II. fokozatot viseled, az I., III. és a sima csizma a felszerelésedben van.

**[A három obeliszk](docs/wind-spire-gallery.png).** A kezdőhelyen fordulj meg, és kövesd a déli hidat. Balról jobbra A a tömör, B a bordázott, C a hasított obeliszk. A C nyílása szemből látszik legjobban. A koronák látszanak, a tornyok nem emelnek. Közös nézőpont: `/tp @s 8.5 116 64.5 0 -18`.

**Drift Boots és Updraft.** A széljáró csizma nyitott szárny nélkül javítja a levegőbeli irányítást. A rásegítés a termikekben kétszeres, a csizma ott az esést is megfogja. A Wind Spire és a természetes termik csizma nélkül nem véd. Egyik sem ad ugrásbónuszt.

A csizmára varázsasztalnál tehetsz Feláramlást (Updraft I–III). Termikben tartsd nyomva a Space-t az emelkedéshez, engedd el a lassú süllyedéshez, Shiftet nyomva gyorsabban ereszkedsz. Az emelkedés rendre 3, 6 és 9 blokk másodpercenként. A termiken kívül vagy varázslat nélkül a második Space a légi lépés. A vízszintes sodrásokhoz továbbra is szárny kell.

**Elytra.** A levegőben tartsd nyomva a Shiftet, és nyomd meg a Space-t, utána engedd fel a Shiftet a rásegítéshez. Széljáró csizma nélkül a Space önmagában is nyitja a szárnyat. A szalagok lencse nélkül láthatatlanok, a felszerelt kristály és az építmény látható marad.

**Építés.** A legfelső réteg egy 5×5-ös, Nacre-ből (gyöngyházból) épített gyűrű. A széltorony szíve (Heart of the Wind Spire) pontosan középre kerüljön a gyűrűvel egy szintben. A sarkok és a szélszív körüli padló szabadon választhatók. Középre, a szélszívre szereld fel jobb kattintással a széltorony koronáját (Crown of the Wind Spire). Az alábbi kis mintán az N a Nacre, az S a szélszív, a pont szabadon választható hely.

```text
.NNN.
N...N
N.S.N
N...N
.NNN.
```

Innen lefelé bővíthető a szerkezet. A második szinthez közvetlenül a felső réteg alatt egy tömör 7×7-es Nacre-alap kell, a harmadikhoz alatta egy tömör 9×9-es réteg. Mindkét alap négy sarka szabadon választható. A felső gyűrű akár a tereppel egy síkba süllyeszthető. A légoszlop a legalsó hiánytalan réteg aljától indul. Ha a szélszív Y=115-ön van, az emelés az 5×5-ös toronynál Y=115-től, a 7×7-esnél Y=114-től, a 9×9-esnél Y=113-tól hat. A játékos lábának magassága számít.

| Külső méret | Éterkő (sarkok nélkül) | Sugár | Legnagyobb magasság |
|---|---:|---:|---:|
| 5×5 | 12 | 12 | 40 |
| 7×7 | 57 | 28 | 100 |
| 9×9 | 134 | 55 | 200 |

A táblázat a szélszív tetejétől mért magasságot adja meg az Overworldben és az Endben. A Netherben szabad térben a három magasság 160, 180 és 200 blokk. A tető fölött az építési határ nem állítja meg a szelet. A középpont fölötti szilárd mennyezet mindenhol korlátozza az oszlopot.

A legnagyobb hiánytalan fokozat működik. A szélszívre érkező redstone-jel 0-nál teljes erőt ad, 1–14 között fokozatosan gyengíti az emelést, 15-nél kikapcsolja. Az emelés a kapcsolást követi. A spirál megjelenése és eltűnése nagyjából három másodperc alatt halad végig alulról fölfelé. A kristály üres kézzel jobb kattintva vagy a szélszív kibányászásával visszavehető. A régi, egyszintes nagy gyűrűk anyagából megépíthetők az új rétegek, és a működéshez a szélkristályt is fel kell szerelni.

**Receptek.** A három szinthez összesen 12, 57 vagy 134 Nacre kell. A korábbi Aetherstone azonosítóját a mod Nacre-re irányítja át. A szélszívhez középre tegyél egy purpurblokkot, a sarkokba égselymet, a fennmaradó négy helyre árapálygyöngyöt. A szélkristályhoz egy árapálygyöngy köré négy gravititszilánkot rakj gyémánt alakban.

A kipróbálható mentésben az esési sérülés alapból ki van kapcsolva. A platformra az `/execute in minecraft:overworld run tp @s 8.5 116 15.5 180 20` paranccsal térhetsz vissza.

## Void Currents · repülési próba Windows alatt

A [Play.bat](Play.bat) menüjében válaszd a 7-est. A konzol maradjon nyitva. A külön világod a `run-currents/saves/VoidCurrents/` könyvtárban marad. Első alkalommal a felszerelés már rajtad van.

1. Nézz vízszintesen a világító sáv mentén, sétálj le a peremről, majd zuhanás közben nyomj Shift + Space-t, majd engedd fel a Shiftet.
2. Célozd meg a fölfelé futó szalagok közös tengelyét. A ferde termik közepét emelkedés közben is kövesd. A teljes szélességükben szabad void fölötti termikek Y=0-ról indulnak, a többiek Y=12-ről. Az alsó határon az emelés még nulla. A következő 20 blokkban erősödik, Y=200 fölött fokozatosan gyengül és Y=235-nél elfogy. A széleken is gyengébb. Ha messze a következő termik, gyűjts magasságot egy széles ívvel. Fentről messzebbre látszanak a szalagok is.
3. A vízszintes szalagok közé bárhol berepülhetsz. Fordulj a fények mozgásának irányába, nézz vízszintesen és kövesd a kanyarokat. A teljes erejű sodrás közepén megtartod a magasságod. Oldalt bármikor kisorolhatsz. A Shiftet nyomva tartva mindkét fajta rásegítést elengedheted.
4. Az Echo Lens láthatóvá teszi a szelet, a repülés erejét nem módosítja. A sisak helyére kerül. A [recepthez](#receptkönyv-és-echo-lens) három bőr, két Eye of Ender és egy távcső kell.

| A szalagok színe | Mit látsz? |
|---|---|
| Mentazöld és lime → türkiz és lila → mélyibolya | Természetes termik születéstől az elhalásig |
| Barack és korall → rózsaszín és málnavörös → bordó | Időszakos stream, 400–1200 blokk |
| Arany, borostyán és réz | A külső szigetek állandó streamje, 600–1800 blokk |
| Türkiz és világoslila, néhány mentazöld és lime szállal | Az Eternal Current köre a sárkánysziget körül |
| Ibolya és levendula, néhány kékes és türkiz szállal | A körhöz csatlakozó ágak mindkét irányban. A fények mozgása mutatja az irányt. |
| Szabályos spirál | Wind Spire az Endben türkiz–mentazöld, kevés lime szállal, az Overworldben égkék–zafír, a Netherben vörös–narancs |

Az elhaló termikeken és streameken sötét hullámok futnak végig. Ha már van mentésed, a korábbi helyeden folytatod a játékot. A régi platform az új szélcsendes sávban áll. Innen az első győzelem előtt vigyél rakétát, vagy használd az Eternal Current külön próbáját.

A békés túlélőpróbában a zuhanási sebzés ki van kapcsolva, halálkor a tárgyak megmaradnak. A void továbbra is halálos. A 0.2.10-dev verziótól újonnan készített próba platformjára az `/execute in minecraft:the_end run tp @s 2065.5 125 -897.5 180 0` paranccsal térhetsz vissza. Régi mentésben ez a platform nincs meg, ott a régi rajthely parancsa `/execute in minecraft:the_end run tp @s 576.5 106 493.5 180 0`.

## Első játékpróba Windows alatt

A [Play.bat](Play.bat) menüjében válaszd a 8-ast. A konzolablakot játék közben hagyd nyitva. A külön kliens közvetlenül az előkészített világba visz. A mentés a `run-gardens/saves/WhisperingGardens/` könyvtárban marad. A játékban a szokásos mentés és kilépés után ugyanitt folytathatod.

1. A széljáró csizma már rajtad van. Ugorj, engedd fel az ugrásgombot, majd a levegőben nyomd meg még egyszer. Földet érés után újra működik.
2. Keress felfelé szálló fényeket. Dobj közéjük egy blokkot, aztán lépj be te is. Guggolással ereszkedhetsz, oldalra mozdulva kiléphetsz.
3. Vedd fel az elytrát a második helyről. A csizma mellett a Shift + Space nyitja a szárnyat. Újabb légi lépésre csak földet érés után van lehetőség.

A szélvirág halk, térbeli hangja a blokkok hangerejével állítható. A kert háttérszele ettől független. Az újonnan előkészített próba tartalmaz munkapadot és két bőrt is, a korábbi mentés felszerelését az indító érintetlenül hagyja.

A próba túlélő módban, békés nehézséggel indul. Csak ebben a mentésben kapcsoltuk ki a zuhanási sebzést és be a tárgyak megtartását. A void továbbra is halálos. Az újjáéledési pont a kertben van. Ha eltévedsz, a próba világában használható az `/execute in minecraft:the_end run tp @s 1928.5 64 351.5 180 9` parancs.

Ez fejlesztői világ. A saját mentésedhez még ne add hozzá a modot.

## Fejlesztői környezet

Java 25, Fabric Loader 0.19.2, Fabric API 0.150.0+26.1.2. A Gradle Wrapper a repó része.
Windows alatt a `dev.ps1` szükség esetén a Microsoft Store-os Minecraft Launcher Java-fordítóját használja.

| PowerShell | Feladat |
| --- | --- |
| `.\dev.ps1 build` | Modcsomag készítése a `build/libs/` mappában |
| `.\gradlew.bat --offline -PclientTests checkPortalPath` | Kerülőút, lépcső, lelépés, áttörés és keresési korlát játék nélkül |
| `.\gradlew.bat --offline -PclientTests -Pstronghold prepareStronghold` | Az S próba előkészítése és ellenőrzése külön világban |
| `.\gradlew.bat --offline -PclientTests -Pinside prepareInside` | A B próba előkészítése, felszerelés, útvonal és külső hatótáv |
| `.\gradlew.bat --offline -PclientTests checkZoom` | A nagyítás fokozatai és átmenetei játékindítás nélkül |
| `.\gradlew.bat --offline -PclientTests -Plens runClientGameTest` | Önálló lencsepróba a recepttől az üllőn át a kép és a görgő ellenőrzéséig |
| `.\gradlew.bat --offline -PclientTests -Pplacement runClientGameTest` | Munkapad lerakása és arénavédelem túlélő és kreatív módban |
| `.\gradlew.bat --offline -PclientTests checkMusic` | A *Longing* indulási esélye, szünetei és győzelem utáni időzítése játék nélkül |
| `.\gradlew.bat --offline -PclientTests verifyFieldIndexTest` | Mind a 16 horgonyméret, az árak, a helyi mezők keresése és az ikon állapota átfedéseknél is, játék nélkül |
| `.\gradlew.bat --offline -PclientTests -Panchor runClientGameTest` | Az Éghorgony menüje, fizetés, átméretezés, redstone, határjelzés regeneráció mellett és bontás külön próbavilágban |
| `.\gradlew.bat --offline -PclientTests checkCage` | A sík padló, a négy lánc, a kiválasztás, az erőtér, az animációs idő és a fénycsóvák határainak ellenőrzése játék nélkül |
| `.\gradlew.bat --offline -PclientTests checkWind` | A széltérkép, a központi útvonalak és a mezők működésének ellenőrzése játékindítás és mentések nélkül |
| `.\dev.ps1 test` | Automatikus End-próba csak a Fabric API-val |
| `.\dev.ps1 desktop` | Ugyanez a helyi asztali profil modjaival |
| `.\dev.ps1 vivecraft` | Ugyanez a helyi Vivecraft-profil modjaival, headset nélkül |
| `.\dev.ps1 play` | Külön fejlesztői kliens kézi játékpróbához a `run/` könyvtárban |
| `.\Play.bat` | Nyolc tartós próba, 9 az első győzelem, W az Özvegy, R az Éghorgony, S az erőd felszíne, B a belső út, 0 kilép |
| `.\gradlew.bat -PclientTests -Pwidow prepareWidow` | Az Özvegy ellenőrzése és a próbavilág előkészítése |
| `.\gradlew.bat -PclientTests -Pmigration runClientGameTest` | A helyben elérhető tesztvilágok másolatainak betöltése |
| `.\gradlew.bat -PclientTests -Pdragon prepareDragon` | Az első győzelem ellenőrzése és a játék előtti sablon elkészítése |
| `.\gradlew.bat -PclientTests -Pspirits runClientGameTest` | Járás, lencse és receptkönyv a hegyvidéken |
| `.\gradlew.bat -PclientTests -Pshipwright runClientGameTest` | Hajóácsok, javítás, megszakítás és újratöltés |
| `.\gradlew.bat -PclientTests -Prematch runClientGameTest` | A sárkány újraidézése és a második győzelem |
| `.\gradlew.bat -PclientTests -Pyard prepareYard` | A negyedik hegyvidéki próba előkészítése |
| `.\gradlew.bat -PclientTests -Pwhale runClientGameTest` | A szellembálna, az emelésjelző és az indamászás próbája |
| `.\gradlew.bat -PclientTests -Pharbours runClientGameTest` | Első győzelem, hat kikötő, hazarepülés és újratöltés |
| `.\gradlew.bat -PclientTests -Pcrystals runClientGameTest` | Kristálynövekedés és szüret elkülönített világban |

Más rendszeren Java 25-tel a fordítás `./gradlew build`, a grafikus próba `./gradlew -PclientTests runClientGameTest`.
A profilpróbához a `-PprofileMods=/útvonal/mods` kapcsolóval adható meg egy megbízható modkészlet.
A Fabric API-t a projekt biztosítja, a többi modból csak a JAR-fájlokat másolja át. A teszt saját alapbeállításokkal fut.

**Az automatikus próba minden futáskor újra létrehozza a `build/run/clientGameTest/` könyvtárat.**
Tartós tesztvilág a `run/saves/` alá kerülhet. A normál Minecraft-profilok és mentések a projekten kívül maradnak.

Ha a próba mentése még hiányzik, az indító előbb lefuttatja a kiválasztott világ előkészítését. Ez új világot hoz létre, bejárja, újranyitja, ellenőrzi a felszerelést és a szabályokat, majd az első indításhoz lemásolja. Létező próbamappát nem ír felül. A mentést és a többi modot a Git nem tárolja.

Az eredeti textúrák és hangok elkészített változata a repó része. Újragenerálásukhoz a gyökérből futtatható a `node tools/drift.mjs`, a `node tools/gardens.mjs`, a `node tools/tides.mjs`, a `node tools/wind-bloom.mjs`, a `node tools/spire.mjs`, a `node tools/widow.mjs`, a `node tools/arena.mjs`, a `node tools/ebb.mjs`, a `node tools/whale-reply.mjs`, a `node tools/peaks.mjs`, a `node tools/shore.mjs`, a `node tools/reef.mjs`, a `node tools/soundings.mjs` és a `node tools/sea-memory.mjs` (Node 24, a hanghoz FFmpeg libvorbis támogatással). A Cage kész Ogg Vorbis felvétel. A normál fordításhoz egyik eszköz sem szükséges.
