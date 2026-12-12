# Echoes of the Void

Minecraft Java 26.1.2-höz készülő Fabric-mod az End felfedezéséről, a repülésről és az otthonteremtésről.
Az első fejlesztői változat a betöltést és a tesztelést készíti elő. A játékmenet még változatlan.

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

Más rendszeren Java 25-tel a fordítás `./gradlew build`, a grafikus próba `./gradlew -PclientTests runClientGameTest`.
A profilpróbához a `-PprofileMods=/útvonal/mods` kapcsolóval adható meg egy megbízható modkészlet.
A Fabric API-t a projekt biztosítja, a többi modból csak a JAR-fájlokat másolja át. A teszt saját alapbeállításokkal fut.

**Az automatikus próba minden futáskor újra létrehozza a `build/run/clientGameTest/` könyvtárat.**
Tartós tesztvilág a `run/saves/` alá kerülhet. A normál Minecraft-profilok és mentések a projekten kívül maradnak.
