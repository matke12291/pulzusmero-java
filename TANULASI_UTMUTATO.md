# A pulzusmérő védése

## Hogyan kezdd a bemutatót?

> Webkameraképből becsülök pulzust. Az arc felismerése után minden képkockán kiszámítom a homlok átlagos vörös, zöld és kék színértékét. Ezek időbeli változásából három algoritmus készít jelet. Mindhárom jelnél megkeresem a legerősebb ritmust, majd az eredményeket kiírom és elmentem. A mentett fájl később kamera nélkül is visszaolvasható.

A bemutatóhoz nyisd meg egymás mellett a `KameraProba`, a `MeresiAblak` és a `PulzusBecslo` osztályt. A [README](README.md) tartalmazza a kipróbált példához tartozó bemenetet és a várt konzolkimenetet.

## Egy minta útja a kamerától a fájlig

1. **`KameraProba.main`** megnézi az `args` tömböt. Üres tömbnél élő mérést indít előnézettel. A `--visszaolvas` kapcsolónál megnyitja a megadott fájlt és kiírja a kapott bejegyzéseket.
2. **`KamerasMeres.indit`** betölti az OpenCV-t és az XML arcmodellt, majd megnyitja a 0-s kamerát. Egy `MeresiAblak` és egy `PulzusBecslo` készül a teljes mérésre. A `while` ciklus egy köre egy beolvasott képkockával dolgozik.
3. **`homlokKeresese`** szürkeárnyalatos másolatot készít az arckereséshez. Pontosan egy találatnál az arc téglalapjából kijelöl egy kisebb homlokrészt. Az eredeti színes képből a `Core.mean` kiszámítja ennek átlagát. Az OpenCV B, G, R sorrendben adja vissza az értékeket, ezért a `hozzaad` a 2., 1., 0. indexet kapja.
4. **`MeresiAblak.hozzaad`** ellenőrzi az új mintát, hozzáadja a listához és kiejti a túl régi elemeket. Például az `ablak.hozzaad(4.2, 110, 125, 89)` azt tárolja, hogy a mérés kezdetétől 4,2 másodpercnél ennyi volt az R, G és B átlag.
5. **`PulzusBecslo.ertekel`** másodpercenként kapja meg az aktuális ablakot. Ha nincs arc vagy az ablak még töltődik, csak állapotot ad. Ha kész, ugyanabból az RGB-tömbből háromféle jelet képez, és külön kiszámítja mindhárom BPM-jét.
6. **`MeresiEredmeny`** egyetlen másodperc eredménye. Ugyanezt az objektumot kapja meg a `Konzol.kiir` és a `JsonNaplo.ir`. Így a fájl és a konzol ugyanazt a mérést mutatja.

## Mit tárol az ablak?

A `SzinMinta` Java `record`. A komponensei (`ido`, `r`, `g`, `b`) privát, végleges mezőkhöz tartoznak. A Java elkészíti az olvasómetódusokat, például `minta.g()`. A konstruktor ellenőrzi, hogy az idő véges és nemnegatív, a színek pedig 0 és 255 közé esnek. A `MeresiEredmeny` szintén record, ott egy teljes becslés adatai tartoznak össze.

```java
private final ArrayList<SzinMinta> mintak = new ArrayList<>();
```

- A `private` miatt a főprogram a `hozzaad` metódust használja a lista módosításához. Így a hozzáadáskor mindig lefut az ellenőrzés.
- Az `ArrayList<SzinMinta>` növelhető lista. A fordító tudja, hogy minden eleme `SzinMinta`.
- A `final` azt rögzíti, hogy a `mintak` mező végig ugyanarra a listára hivatkozik. Az `add` és a `clear` ennek a listának a tartalmát módosítja.
- Ha két példányod van, `elso.hozzaad(...)` az első ablak listájába tesz mintát. A főprogram egyetlen ablakot használ újra. Fél másodpercnél hosszabb mintakimaradáskor kiüríti.

**Miért csúszó az ablak?** Ha már eltelt 15 másodperc, az első becslés nagyjából a 0–15. másodpercet használja. A következő másodpercben az ablak már az 1–16. másodperc körüli adatokat fedi. A két becsléshez sok közös minta tartozik.

**Miért kell az `egyenletesMintak()`?** A valódi kamera képei kissé szabálytalan időpontokban érkezhetnek. A BPM-kereső egyenletes, másodpercenként 30 értékből álló jelet vár. Két ismert mintából a köztes értéket egyenesen becsüljük. Ha az egyik zöld átlag 100, a másik 104, félúton 102-t használunk. Ez a lineáris interpoláció.

**Miért 451 a tömb hossza?** Tizenöt másodperc alatt 450 darab 1/30 másodperces **időköz** van. A kezdő- és végponttal együtt 451 időpontot veszünk. Ez a kiszámított tömb mérete. A nyers képkockák száma a kamerától függ. A `kesz()` legalább 151 nyers mintát és legalább 15 másodperces időtartamot kér.

## Az OOP-rész három soron megmutatva

```java
private final PulzusAlgoritmus green = new Green();
```

Olvasd balról jobbra. A `green` nevű mező típusa `PulzusAlgoritmus`. A `new Green()` jobb oldalon létrehozza a konkrét objektumot. A `Green implements PulzusAlgoritmus` miatt ez az objektum tárolható ilyen típusú mezőben.

```java
public interface PulzusAlgoritmus {
    double[] jel(double[][] rgb);
}
```

Az interfész megmondja, milyen metódust lehet meghívni. A bemenetben három sor van (R, G, B), az oszlopok az időpontok. A kimenet egyetlen értéksor ugyanazokra az időpontokra.

```java
double[] jel = algoritmus.jel(rgb);
double bpm = PulzusSzamitas.bpm(jel);
```

Ez a `PulzusBecslo.becsul` belseje. Amikor `becsul(green, rgb)` fut, az első sor a `Green.jel` metódusába lép. Amikor `becsul(chrom, rgb)` fut, ugyanaz a sor a `Chrom.jel` metódusába lép. A Java futás közben a kapott objektum alapján választ megvalósítást. Ez a **futásidejű polimorfizmus**. A konkrét osztályokban az `@Override` azt is ellenőrizteti a fordítóval, hogy a metódus megfelelően valósítja meg a szerződést.

**Miért Strategy a neve?** A `PulzusBecslo` mindhárom jelképzési eljárást ugyanazzal a lépéssel tudja futtatni. Az algoritmusonként eltérő viselkedést egy-egy objektumba tettük. Egy új jelképzés ugyanennek az interfésznek az új megvalósítása lehet. Ha az eredményét a rögzített három mellett is meg akarjuk jeleníteni és menteni, az eredménymezőket is bővíteni kell.

**Miért maradhat a `bpm` statikus?** A `PulzusSzamitas.bpm(jel)` minden módszerhez ugyanazt a frekvenciakeresést végzi, a paraméterből és konstansokból dolgozik. A `MeresiAblak.hozzaad` viszont az adott ablak saját listáját módosítja. Ezért az utóbbit egy konkrét ablakon hívjuk.

## Hogyan lesz a színből BPM?

| Módszer | Mi történik a mintákkal? |
|---|---|
| `Green.jel` | Visszaadja a zöld csatorna értékeinek másolatát. |
| `Chrom.jel` | Csatornánként átlaghoz viszonyítja az RGB-értékeket. Két jelsort számol, majd `x − alfa · y` képlettel egyesíti őket. |
| `Pos.jel` | Ugyanígy normalizál. Más színkombinációkkal dolgozik, és `x + alfa · y` adja az eredményt. |

A `normalizal` csatornánként az `érték / átlag − 1` műveletet használja, ha az átlag elég nagy. Az `alfa` az `x` és `y` szórásából adódó súly. Az `EPSZILON` kis pozitív számként védi az osztást.

A közös `bpm` metódus levonja a jel átlagát, és az ablak széleit kisebb súllyal veszi figyelembe. Ezután 45-től 180-ig végigpróbálja az egész BPM-eket. Minden jelöltnél megvizsgálja, mennyire illik a mért jel az adott frekvenciájú szinuszhoz és koszinuszhoz. A legerősebb illeszkedéshez tartozó BPM-et adja vissza. Egy 1,2 Hz-es ritmus másodpercenként 1,2 ismétlés, így `1,2 × 60 = 72 BPM`.

Állandó színnél nincs változás, amiből ritmust lehetne keresni. A számoló ilyenkor `Double.NaN`-t ad. A becslő ezt `null`-ra alakítja. Ezért az eredményben `Integer` a BPM típusa. Egy egyszerű `int` csak egész számot tárolhatna.

## Napló, rendezés és hibakezelés

**Írás.** A `JsonNaplo` új fájlt nyit az adott méréshez. Először egy üres JSON-tömböt ír bele. A `tombVege` megjegyzi a helyet, ahol a következő bejegyzés kezdődhet. A `seek` erre a pozícióra áll, az `ir` beszúrja a Gson által szöveggé alakított eredményt, és újra lezárja a tömböt. Így minden sikeresen befejezett írás után megnyitható a teljes napló.

**Olvasás.** A `beolvas` fájlból `List<MeresiEredmeny>` listát épít. Megnézi a mezőket és a típusokat, majd meghívja a record konstruktorát. A konstruktor ugyanazokat az értékszabályokat érvényesíti, mint élő méréskor. A régi fájl `unix_ido` mezője a Java-kódban `unixIdo`.

```java
sorok.sort(Comparator.comparingLong(MeresiEredmeny::masodperc));
```

A `sort` helyben rendezi a listát. A `comparingLong` olyan összehasonlítást készít, amely minden objektumból egy `long` kulcsot vesz. A `MeresiEredmeny::masodperc` megmondja, hogy ezt a kulcsot a `masodperc()` adja. A mellékelt két sor ezért 0, majd 15 sorrendben jelenik meg.

**Kétféle hiba.** Ha nincs meg a fájl, az olvasás `IOException`-t jelez. Ha a fájlban például 999 BPM szerepel, az adat sérti a program 45–180-as szabályát, ezért `HibasMeresException` keletkezik. Ez az `IllegalArgumentException` leszármazottja. A `KameraProba` elkapja a hibát és kiírja az okát. A `try-with-resources` automatikusan meghívja a `close()` metódust. A kamera és a képmátrixok erőforrásait a `finally` blokk szabadítja fel.

## Tesztek, amelyeket a védésen is megmutathatsz

- A `PulzusBecsloTest` egyik tesztjében 15 másodpercig a zöld érték változik 1,2 Hz-en. A várható 72 BPM-et előre tudjuk. A teszt a nyers minták hozzáadásától a három végső becslésig végigfut.
- Az állandó színt vizsgáló tesztben a teljes ablak elkészül, de egyik számítás sem talál jelet. Mindhárom eredmény `null`.
- A `JsonNaploTest` ideiglenes mappába ír. Először egy későbbi, majd egy korábbi bejegyzést ment. Visszaolvasáskor összehasonlítja a teljes eredményobjektumokat és a sorrendjüket.
- Az `assertThrows` azt ellenőrzi, hogy egy szándékosan hibás bemenet tényleg a megfelelő kivételt okozza. Minden teszt kamera nélkül futtatható a `mvn test` paranccsal.

## Rövid próba a védés előtt

| Kérdés | Amit érdemes megmutatni a kódban |
|---|---|
| Hol történik az egységbezárás? | A `MeresiAblak` privát listája és az ellenőrzést végző `hozzaad`. |
| Mi a különbség a minta és az eredmény között? | Egy képkocka RGB-átlaga egy `SzinMinta`. Egy kiértékelt másodperc három BPM-je és állapota egy `MeresiEredmeny`. |
| Melyik sor bizonyítja a polimorfizmust? | `algoritmus.jel(rgb)`. Mondd el, milyen konkrét objektum lehet az `algoritmus` változóban. |
| Hogyan működnek együtt az osztályok? | A `KamerasMeres` gyűjt, a `MeresiAblak` tárol és újramintáz, a `PulzusBecslo` számol, a `JsonNaplo` ír és visszaolvas. |
| Mi mutatja, hogy az adat túléli az újraindítást? | Egy teljesen új indításban futtasd a `--visszaolvas` módot egy korábban mentett fájlon. |
| Mi a projekt legfontosabb korlátja? | A fény és a mozgás is periodikus színváltozást okozhat. Az algoritmus a képi jel legerősebb ritmusát becsüli. |

**Javasolt olvasási sorrend.** Először kövesd végig egy minta útját, majd mondd el saját szavaiddal a három Strategy-sort. Végül indítsd el a kamera nélküli példát, és nyisd meg azt a JUnit-tesztet, amely előre ismert 72 BPM-et ellenőriz.
