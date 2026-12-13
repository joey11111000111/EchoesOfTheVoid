# Fejlesztési állapot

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
