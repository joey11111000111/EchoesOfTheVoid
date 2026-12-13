# Echoes of the Void

Minecraft Java 26.1.2-höz készülő Fabric-mod az End felfedezéséről, a repülésről és az otthonteremtésről.
A 0.2.8-dev változatban a termikek idővel eltűnnek, és máshol alakulnak ki újak. A ritkább Void Streamekben vízszintesen gyorsulhatsz fel.

## Void Currents · repülési próba Windows alatt

Dupla kattintás a [Play-Currents.bat](Play-Currents.bat) fájlon. A konzol maradjon nyitva. A külön világod a `run-currents/saves/VoidCurrents/` könyvtárban marad. Első alkalommal a felszerelés már rajtad van.

1. Nézz vízszintesen a világító sáv mentén, sétálj le a peremről, majd zuhanás közben nyomj egy Space-t. A Shift + Space a csizmáé maradt.
2. Célozd meg a fölfelé futó szalagok közös tengelyét. A ferde termik közepét emelkedés közben is kövesd. A széleken gyengül az emelés, Y=12 alatt megszűnik, Y=200 fölött fokozatosan elfogy. Ha messze a következő termik, gyűjts magasságot egy széles ívvel. Fentről messzebbre látszanak a szalagok is.
3. A vízszintes szalagok közé bárhol berepülhetsz. Fordulj a fények mozgásának irányába, nézz vízszintesen és kövesd a kanyarokat. A teljes erejű sodrás közepén megtartod a magasságod. Oldalt bármikor kisorolhatsz. A Shiftet nyomva tartva mindkét fajta rásegítést elengedheted.
4. Az Echo Lens csak láthatóvá teszi a szelet. A sisak helyére kerül. A recept felső sora három Sky Silk, az alatta lévő üveg, endergyöngy, üveg.

| A szalagok színe | Mit látsz? |
|---|---|
| Világos levendula | Kialakuló termik vagy időszakos stream, még gyenge |
| Egyre több türkiz, majd türkiz néhány lila szállal | Erősödő, majd kifejlett áramlat |
| Egyre több mélyibolya | Gyengülő, hamarosan eltűnő áramlat |
| Gyöngyházfehér és arany | Állandó stream, később is ugyanitt, ugyanilyen erővel találod |

A próbahelyről a világító sáv irányában, nagyjából Y=198-on keress arany-fehér szalagokat. Az oda vezető termik helye és ereje idővel változik. Ha már van mentésed, a korábbi helyeden folytatod a játékot. A frissítés áthelyezi a termikeket, ezért repülés közben érdemes még a régi változatban leszállni.

A békés túlélőpróbában a zuhanási sebzés ki van kapcsolva, halálkor a tárgyak megmaradnak. A void továbbra is halálos. Az indulóhelyre az `/execute in minecraft:the_end run tp @s 576.5 106 493.5 180 0` paranccsal térhetsz vissza. A kert külön mentésben folytatható.

## Első játékpróba Windows alatt

Indítsd el a [Play-Gardens.bat](Play-Gardens.bat) fájlt dupla kattintással. A konzolablakot játék közben hagyd nyitva. A külön kliens közvetlenül az előkészített világba visz. A mentés a `run-gardens/saves/WhisperingGardens/` könyvtárban marad. A játékban a szokásos mentés és kilépés után ugyanitt folytathatod.

1. A széljáró csizma már rajtad van. Ugorj, engedd fel az ugrásgombot, majd a levegőben nyomd meg még egyszer. Földet érés után újra működik.
2. Keress felfelé szálló fényeket. Dobj közéjük egy blokkot, aztán lépj be te is. Guggolással ereszkedhetsz, oldalra mozdulva kiléphetsz.
3. Vedd fel az elytrát a második helyről. A levegőben az ugrás nyitja a szárnyat. Ha ehelyett légi lépést szeretnél, tartsd lenyomva a guggolást, és úgy ugorj (alapból Shift + Space). Újabb lépésre csak földet érés után van lehetőség. A guggolást felengedve ugyanabban az ugrásban is szárnyat nyithatsz.

A szélvirág halk, térbeli hangja a blokkok hangerejével állítható. A kert háttérszele ettől független. Az újonnan előkészített próba tartalmaz munkapadot és két bőrt is, a korábbi mentés felszerelését az indító érintetlenül hagyja.

A próba túlélő módban, békés nehézséggel indul. Csak ebben a mentésben kapcsoltuk ki a zuhanási sebzést és be a tárgyak megtartását. A void továbbra is halálos. Az újjáéledési pont a kertben van. Ha eltévedsz, a próba világában használható az `/execute in minecraft:the_end run tp @s 1928.5 64 351.5 180 9` parancs.

Ez fejlesztői világ. A saját mentésedhez még ne add hozzá a modot.

## Fejlesztői környezet

Java 25, Fabric Loader 0.19.2, Fabric API 0.150.0+26.1.2. A Gradle Wrapper a repó része.
Windows alatt a `dev.ps1` szükség esetén a Microsoft Store-os Minecraft Launcher Java-fordítóját használja.

| PowerShell | Feladat |
| --- | --- |
| `.\dev.ps1 build` | Modcsomag készítése a `build/libs/` mappában |
| `.\dev.ps1 test` | Automatikus End-próba csak a Fabric API-val |
| `.\dev.ps1 desktop` | Ugyanez a helyi asztali profil modjaival |
| `.\dev.ps1 vivecraft` | Ugyanez a helyi Vivecraft-profil modjaival, headset nélkül |
| `.\dev.ps1 play` | Külön fejlesztői kliens kézi játékpróbához a `run/` könyvtárban |
| `.\Play-Gardens.bat` | Az elkülönített, tartós első játékpróba, alap Fabric API-val |
| `.\Play-Currents.bat` | Külön repülési próba, hiányzó világ esetén automatikus előkészítés a `-PclientTests -Pcurrents prepareCurrents` kapcsolókkal |

Más rendszeren Java 25-tel a fordítás `./gradlew build`, a grafikus próba `./gradlew -PclientTests runClientGameTest`.
A profilpróbához a `-PprofileMods=/útvonal/mods` kapcsolóval adható meg egy megbízható modkészlet.
A Fabric API-t a projekt biztosítja, a többi modból csak a JAR-fájlokat másolja át. A teszt saját alapbeállításokkal fut.

**Az automatikus próba minden futáskor újra létrehozza a `build/run/clientGameTest/` könyvtárat.**
Tartós tesztvilág a `run/saves/` alá kerülhet. A normál Minecraft-profilok és mentések a projekten kívül maradnak.

Ha a próba mentése még hiányzik, az indító előbb lefuttatja a `-PclientTests prepareGardens` feladatot. Ez új világot hoz létre, bejárja, újranyitja, ellenőrzi a felszerelést és a szabályokat, majd az első indításhoz lemásolja. Létező próbamappát nem ír felül. A mentést és a többi modot a Git nem tárolja.

Az eredeti textúrák és hangok elkészített változata a repó része. Újragenerálásukhoz a gyökérből futtatható a `node tools/drift.mjs`, a `node tools/gardens.mjs`, a `node tools/tides.mjs` és a `node tools/wind-bloom.mjs` (Node 24, a hanghoz FFmpeg libvorbis támogatással). A normál fordításhoz egyik eszköz sem szükséges.
