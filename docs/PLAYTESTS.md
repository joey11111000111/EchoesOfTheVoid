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
