# Pulzusmérő Java

Programozás 2 beadandó projekt. A program webkamera képéből, a homlok egy kijelölt területének átlagos színváltozásából becsül pulzust GREEN, CHROM és POS módszerrel.

## Működés

- OpenCV segítségével megnyitja a kamerát és megkeresi az arcot.
- A homlokon kijelölt területről minden képkockán RGB-színátlagot gyűjt.
- Az utolsó 15 másodperc mintáiból másodpercenként új becslést készít.
- Mindhárom módszer eredményét kiírja a konzolra, és időbélyeggel JSON-fájlba menti.
- Egy egyszerű kameraablakban zöld téglalap mutatja a mérési területet.

## Követelmények

- JDK 17 vagy újabb.
- IntelliJ IDEA Maven-támogatással, vagy parancssori Maven.
- Webkamera és kameraengedély.
- Az első Maven-betöltéshez internetkapcsolat az OpenCV és a fordításhoz szükséges függőségek letöltéséhez.

## Futtatás IntelliJ IDEA-ban

1. Klónozd a repót, vagy töltsd le a **Code → Download ZIP** lehetőséggel és csomagold ki.
2. A projekt gyökérmappáját nyisd meg, amelyben a **pom.xml** található.
3. Töltsd be Maven-projektként, és várd meg a függőségek letöltését.
4. A projekt JDK-ja legyen legalább 17-es.
5. Nyisd meg az **src/main/java/KameraProba.java** fájlt, és indítsd a **main** metódust.
6. A futtatás **Working directory** beállítása a projekt gyökérmappája legyen, hogy a program megtalálja a **modellek** könyvtárat.

Az első becsléshez legalább 15 másodpercnyi adat kell. Szemből nézz a kamerába, egyenletes megvilágításban. Leállításhoz nyomj **ESC**-et a kameraablakban, zárd be azt, vagy nyomj **Enter**-t a konzolban.

## Futtatás parancssorból Windows alatt

A projekt gyökérmappájában, telepített Maven és beállított JDK mellett.

~~~powershell
mvn compile dependency:copy-dependencies
java -cp "target/classes;target/dependency/*" KameraProba
~~~

Újabb JDK natív hozzáférési figyelmeztetésénél a Java-parancs így is indítható.

~~~powershell
java --enable-native-access=ALL-UNNAMED -cp "target/classes;target/dependency/*" KameraProba
~~~

## Beállítások

A KameraProba.java elején.

~~~java
private static final int KAMERA_INDEX = 0;
private static final boolean KAMERA_ABLAK = true;
~~~

A KAMERA_INDEX a kamera sorszáma. A KAMERA_ABLAK false értékével kizárólag a konzolos kimenet marad.

## Eredmény

A konzolon a GREEN, CHROM és POS értékek BPM-ben jelennek meg. A gyujtes állapotban még nincs elegendő adat, a nincs_arc használható arc hiányát jelzi. A becsles azt jelenti, hogy lefutott a számítás.

Minden futáshoz új fájl készül a **meresek** mappában. A program kiírja annak teljes útvonalát.

Az alábbi bejegyzés szemléltető példa.

~~~json
{"unix_ido":1795600015,"masodperc":15,"green":72,"chrom":73,"pos":72,"allapot":"becsles"}
~~~

A JSON-fájl ilyen bejegyzések listája. Hiányzó becslésnél null szerepel. A unix_ido a bejegyzés valós időpontja másodpercben, a masodperc a program indulása óta eltelt idő.

## A projekt fájljai

| Fájl vagy mappa | Szerep |
| --- | --- |
| src/main/java/KameraProba.java | Főprogram, kamera, arc- és homlokterület, konzol és előnézet. |
| src/main/java/MeresiAblak.java | A minták tárolása és egyenletes időközű újramintázása. |
| src/main/java/PulzusSzamitas.java | GREEN, egyszerűsített CHROM és POS, közös frekvenciakereső. |
| src/main/java/JsonNaplo.java | Az eredmények JSON-naplózása. |
| modellek/haarcascade_frontalface_default.xml | Az OpenCV arcfelismerő modellje, az eredeti licencszöveggel a fájlban. |
| pom.xml | Maven-projektleírás, Java-verzió és OpenCV-függőség. |
| TANULASI_UTMUTATO.md | Részletes magyarázat az osztályokról, a Java-elemekről és a számításokról. |

A target mappa fordításkor, a meresek mappa futtatáskor keletkezik.

## Egyszerűsítések és korlátok

A projekt oktatási pulzusbecslő prototípus. A CHROM és POS színkombinációs alapképleteit egy teljes 15 másodperces ablakra alkalmazza. A frekvenciakereső 45–180 BPM között, egy BPM-es lépésekkel vizsgálja a jelet.

A mozgás, a fényváltozás és a kamera zajossága hibás becslést okozhat. A program külön megbízhatósági pontszámot nem számol. A becsles állapot a számítás elkészültét jelzi, a pontosság igazolásához referenciaeszközzel végzett mérés szükséges.

## Felhasznált könyvtár és módszerek

- [OpenCV Java dokumentáció](https://docs.opencv.org/4.9.0/javadoc/)
- [OpenPnP OpenCV Java-csomag](https://github.com/openpnp/opencv)
- [GREEN, CHROM és POS módszerek és eredeti közleményeik](https://phuselab.github.io/pyVHR/pyVHR.BVP.html)
