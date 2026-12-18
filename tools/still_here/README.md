# Még itt vagyok

Az Inverted Peaks önálló [harmadik meghallgatási változata](../../music/meg-itt-vagyok-iii.mp3). Az [első felvétel](../../music/meg-itt-vagyok.mp3) forrása a `c343c75`, a [másodiké](../../music/meg-itt-vagyok-ii.mp3) az `59dcfa6` commitban maradt meg. A dallamokat és a hangok másodpercben megadott időzítését a `score.py`, az előadásmódot és a térhangzást a `render.py` tartalmazza. A játék erőforrásait egyik fájl sem módosítja.

A cselló, a nagybőgő és a hárfa mintái a [VSCO 2 Community Edition](https://versilian-studios.com/vsco-community/), a francia csembaló hangjai a [Versilian Community Sample Library](https://github.com/sgossner/VCSL) CC0 gyűjteményéből származnak. Az első futtatás a szükséges hangokat a két gyűjtemény rögzített verziójából a `build/spark` alá tölti le. A következő futtatás ugyanazzal a kottával már offline is működik.

## Újrafelvétel

A projekt gyökeréből, külön Python 3.12 környezetben, FFmpeggel. Az export parancsai az új változatot a `build` könyvtárban hagyják, hogy az előző meghallgatási példány megmaradjon.

```powershell
python -m pip install numpy==2.3.5 scipy==1.18.1 soundfile==0.14.0
python -B tools/still_here/render.py
ffmpeg -i build/still_here_iii.wav -metadata title="Még itt vagyok III" -metadata album="Echoes of the Void • Inverted Peaks" -codec:a libmp3lame -b:a 320k build/meg-itt-vagyok-iii.mp3
ffmpeg -i build/still_here_iii.wav -metadata title="Még itt vagyok III" -metadata album="Echoes of the Void • Inverted Peaks" -codec:a flac -compression_level 8 build/meg-itt-vagyok-iii.flac
```

## Hívás

A [külön dallampróba](../../music/hivas.mp3) a közös hangszerekkel, saját kottából, kíséret nélkül készül. Az előző környezetben a következő parancsokkal állítható elő.

```powershell
python -B tools/still_here/call.py
ffmpeg -i build/hivas.wav -metadata title="Hívás" -metadata album="Echoes of the Void • Inverted Peaks" -codec:a libmp3lame -b:a 320k build/hivas.mp3
ffmpeg -i build/hivas.wav -metadata title="Hívás" -metadata album="Echoes of the Void • Inverted Peaks" -codec:a flac -compression_level 8 build/hivas.flac
```
