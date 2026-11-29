# Java pulzusmérő – részletes tanulási útmutató

Ez a dokumentum a Pulzusmero projekt négy Java-osztályát magyarázza el. A cél az, hogy a kódot futtatni, követni és saját szavaiddal bemutatni is tudd. Az első fejezetek a működést és a Java-alapokat, a következők az egyes metódusokat írják le.

## 1. Mit készítettünk?

A program megnyitja a kamerát, megkeresi az arcot, és egy téglalapot jelöl ki a homlokon. Minden képkockából kiszámolja a téglalap átlagos vörös, zöld és kék értékét. Ezekből mindig az utolsó 15 másodperc adatait dolgozza fel.

Ugyanezen az adatsoron elkészíti a GREEN, CHROM és POS jelét. Mindhárom jelben külön megkeresi a legerősebb ritmust 45 és 180 BPM között. Az eredményeket a konzolra és egy JSON-fájlba írja. Egy kapcsolóval a kamerakép és a mérési téglalap megjeleníthető.

A CHROM és a POS itt a színkombinációs alapképletekre épülő, oktatási célú egyszerűsített változat. A normalizálást és a szórásarányt a teljes 15 másodperces ablakból számítjuk. Az eredeti módszerek rövid belső ablakos feldolgozását és a külön időbeli sávszűrést elhagytuk. A frekvenciakeresésben csak a választott tartományt vizsgáljuk.

A becsles állapot azt jelenti, hogy lefutott a számítás. Pontosságot ez az állapotjelzés nem garantál. Mozgás és fényváltozás is adhat erős ritmust. Az egy BPM-es keresési lépés a kijelzés felbontása. A 15 másodperces adat alapján elérhető frekvenciafelbontás nagyságrendileg 4 BPM.

## 2. Indítás

1. IntelliJ-ben a Pulzusmero mappát nyisd meg. A pom.xml a Maven projektleírója.
2. Várd meg az OpenCV-függőség betöltését. A forrás Java 17-es nyelvi szintre készült, újabb JDK-val is fordítható.
3. Nyisd meg az src/main/java/KameraProba.java fájlt.
4. A main melletti zöld háromszöggel indítsd el.
5. Nézz szemből a kamerába, egyenletes fényben. A zöld téglalap mutatja a mintavételi területet.
6. Várj legalább 15 másodpercet az első becsléshez.
7. Leállításhoz nyomj ESC-et a kameraablakban, zárd be azt, vagy kattints a konzolba és nyomj Entert.

Szemléltető kimenet, kitalált számokkal.

~~~text
0 s | GREEN=-- CHROM=-- POS=-- BPM | gyujtes
15 s | GREEN=72 CHROM=73 POS=72 BPM | becsles
16 s | GREEN=73 CHROM=73 POS=72 BPM | becsles
17 s | GREEN=-- CHROM=-- POS=-- BPM | nincs_arc
~~~

| Állapot | Jelentés |
| --- | --- |
| gyujtes | Még nincs legalább 15 másodpercnyi és elegendő darabszámú adat. |
| nincs_arc | Fél másodpercnél régebben volt utoljára egyértelmű arctalálat. |
| becsles | Elkészült az ablak, lefutottak a számítások. Állandó jel eredménye továbbra is -- lehet. |

Minden indításhoz új JSON-fájl készül a meresek mappában. Az útvonalát a konzol megmutatja. A fájlnév egyedi azonosítója elkerüli az ütközést.

~~~json
[
  {"unix_ido":1795600000,"masodperc":0,"green":null,"chrom":null,"pos":null,"allapot":"gyujtes"},
  {"unix_ido":1795600015,"masodperc":15,"green":72,"chrom":73,"pos":72,"allapot":"becsles"}
]
~~~

A null hiányzó eredményt jelent. A unix_ido a bejegyzés tényleges időpontja másodpercben. A masodperc a program indulása óta eltelt egész másodperc.

Minden új, a ciklusban megfigyelt egész másodpercnél készül egy sor. A becslés mindig az előző 15 másodperc adataira vonatkozik. A gép hosszabb megakadása esetén kimaradhat naplózott másodperc.

### Egyszerű beállítások

A KameraProba elején találod.

~~~java
private static final int KAMERA_INDEX = 0;
private static final boolean KAMERA_ABLAK = true;
~~~

A KAMERA_INDEX a kamera sorszáma. Másik kamerához 1 vagy 2 is kipróbálható. A KAMERA_ABLAK false értékével a program csak a konzolon dolgozik.

| Jelenség | Mit ellenőrizz? |
| --- | --- |
| Az arcmodell nem tölthető be | A futtatás munkamappája a Pulzusmero legyen, a modellek mappában legyen az XML. |
| A kamera nem nyílt meg | Kameraindex, Windows kameraengedély és a kamerát használó más alkalmazások. |
| Folyton nincs_arc | Fordulj a kamera felé, az egész arc legyen látható és megvilágított. Pontosan egy arcot várunk. |
| Újrakezdi a gyűjtést | Fél másodpercnél hosszabb arc- vagy adatkimaradás történt. Új összefüggő ablakot gyűjtünk. |
| Három eltérő szám jelenik meg | A három módszer másképp képez jelet. Ez a mérés bizonytalanságát is jelezheti. |
| Native access figyelmeztetés új JDK-n | Szükség esetén a Run Configuration VM options mezőjébe írható: --enable-native-access=ALL-UNNAMED |

## 3. A négy osztály és a mappák

| Fájl | Felelősség | Miért külön osztály? |
| --- | --- | --- |
| KameraProba.java | Kamera, arcfelismerés, fő ciklus, konzol, előnézet. | Összekapcsolja az eszközöket és a többi osztályt. |
| MeresiAblak.java | Mintatárolás, régi adatok eldobása, egyenletes minták. | Saját, folyamatosan változó listát kezel. |
| PulzusSzamitas.java | GREEN, CHROM, POS, átlag, szórás, BPM. | A matematikai műveletek egy helyen vannak. |
| JsonNaplo.java | Egy mérés eredményfájljának kezelése. | Saját megnyitott fájlt és írási állapotot őriz. |

A négy osztály közvetlenül az src/main/java mappában van, név szerinti csomag nélkül.

A pom.xml adja meg a projekt azonosítóit, a Java 17-es fordítási szintet, a UTF-8 karakterkódolást, a fordítóplugint és az org.openpnp opencv 4.9.0-0 függőséget. A Maven ez alapján szerzi be a szükséges könyvtárat.

Az .idea az IntelliJ beállításait tárolja. A target a fordítás eredménye. A modellek mappa az arcfelismerő XML-t tartalmazza. Az untitled egy korábbi külön mintaprojekt. A .gitignore a fordítás eredményét, az IDE-adatokat és a méréseket kihagyja a későbbi Git-feltöltésből.

## 4. Java-alapok a saját példáinkon

### Osztály és objektum

Az osztály összetartozó adatokat és műveleteket ír le. Az objektum egy konkrét példány.

~~~java
MeresiAblak ablak = new MeresiAblak();
~~~

A MeresiAblak a változó típusa, az ablak a neve. A new új objektumot hoz létre. Az = értékadást végez. Az ablak változó az objektumra mutató hivatkozást tárolja.

Két külön MeresiAblak objektumnak két külön listája lenne. Nálunk egy méréshez egyet használunk.

### public, private, static, final és void

| Kulcsszó | Jelentés nálunk | Példa |
| --- | --- | --- |
| public | Más osztályból is elérhető. | A KameraProba meghívja a MeresiAblak.hozzaad műveletét. |
| private | Csak a saját osztályán belül érhető el. | A mintak lista, a normalizal segédmetódus. |
| static | Az osztályhoz tartozik, példány nélkül használható. | PulzusSzamitas.bpm(jel). |
| final | A változó egyszer kaphat értéket. | ABLAK_MASODPERC = 15. |
| void | A metódus visszatérési érték nélkül dolgozik. | ablak.torol(). |

A public class fájlneve megegyezik az osztály nevével. A main public static, hogy a futtatókörnyezet példány készítése nélkül elindíthassa.

A számítómetódusok static jelölésűek, mert csak a kapott paramétereikből dolgoznak. Hívások közötti állapotot nem őriznek.

A hozzaad és az ir példánymetódus. Egy adott ablak listáját vagy egy adott napló fájlját módosítják. Ezért ablak.hozzaad(...) és naplo.ir(...) formában hívjuk őket.

A private final ArrayList<double[]> mintak deklarációban a final a hivatkozás lecserélését tiltja. A lista tartalma továbbra is módosítható.

### Konstruktor, paraméter és helyi változó

A konstruktor neve az osztály neve, visszatérési típusa nincs. A new híváskor készíti elő az objektumot.

~~~java
public JsonNaplo() throws IOException {
~~~

Ez a konstruktor létrehozza és megnyitja a mérés fájlját. A MeresiAblakhoz nem írtunk külön konstruktort, így ott a Java alapértelmezett paraméter nélküli konstruktora használható.

Az adattag az osztály törzsében, metódusokon kívül van. A mintak például adattag. A paraméter a metódus fejlécében szerepel, például a hozzaad ido paramétere. A helyi változó egy metódus vagy blokk belsejében jön létre, például a main homlok változója.

A Java érték szerint adja át az argumentumokat. Objektumnál ez a hivatkozás másolatát jelenti. A kamera.read(kep) a közös Mat objektum tartalmába tud képet írni.

### A használt típusok

| Típus | Mire használjuk? |
| --- | --- |
| int | Darabszám, tömbindex, kameraindex, kipróbált BPM. |
| long | Nagy időérték és egész másodperc. |
| double | Tört másodperc, színátlag, matematikai eredmény. |
| boolean | Igaz/hamis feltétel. |
| String | Szöveg. |
| double[] | Egy számsor, például a zöld csatorna időbeli értékei. |
| double[][] | Több számsor együtt, például R, G és B. |

A tömbök nullától indexelhetők. A new double[3] három eleme kezdetben 0.0. A length az elemszám, az utolsó index length - 1.

Az ArrayList<double[]> változó darabszámú számtömböt tárol. Az <...> az elemek típusát adja meg. A jobb oldali new ArrayList<>() típusát a Java a bal oldalból ismeri.

### Operátorok és vezérlés

| Kifejezés | Jelentés |
| --- | --- |
| a = b | Értékadás. |
| a == b | Egyenlőségvizsgálat. A programban számokra és null ellenőrzésére használjuk. |
| a != b | Eltérésvizsgálat. |
| a > b, a >= b | Nagyobb, illetve nagyobb vagy egyenlő. |
| !feltetel | Logikai tagadás. |
| a && b | Mindkettő igaz. Hamis bal oldalnál a jobb oldalt átugorja. |
| a &#124;&#124; b | Legalább az egyik igaz. Igaz bal oldalnál a jobb oldalt átugorja. |
| i++ | Növelés eggyel. |
| osszeg += ertek | Az osszeg = osszeg + ertek rövidítése. |

Az if feltételt vizsgál. Az else a másik ágat jelöli. A while addig ismétel, amíg a feltétel igaz. A for kezdőértéket, feltételt és léptetést fog össze.

~~~java
for (int i = 0; i < darab; i++) {
~~~

Először i = 0. Minden kör előtt ellenőrizzük az i < darab feltételt. Minden kör után i eggyel nő.

A return az aktuális metódusból lép ki, szükség esetén értékkel. A break a körülötte lévő ciklusból lép ki.

A kapcsos zárójelek egy blokk elejét és végét jelölik. A // kezdetű sor megjegyzés. A pontosvessző egy utasítás végét jelzi.

### Típusátalakítás

~~~java
long masodperc = (long) ido;
double celIdo = eleje + (double) i / MINTA_MASODPERC;
~~~

Az elsőben a pozitív tört másodperc egész részét tartjuk meg. A másodikban double osztást kérünk, hogy a törtrész megmaradjon. Az 1 / 30 egész osztás eredménye 0, az 1.0 / 30 eredménye körülbelül 0.0333.

A 60.0 és 0.5 eleve double szám. Az 1000L long számot jelöl. Az 1_000_000_000.0 számjegyei közötti aláhúzások olvashatósági segítségek.

### null és NaN

A null egy hivatkozás értéke, amikor nincs mögötte objektum. A homlok null, ha nincs használható mérési terület.

A Double.NaN speciális double érték. Nálunk hiányzó számeredményt jelöl. A Double.isFinite azt ellenőrzi, hogy véges számot kaptunk-e. A konzolon a hiányzó érték --, a JSON-ban null. A NaN vizsgálatához nem használunk == összehasonlítást.

## 5. Az importok szerepe

Az import más csomagok osztályainak rövid nevét teszi használhatóvá. A külső könyvtár beszerzését a Maven végzi.

| Importált osztály | Feladat |
| --- | --- |
| OpenCV | Natív könyvtár betöltése. |
| Core | Képterület színátlagának számítása. |
| Mat | Teljes kép vagy képrészlet tárolása. |
| MatOfRect | Az arcfelismerés téglalap alakú találatai. |
| Rect | Téglalap x, y, szélesség és magasság adatokkal. |
| Scalar | Több csatornaérték együtt, például átlagos BGR. |
| HighGui | Egyszerű kameraablak. |
| Imgproc | Szürkeárnyalatos átalakítás és rajzolás. |
| CascadeClassifier | Arc keresése a modell alapján. |
| VideoCapture | Kamera megnyitása és olvasása. |
| Window | Az előnézeti ablak végleges bezárása. |
| IOException | Fájl- és bemeneti hibát leíró kivétel. |
| Path | Elérési út. |
| Locale | Számformázás szabályai. |
| ArrayList | Változó hosszúságú lista. |
| RandomAccessFile | Írás egy fájl kiválasztott pozícióján. |
| Files | Mappa és fájl létrehozása. |

A String, System, Math, Double és AutoCloseable a java.lang csomag része, automatikusan elérhető.

## 6. KameraProba – a main részletesen

### A fejléc és a modell

~~~java
public static void main(String[] args) {
    OpenCV.loadLocally();
    Path modell = Path.of("modellek", "haarcascade_frontalface_default.xml");
    CascadeClassifier arcKereso = new CascadeClassifier(modell.toString());
~~~

A main a program belépési pontja. Az args az indítási argumentumok szövegtömbje, most nem használjuk. A void visszatérési érték nélküli végrehajtást jelöl.

A loadLocally előkészíti az OpenCV natív műveleteit. A Path.of relatív útvonalat készít. A modell.toString szöveget ad a CascadeClassifier konstruktorának.

Az arcKereso.empty a modell betöltését ellenőrzi. Üres arckeresőnél a System.err.println hibát ír, a return befejezi a main metódust. Az üzenetben a toAbsolutePath megmutatja a keresett teljes útvonalat.

### A main változói

| Változó | Típus | Szerep |
| --- | --- | --- |
| kamera | VideoCapture | A kiválasztott kamerához tartozó objektum. |
| kep | Mat | Az aktuális teljes képkocka. |
| ablak | MeresiAblak | A mintákat gyűjtő saját objektum. |
| homlok | Rect | Az utolsó használható mérési téglalap. |
| kezdet | long | Az időmérés kezdőértéke. |
| utolsoArcIdo | double | Az utolsó friss arctalálat eltelt ideje. |
| utolsoMasodperc | long | Az utolsó kiírt egész másodperc. |
| naplo | JsonNaplo | A mérés saját fájlkezelője. |
| ido | double | Eltelt másodperc, törtrésszel. |
| talalat | Rect | Az aktuális képkocka friss homloktalálata. |
| reszlet | Mat | A vizsgált képrészlet. |
| szin | Scalar | A képrészlet átlagos BGR-értékei. |
| masodperc | long | Az ido egész része. |
| green, chrom, pos | double | A három becsült pulzus vagy NaN. |
| allapot | String | gyujtes, nincs_arc vagy becsles. |
| rgb | double[][] | Három egyenletes időközű színidősor. |
| hiba | IOException | Az elkapott fájl- vagy bemeneti hiba. |
| kameraAblak | Window | Az éppen bezárandó ablak a végső ciklusban. |

A new VideoCapture(KAMERA_INDEX) megpróbálja megnyitni a kamerát. A new Mat egy üres képtárolót, a new MeresiAblak saját listával rendelkező mintatárolót készít.

A homlok kezdetben null. A kezdet értékét a System.nanoTime adja. Két ilyen időérték különbsége időtartam mérésére használható. A két -1 kezdőérték azt jelzi, hogy még nem volt korábbi arc-, illetve kiírási esemény.

### try-with-resources, catch és finally

~~~java
try (JsonNaplo naplo = new JsonNaplo()) {
    // A mérés.
} catch (IOException hiba) {
    System.err.println("Fájl- vagy bemeneti hiba: " + hiba.getMessage());
} finally {
    // A kamera és képek felszabadítása.
}
~~~

A try zárójelében létrehozott napló AutoCloseable. A Java a blokk elhagyásakor meghívja a close metódusát. Ez a try-with-resources.

A catch az IOException típusú hibákat kapja el. A getMessage a hiba rövid leírását adja. A finally a kamerás erőforrásokat takarítja, return és kivétel miatti kilépésnél is. A futtatókörnyezet kényszerített leállításakor a végrehajtása nem garantált.

A !kamera.isOpened feltétel a sikertelen kameranyitást vizsgálja. Hiba esetén üzenet és return következik.

### A fő ciklus és időmérés

~~~java
while (kamera.read(kep) && !kep.empty()) {
    double ido = (System.nanoTime() - kezdet) / 1_000_000_000.0;
    Rect talalat = homlokKeresese(kep, arcKereso);
~~~

A read a következő képet ugyanabba a kep objektumba olvassa. Logikai visszatérési értéke jelzi a sikert. A kep.empty a képadat meglétét ellenőrzi. Az && miatt mindkét feltételnek megfelelőnek kell lennie.

A kivonás az eltelt nanoszekundumot adja, az egymilliárddal osztás másodperccé alakítja. A .0 miatt a tört rész megmarad.

A segédmetódusnak átadjuk a képet és az arcfelismerőt. A main végrehajtása a hívás idejére abban a metódusban folytatódik, majd a visszatérés után a következő sorral halad tovább.

### Rövid kimaradások

~~~java
if (talalat != null) {
    homlok = talalat;
    utolsoArcIdo = ido;
} else if (ido - utolsoArcIdo > 0.5) {
    homlok = null;
}
~~~

Friss találatkor megjegyezzük a területet és az időt. Friss találat nélkül legfeljebb fél másodpercig tovább használjuk a korábbi téglalapot. Így egy rövid felismerési kimaradás nem üríti azonnal a tárolót.

Gyors fejmozgásnál a régi téglalap már elcsúszhat a bőrről. Ez az egyszerű megoldás egyik korlátja. Fél másodperc után null jelzi a használható terület hiányát.

### Színátlag és tárolás

~~~java
if (homlok != null) {
    Mat reszlet = kep.submat(homlok);
    try {
        Scalar szin = Core.mean(reszlet);
        ablak.hozzaad(ido, szin.val[2], szin.val[1], szin.val[0]);
    } finally {
        reszlet.release();
    }
} else {
    ablak.torol();
}
~~~

A submat a téglalaphoz tartozó képrészletet adja. A Core.mean képpontonként összead és csatornánként átlagol.

Az OpenCV képe itt BGR-sorrendű. A val[0] kék, val[1] zöld, val[2] vörös. A saját mintatároló RGB-sorrendű, ezért a hozzaad hívásban 2, 1, 0 sorrendet használunk.

A release elengedi a képrészlet OpenCV-erőforrását. A reszlet a teljes kép egy részére néző Mat objektum. Minden körben csak rövid ideig kell.

Homlokterület hiányában töröljük a mintákat. Az arc visszatérésekor új összefüggő mérési ablak gyűlik.

### Másodpercenkénti feldolgozás

~~~java
long masodperc = (long) ido;
if (masodperc != utolsoMasodperc) {
    utolsoMasodperc = masodperc;
~~~

A 15.2 és 15.9 egész része is 15. A blokkba akkor lépünk, amikor új egész másodpercet észlelünk. A kameraképek feldolgozása közben folyamatosan történik.

A három eredmény kezdetben NaN, az állapot gyujtes. Ha nincs arc, nincs_arc lesz. Ha van arc és kész az ablak, elkérjük az egyenletes RGB-idősort.

~~~java
green = PulzusSzamitas.bpm(PulzusSzamitas.green(rgb));
~~~

Először a belső green hívás készít egy jelet. Utána a külső bpm ebből számot becsül. Két külön lépésként így olvasható.

~~~java
double[] jel = PulzusSzamitas.green(rgb);
double green = PulzusSzamitas.bpm(jel);
~~~

A CHROM és POS hívásai ugyanilyen szerkezetűek. A becsles állapotot a számítások után állítjuk be.

### Konzol és JSON

A printf formázott szöveget ír. A String.format formázott szöveget ad vissza.

| Helyőrző | Jelentés |
| --- | --- |
| %d | Egész szám. |
| %s | Szöveg. |
| %.0f | Lebegőpontos szám nulla tizedesjeggyel. |
| %n | Sortörés. |

A Locale.US következetes, tizedespontos számformázást választ. Az ertekSzoveg hiányzó számra -- szöveget ad.

A naplo.ir megkapja a valódi időpontot, az eltelt másodpercet, a három eredményt és az állapotot. A System.currentTimeMillis() / 1000L Unix-idő másodpercben.

### Kameraablak és leállítás

Az Imgproc.rectangle két képpont vastag zöld keretet rajzol. A new Scalar(0, 255, 0) BGR-sorrendben is zöldet jelent.

A rajzolás az átlagolás után történik. Emiatt a keret színe nem kerül bele az adott képkocka már kiszámolt mintájába.

Az imshow megmutatja a képet. A waitKey(1) kezeli az ablakot és a billentyűeseményeket. A 27 az ESC kódja. A n_closed_windows a bezárt ablakot jelzi. Ezeknél break zárja le a ciklust.

A System.in.available megmondja, van-e olvasható konzolbemenet. A read egy bájtot elfogyaszt. A break kilép. Enterhez előbb a konzolba kell kattintani.

Kilépéskor a kep.release a képet, a kamera.release a kamerát engedi el. A Window.getWindows az alkalmazás ablakait adja. A for-each ciklus mindegyiken meghívja a dispose műveletet. A destroyAllWindows az OpenCV ablaknyilvántartását üríti. Ebben az OpenCV Java-verzióban a dispose szükséges a látható ablak megszüntetéséhez is.

### homlokKeresese

Private, mert csak ez az osztály használja. Static, mert saját állapot nélkül, paraméterekből dolgozik. A visszatérési típusa Rect.

| Utasítás | Működés és cél |
| --- | --- |
| new Mat() | Üres tároló a szürkeárnyalatos képhez. |
| new MatOfRect() | Tároló az arctalálatokhoz. |
| cvtColor(..., COLOR_BGR2GRAY) | Szürkeárnyalatos kép az arckeresésnek. |
| detectMultiScale(...) | Arcok megkeresése a modell alapján. |
| talalatok.toArray() | Találatok átalakítása szokásos Java-tömbbé. |
| arcok.length != 1 | Pontosan egy arcot várunk. |
| return null | Használható találat hiánya. |
| arcok[0] | Az egyetlen arc téglalapja. |
| new Rect(...) | Az arc felső középső részére számolt mérési terület. |
| Math.max(1, ...) | Legalább egy képpont széles és magas téglalap. |
| finally, release | Az ideiglenes kép és találattároló felszabadítása. |

Ha az arc x = 100, y = 80, width = 200, height = 240, a homlok x = 150, y = 110, width = 100, height = 30 lesz.

Az ertekSzoveg másik private static segédmetódus. A Double.isFinite alapján eldönti, hogy számot vagy -- szöveget formázzon.

## 7. MeresiAblak – tárolás és egyenletes minták

### Az adattag

~~~java
private final ArrayList<double[]> mintak = new ArrayList<>();
~~~

A lista minden eleme egy négyelemű tömb.

| Index | Jelentés | Példa |
| --- | --- | --- |
| 0 | Eltelt idő | 12.34 |
| 1 | Vörös átlag | 140.2 |
| 2 | Zöld átlag | 105.1 |
| 3 | Kék átlag | 82.7 |

A new double[]{ido, r, g, b} sor egy ilyen tömböt készít. Az add a lista végére teszi.

### hozzaad

Public példánymetódus, mert a main a konkrét mérési ablakot módosítja. Void, mert az állapotváltozás az eredménye.

Az isEmpty az ürességet ellenőrzi. A size az elemszámot, a get(index) az adott mintatömböt adja.

~~~java
ido - mintak.get(mintak.size() - 1)[0] > 0.5
~~~

Az utolsó minta időpontját kivonjuk az új minta idejéből. Fél másodpercnél hosszabb adatrésnél a torol üríti az előzményt. Az && bal oldalán az ürességet ellenőrizzük, így üres listán nem kérjük le az utolsó elemet.

~~~java
while (mintak.size() > 2 && mintak.get(1)[0] <= ido - ABLAK_MASODPERC) {
    mintak.remove(0);
}
~~~

Az ido - 15 az aktuális ablak kezdete. Amíg még a második minta is ezen a határon vagy előtte van, az első eldobható. A remove(0) eldobja az elsőt, a többi előrébb kerül.

A második mintát figyeljük, mert az ablak kezdete előtti utolsó mintát is meg akarjuk tartani az interpolációhoz. A feldolgozott szakasz pontosan 15 másodperc. A listában egy, a kezdet elé nyúló minta is maradhat.

Hosszú futás során is körülbelül az ablakhoz szükséges adatot tároljuk.

### torol és kesz

A torol a mintak.clear hívással minden mintát eltávolít. A lista objektuma megmarad.

A kesz boolean eredményt ad. Legalább 15 * 10 + 1, azaz 151 mintát vár. Ez az ablakban hozzávetőleg legalább 10 eredeti minta/másodperces sűrűséget kér.

Ezután az utolsó és első időpont különbségét vizsgálja. A return eltelt >= ABLAK_MASODPERC közvetlenül az összehasonlítás igaz/hamis eredményét adja vissza.

### Mi az interpoláció?

A kameraképek érkezése ingadozhat. A frekvenciaszámításunk egyenletes időközű jelet vár. Ezért a tárolt RGB-mintákból 30 Hz-es adatsort készítünk.

Például 1.00 másodpercnél G = 100, 1.10 másodpercnél G = 110. 1.05 másodpercnél a kettő közötti arány 0.5, így a becslés 105.

~~~text
arány = (1.05 - 1.00) / (1.10 - 1.00) = 0.5
érték = 100 + 0.5 * (110 - 100) = 105
~~~

A két szomszédos pont között egyenes arányban haladunk. Ezt nevezzük lineáris interpolációnak.

### egyenletesMintak, kifejezésenként

| Kifejezés vagy változó | Működés |
| --- | --- |
| darab = 15 * 30 + 1 | 451 pont. Mindkét végpont szerepel, köztük 450 darab 1/30 másodperces szakasz van. |
| new double[3][darab] | Három csatorna, csatornánként 451 érték. |
| vege | A legújabb eredeti minta időpontja. |
| eleje = vege - 15 | A vizsgált ablak kezdete. |
| bal = 0 | A mintapár keresésének kezdőindexe. |
| for ciklus i-vel | Végigmegy a célmintákon. |
| celIdo | Az i-edik célminta ideje. |
| belső while | Előrelépteti a bal indexet a célidőpontot közrefogó mintapárig. |
| elotte, utana | A cél körüli két eredeti minta. |
| arany | A cél helye a két minta között. |
| csatorna ciklus | Az interpolációt R-re, G-re és B-re is elvégzi. |
| csatorna + 1 | Az eredeti tömbben a 0. elem idő, a színek eggyel később kezdődnek. |
| return rgb | Visszaadja a három új idősort. |

A visszatérő rgb[0] vörös, rgb[1] zöld, rgb[2] kék idősor. Az rgb[1][20] a zöld idősor huszonegyedik értéke.

A main ezt a metódust csak kész ablak esetén hívja. A minták a nanoTime alapú időmérésből növekvő időrendben érkeznek.

Az újramintázás a meglévő pontok közé számol köztes értékeket. A kamera eredeti információtartalmát nem növeli.

## 8. PulzusSzamitas – a három jelképzés

Minden algoritmus ugyanazt az RGB-idősort kapja, és egyetlen double[] jelet ad. A jelből a közös bpm metódus készít pulzusszámot.

### atlag és szoras

Az atlag a for ciklusban összeadja az elemeket, majd oszt az elemszámmal.

A szoras először átlagot számol. Minden adatból kivonja az átlagot, az eltérést négyzetre emeli, a négyzeteket összeadja, elosztja a darabszámmal, majd négyzetgyököt von.

Például a 2 és 4 átlaga 3. Az eltérések -1 és +1. Négyzeteik 1 és 1. Ezek átlaga 1, négyzetgyöke 1. A szórás 1.

A kozep az átlag, az elteres az adott elem átlagtól vett különbsége, a negyzetOsszeg a négyzetek összege. A Math.sqrt négyzetgyököt számol. A teljes feldolgozott jel leíró szórását számoljuk.

### normalizal

~~~java
normal[csatorna][i] = rgb[csatorna][i] / atlag - 1;
~~~

Minden értéket a saját csatornája átlagával osztunk, majd egyet kivonunk. Így az alapszinthez képest arányos változást kapunk.

100-as csatornaátlagnál 101-es értékből 0.01 lesz, azaz egyszázalékos emelkedés. Az eltérő alapszintű csatornákat is a saját átlagukhoz viszonyítjuk.

A külső ciklus a három csatornán, a belső az időpontokon megy végig. Új tömbbe írunk.

Az EPSZILON 0.00000001. Ha az átlag ennél kisebb, a kimeneti sor kezdeti nullái maradnak. A nagyon kicsi számmal vagy nullával osztást kerüljük.

### GREEN

~~~java
public static double[] green(double[][] rgb) {
    return rgb[1].clone();
}
~~~

A zöld csatorna időbeli változását használjuk. A clone másolatot készít a zöld tömbről. Az átlaglevonást és súlyozást a közös bpm végzi.

Public, mert a main használja. Static, mert saját példányállapot nélkül dolgozik.

### CHROM

Először normalizálunk, majd két darab hosszúságú munkatömböt készítünk. Minden időpontra.

~~~java
x[i] = 3 * r - 2 * g;
y[i] = 1.5 * r + g - 1.5 * b;
~~~

Az r, g, b az adott időpont normalizált csatornái. A két képlet eltérő színkombinációt állít elő. Az együtthatók a CHROM alapképletéből származnak.

~~~java
double alfa = szoras(x) / Math.max(szoras(y), EPSZILON);
~~~

Az alfa az ingadozások aránya. 0.02-es x-szórás és 0.01-es y-szórás esetén 2. A Math.max a két szám nagyobbikát adja, így a nevező legalább EPSZILON.

~~~java
jel[i] = x[i] - alfa * y[i];
~~~

A végső jel az x és a méretre igazított y különbsége. A módszer a színkombinációk közös változásainak egy részét próbálja csökkenteni.

Két for ciklus van, mert az alfa kiszámításához már az egész x és y tömbnek rendelkezésre kell állnia.

### POS

A felépítés hasonló, a színkombinációk és az összegzés eltérnek.

~~~java
x[i] = g - b;
y[i] = g + b - 2 * r;
double alfa = szoras(x) / Math.max(szoras(y), EPSZILON);
jel[i] = x[i] + alfa * y[i];
~~~

Az első jel zöld és kék különbsége. A második zöld és kék összegéből kétszer a vöröset vonja ki. A szórásaránnyal igazított y-t hozzáadjuk x-hez.

A képlet a bőrszínhez kapcsolódó színváltozásokból próbál pulzusszerű jelet kiemelni. A teljes normalizálás és szórásarány itt is a 15 másodperces ablakra készül.

## 9. bpm – hogyan lesz jelből pulzusszám?

### Kezdőellenőrzés

~~~java
if (jel.length < 2 || szoras(jel) < EPSZILON) {
    return Double.NaN;
}
~~~

Legalább két adat és észlelhető változás kell. A két függőleges vonal logikai VAGY. Bármelyik hiba elegendő a kilépéshez. Állandó színjelből nem választunk pulzust.

### Átlaglevonás és Hann-súlyozás

~~~java
double kozep = atlag(jel);
double suly = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / (jel.length - 1));
sulyozott[i] = (jel[i] - kozep) * suly;
~~~

Az átlaglevonás eltávolítja az állandó alapszintet. A súly a két végponton 0, középen közel 1. Ezért az ablak szélei kisebb súlyt kapnak a frekvenciavizsgálatban.

A cél az időablak kivágásának hatásait mérsékelni. A képlet Hann-ablakot ad. A Math.PI a pí, a Math.cos a radiánban megadott szög koszinusza.

A képlet levezetése túlmutat a program bemutatásán. Azt tudd elmondani, hogy a széleket halkítjuk, és az így súlyozott jelet vizsgáljuk.

### A ritmusjelöltek

~~~java
for (int pulzus = 45; pulzus <= 180; pulzus++) {
    double frekvencia = pulzus / 60.0;
~~~

A külső ciklus 45, 46, 47, ... 180 BPM-et próbál. A 60-nal osztás Hz-re, vagyis másodpercenkénti ismétlődésszámra vált. A 90 BPM például 1.5 Hz.

A tartomány választott programbeállítás. Az ezen kívüli ritmust a program nem tudja helyesen visszaadni.

### Összehasonlítás szinusz- és koszinuszhullámmal

~~~java
double ido = (double) i / MeresiAblak.MINTA_MASODPERC;
double szog = 2 * Math.PI * frekvencia * ido;
szinuszOsszeg += sulyozott[i] * Math.sin(szog);
koszinuszOsszeg += sulyozott[i] * Math.cos(szog);
~~~

Az i / 30 a minta időpontja az egyenletes adatsorban. A szog a kipróbált ritmus hullámának helyzetét adja. A jel és a próbahullám értékeit összeszorozzuk, a szorzatokat összeadjuk.

Egyező ritmusnál a hozzájárulások összeadódhatnak. Eltérő ritmusnál részben kiolthatják egymást.

A kétféle próbahullám az ismeretlen kezdőfázist kezeli. Ugyanaz a ritmus kezdődhet a hullám tetején, alján vagy közepén.

~~~java
double ero = szinuszOsszeg * szinuszOsszeg
        + koszinuszOsszeg * koszinuszOsszeg;
~~~

Az ero a két összeg négyzetének összege. Az adott ritmus spektrális erősségét hasonlítjuk össze a többi jelölttel.

Ez közvetlen frekvenciakeresés, a Fourier-vizsgálat elvére épül. A kiválasztott frekvenciákat egyenként számoljuk ki.

### A maximum keresése

~~~java
if (ero > legnagyobbEro) {
    legnagyobbEro = ero;
    legjobbBpm = pulzus;
}
~~~

Kezdetben legnagyobbEro = 0, legjobbBpm = NaN. Minden új rekordnál eltesszük az erősséget és a hozzá tartozó BPM-et. Végül a legjobbBpm értékkel térünk vissza.

A legerősebb ritmust keressük. A program külön megbízhatósági pontszámot nem számol.

### A számítások változói

| Változó | Szerep |
| --- | --- |
| normal | Normalizált RGB-csatornák. |
| darab | Az idősor elemszáma. |
| x, y | A két színkombináció munkajele. |
| r, g, b | Egy időpont normalizált színei. |
| alfa | A szórások aránya. |
| jel | A módszer egydimenziós kimenete. |
| sulyozott | Átlaglevonás és Hann-súlyozás utáni jel. |
| pulzus | Az éppen kipróbált BPM. |
| frekvencia | A próbaritmus Hz-ben. |
| szinuszOsszeg, koszinuszOsszeg | Az adott ritmushoz gyűjtött szorzatösszegek. |
| legnagyobbEro, legjobbBpm | Az eddigi nyertes és az erőssége. |

## 10. JsonNaplo – a fájlkezelés

### Adattagok és konstruktor

| Adattag | Típus | Szerep |
| --- | --- | --- |
| fajl | Path | A mérés eredményfájljának útvonala. |
| iro | RandomAccessFile | A megnyitott fájl kezelője. |
| pozicio | long | A következő írás kezdőhelye. |
| elso | boolean | Kell-e vessző az új bejegyzés elé. |

A fajl és iro final, mert egy objektum ugyanazt a fájlt használja. A pozicio és elso az írások során változik.

~~~java
Files.createDirectories(Path.of("meresek"));
fajl = Files.createTempFile(Path.of("meresek"), "pulzus_", ".json");
iro = new RandomAccessFile(fajl.toFile(), "rw");
iro.writeBytes("[\n]\n");
pozicio = 2;
~~~

A createDirectories szükség esetén mappát készít. A createTempFile egyedi nevű fájlt készít a meresek mappában. A fájl ott marad, amíg valaki el nem távolítja.

A toFile Path-ból File objektumot ad a konstruktor számára. Az rw mód olvasást és írást enged.

A kezdő fájl egy üres JSON-lista. A \n sortörés. A [ pozíciója 0, az utána lévő sortörésé 1, a ] pozíciója 2. Ezért a pozicio kezdetben 2.

A throws IOException azt jelzi, hogy a konstruktor ilyen hibát továbbadhat a hívónak. Az elkapását a main végzi.

### getFajl

Public példánymetódus, visszaadja az adott fájl abszolút útvonalát a konzolos kiíráshoz.

### ir

A seek(pozicio) megadja, honnan kezdődjön az új írás. A régi lezárás elé írunk.

Ha az elso értéke false, vesszőt teszünk az előző és a következő JSON-objektum közé.

A String.format elkészíti a bejegyzés szövegét. A Java szövegében a \" egy idézőjel karakterét jelenti. A fájlban normál idézőjel jelenik meg.

A szam metódus számjegyeket vagy null szöveget ad. A JSON-ban a szám és a null idézőjel nélkül, az allapot szövege idézőjelek között szerepel.

A writeBytes kiírja a sort. A getFilePointer megadja az aktuális írási helyet. Ezt eltesszük a következő bejegyzés pozíciójának. Utána újból kiírjuk a sortörést és a lezáró ] jelet. Végül elso = false.

Minden teljesen befejezett ir hívás után lezárt, olvasható JSON-lista marad. A fájlt nem kell teljes egészében újraírni. Az írás közbeni kényszerített leállítás vagy fájlhiba az utolsó bejegyzést sértheti.

Az allapot a programban használt három rögzített, ékezet nélküli szöveg egyike. A writeBytes ehhez és a számok karaktereihez megfelelő. Szabadon beírható nevek tárolásához külön karakterkódolás és JSON-escape kezelés is kellene.

### close és AutoCloseable

~~~java
public class JsonNaplo implements AutoCloseable
~~~

Az implements interfész megvalósítását jelenti. Az AutoCloseable close metódust ír elő, így a naplót a try zárójelébe tehetjük.

~~~java
@Override
public void close() throws IOException {
    iro.close();
}
~~~

Az @Override jelzi a fordítónak, hogy egy előírt vagy örökölt metódust valósítunk meg. Elírt névnél hibát kapnánk.

A close public, mert az interfész műveletét elérhetővé kell tenni. Példánymetódus, mert az adott fájlt zárja be.

## 11. Egy teljes másodperc végigkövetése

Tegyük fel, hogy 16.2 másodpercnél járunk.

1. A read új képet olvas.
2. A homlokKeresese kijelöli a homlokot.
3. A Core.mean kiszámolja a képrészlet színátlagát.
4. A MeresiAblak eltárolja az időt és az RGB-t, eldobja a túl régi adatot.
5. A masodperc 16. Ha utolsoMasodperc még 15, most új eredmény készül.
6. Az egyenletesMintak az 1.2–16.2 másodperces szakaszból 451 pontot készít.
7. A GREEN, CHROM és POS három jelet számol.
8. A közös bpm mindegyikhez külön pulzusszámot választ.
9. A konzol és a JSON megkapja az eredményt.
10. Megjelenik a kamerakép a kerettel, kezdődik a következő cikluskör.

16.3 másodpercnél új képadat már gyűlik, új eredménysor a következő megfigyelt egész másodpercnél lesz.

## 12. Ötórás tanulási terv

A terv összesen 300 perc. Ha valamelyik alapfogalom bizonytalan, annak több idő kellhet.

| Idő | Teendő | Mit tudj utána? |
| --- | --- | --- |
| 0–30 perc | Futtatás, keret, konzol, JSON megfigyelése. | Mi a bemenet és a kimenet? |
| 30–90 perc | Java-alapok és main a kóddal párhuzamosan. | Miért public, private, static, final? Hogyan halad a ciklus? |
| 90–135 perc | MeresiAblak, kézzel felírt néhány mintával. | Miért kell lista, időbélyeg, ablak és interpoláció? |
| 135–210 perc | GREEN, normalizálás, szórás, CHROM, POS, bpm. | Hogyan lesz színből jel és jelből BPM? |
| 210–240 perc | JSON és hibakezelés. | Mikor záródik a fájl, mit jelent a null? |
| 240–300 perc | Hangos bemutatás, kérdések, kis módosítások. | Egy kiválasztott sor szerepét saját szavakkal elmondod. |

### Három rövid gyakorlat

1. KAMERA_ABLAK = false. Futtasd, majd Enterrel állítsd le. Mondd el, melyik if blokk marad ki.
2. ABLAK_MASODPERC = 10. Számold ki, hány egyenletes minta lesz, majd próbáld ki. A válasz 301. Utána állítsd vissza 15-re.
3. Takard le a kamerát, majd nézz vissza. Kövesd a nincs_arc és gyujtes állapotokat. Mondd el, miért kell új ablak.

## 13. Bemutatóra várható kérdések

**Mi a program célja?** A homlok kameraképes színváltozásából háromféle jelképzéssel pulzust becsül, és konzolra, valamint JSON-ba írja.

**Miért négy osztály?** Külön feladat a kamera, a mintatárolás, a matematika és a fájlírás. A main kapcsolja össze őket.

**Mi a saját kód és mi a külső könyvtár?** A négy Java-osztály saját összekapcsolás, tárolás, újramintázás, egyszerűsített számítás és naplózás. Az OpenCV adja a kamerás és képműveleteket, a kész XML az arcfelismerő modell.

**Miért static a bpm?** A paraméteréből számít, hívások között állapotot nem tárol.

**Miért nem static a hozzaad?** Az adott mérési ablak saját mintalistáját módosítja.

**Miért private a mintak?** Kívülről a hozzáadási és lekérdezési műveleteket használjuk, a tárolás szabályait egy helyen tartjuk.

**Mitől final a lista?** A hivatkozás egyszer kap értéket, a lista tartalma továbbra is változhat.

**Miért double az idő?** A minták pontos időközéhez a tört másodperc is szükséges.

**Miért van long masodperc is?** Az egész rész változásával ritkítjuk a kiírást.

**Miért 15 másodperc?** Több ismétlődést vizsgálunk együtt. Az ablak hosszának és a frissítés gyakoriságának külön szerepe van.

**Miért lehet másodpercenként eredmény?** Mindig az aktuális utolsó 15 másodpercet számoljuk újra, az ablak csúszik.

**Miért kell interpoláció?** A kamera időközei ingadozhatnak, a frekvenciakereső egyenletes 30 Hz-es jelet vár.

**Mi a különbség a három módszer között?** GREEN a zöld csatorna, CHROM és POS a három normalizált szín különböző kombinációja.

**Miért mínusz a CHROM és plusz a POS vége?** A két módszer saját kombinációs alapképletét követjük.

**Honnan jön a BPM?** 45–180 BPM között minden jelölt ritmust szinusz- és koszinuszhullámokkal vizsgálunk. A legerősebbet választjuk.

**Miért szinusz és koszinusz is?** Az ismeretlen kezdőfázis kezeléséhez.

**Miért kell Hann-súlyozás?** Az ablak széleit kisebb súllyal vesszük, mérsékelve a kivágás hatását.

**Miért kell EPSZILON?** A nullához közeli nevező és a túl kicsi változás kezelésére.

**Miért lehet rossz a becslés?** Mozgás, fényváltozás, zaj, elcsúszó mérési terület és az egyszerűsített feldolgozás miatt.

**Három azonos szám bizonyítja a pontosságot?** Közös zavaró ritmus is megjelenhet mindháromban. Referenciamérés szükséges az értékeléshez.

**Mit jelent a null a JSON-ban?** Az adott másodperchez nincs számeredmény.

**Mi az AutoCloseable?** Interfész, amely close metódust ír elő, és lehetővé teszi az automatikus lezárást a try-with-resources végén.

**Mi az @Override?** Jelzi és ellenőrizteti az előírt vagy örökölt metódus megvalósítását.

**return vagy break?** A return a metódust, a break a ciklust fejezi be.

**Miért rajzolunk az átlagolás után?** A zöld keret megváltoztatná a mért színátlagot.

**Mi történik, ha eltűnik az arc?** Legfeljebb fél másodpercig a régi területet használjuk, utána töröljük az ablakot és újra gyűjtünk.

**Miért kétféle idő?** A nanoTime különbsége eltelt időt mér. A currentTimeMillis valódi időponthoz köti a naplóbejegyzést.

**Miért egyszerűsített a POS és a CHROM?** A tanulhatóság miatt a színkombinációs alapképleteket egyetlen 15 másodperces ablakon használjuk. Rövid belső ablakok és külön sávszűrés további fejlesztés lehetne.

## 14. Ellenőrzés és források

A fordítást és a számítások működését ellenőriztük. Öt mesterséges RGB-jel frekvenciája 48, 72, 90, 120 és 174 BPM volt, mindhárom módszer mindegyikre a várt egész értéket adta. Ezek a tesztek a matematikai feldolgozást ellenőrzik. Valós kamerás mérési pontosságot nem igazolnak.

Ellenőriztük az állandó jel hiányzó eredményét, az adatrés utáni újragyűjtést, a JSON első és második bejegyzését, a modell betöltését és az arc nélküli kép kezelését is.

Az előnézeti ablak megjelenítését, a zöld keret rajzolását és az ablak bezárását mesterséges képpel ellenőriztük. Az élő kamerát a tesztkörnyezet nem érte el. A saját laptopon ezért az első lépés a KameraProba elindítása és a zöld keret megjelenésének ellenőrzése.

A Java-forrásokat a javac fordítóval, Java 17-es célszintre sikeresen lefordítottuk a helyben meglévő OpenCV-könyvtárral. A teljes Maven-életciklus offline ellenőrzését hiányzó Maven-pluginfüggőségek akadályozták. IntelliJ-ben a szokásos Maven-betöltéshez az első alkalommal internetkapcsolat szükséges lehet.

A képletek eredeti közleményeinek bibliográfiai adatai a pyVHR készítőinek dokumentációjában szerepelnek. A saját Java-változat határait az 1. fejezet rögzíti.

- [pyVHR – GREEN, CHROM, POS és az eredeti közlemények](https://phuselab.github.io/pyVHR/pyVHR.BVP.html)
- [OpenCV – VideoCapture](https://docs.opencv.org/4.9.0/javadoc/org/opencv/videoio/VideoCapture.html)
- [OpenCV – HighGui](https://docs.opencv.org/4.9.0/javadoc/org/opencv/highgui/HighGui.html)
- [Java – System és időmérés](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/System.html)
- [Java – RandomAccessFile](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/RandomAccessFile.html)
- [Oracle – finally](https://docs.oracle.com/javase/tutorial/essential/exceptions/finally.html)

## 15. Hogyan magyarázz el egy kiválasztott sort?

1. Mondd el, milyen adatot kap vagy melyik változót olvassa.
2. Mondd el, milyen műveletet végez.
3. Mondd el, mit ad vissza vagy melyik állapotot módosítja.
4. Kösd a program céljához.

Például az ablak.hozzaad a képkocka idejét és színátlagát kapja. Hozzáadja a mintát, eldobja a túl régi adatot. Ezzel előkészíti a következő 15 másodperces pulzusbecslést.
