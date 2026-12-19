# Folytatás új munkamenetben

- Magyarul beszélgess Tamással. A játékélményről kérj visszajelzést a megbeszélt mérföldköveknél. A kódolást, tesztelést és a technikai döntéseket intézd önállóan.
- Olvasd el a [haladási jegyzetet](docs/PROGRESS.md), az [eredeti leveleket és hangulati idézeteket](docs/Echoes-of-the-Void.md), valamint a [víziót](docs/VISION.md). A legfrissebb feladat és a későbbi döntések mérvadók. Az ötletek közül sok még vitaindító.
- Őrizd meg az eredeti jegyzetet változatlanul. Az új döntések mellé írd le az indokot is. A játékbeli meglepetéseket ne áruld el előre. A privát leveleket és helyi adatokat ne csomagold a modba.
- A valódi profilok és mentések helyett elkülönített tesztvilágban dolgozz. Az indítási módokat a [README](README.md) tartalmazza. A `build/` alatti világok ideiglenesek.
- A játékindításos tesztek sokat fogyasztanak a használati keretből. Csak akkor indíts játékot, ha a módosítás egy fontos kérdését másképp nem tudod eldönteni, és csak az érintett részhez szükséges legszűkebb próbát futtasd. Ne indíts általános vagy alig érintett részeket vizsgáló tesztet „a biztonság kedvéért”. Elsőként a kódellenőrzést, fordítást, játék nélküli célzott tesztet és a már elkészült képeket használd.
- A verziók a `gradle.properties` fájlban vannak. A kliensfüggő kód helye `src/client`, a közös logikáé `src/main`, a játékpróbáké `src/gametest`. Tartsd stabilan az `echoes_of_the_void` névteret. Verzióváltásnál külön ellenőrizd a meglévő mentések betölthetőségét másolaton.
- Működő lépésenként készíts helyi commitot. Frissítsd a haladási jegyzetben az utolsó ellenőrzést, a korlátokat és a következő lépést.
