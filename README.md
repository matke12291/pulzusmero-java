# Kamerás pulzusmérő

**Programozás 2 · Németh Máté Barnabás**

A felhasználó webkamerával szeretné megfigyelni, hogyan változik a homlokának átlagos színe, és ebből három módszer milyen pulzust becsül. A program élőben kiírja a GREEN, CHROM és POS eredményét, másodpercenként JSON-ba menti a mérést, és egy választott korábbi mérést időrendben is meg tud jeleníteni.

## Gyors próba kamera nélkül

JDK 17 vagy újabb és Maven 3.9 ajánlott. Az első fordításhoz internetkapcsolat szükséges. A parancsokat abban a mappában futtasd, amelyben a `pom.xml` van.

```powershell
mvn clean verify
mvn dependency:copy-dependencies "-DincludeScope=runtime"
java -cp "target/classes;target/dependency/*" KameraProba --visszaolvas docs/pelda.json
```

A mellékelt példában a 15. másodperc van előrébb a fájlban. A feldolgozás után a konzolon ezt látod.

```text
0 s | GREEN=-- CHROM=-- POS=-- BPM | gyujtes
15 s | GREEN=72 CHROM=73 POS=72 BPM | becsles
Beolvasott bejegyzések: 2
```

A `mvn test` csak a tesztelési fázisig fut. A `mvn clean verify` tiszta fordítást, JUnit-tesztet és csomagolást is végez. Linuxon és macOS-en a Java-osztályútvonal elválasztója kettőspont, tehát `"target/classes:target/dependency/*"`.

## Élő mérés

Az előző parancsok után Windows alatt így indul a kamera.

```powershell
java -cp "target/classes;target/dependency/*" KameraProba
```

IntelliJ IDEA-ban nyisd meg a `pom.xml`-t projektként, töltsd be a Maven-függőségeket, majd futtasd a `KameraProba.main` metódust. A munkakönyvtár a projekt gyökere legyen, innen töltődik be a `modellek/haarcascade_frontalface_default.xml`. Az előző példát a Run Configuration **Program arguments** mezőjében a `--visszaolvas docs/pelda.json` értékkel próbálhatod ki.

| Művelet | Argumentum | Eredmény |
|---|---|---|
| Élő mérés előnézettel | üresen hagyva | A zöld téglalap mutatja a homlok mérési területét. |
| Élő mérés konzolban | `--konzol` | Ugyanaz a mérés és mentés, előnézet nélkül. |
| Régi mérés megnyitása | `--visszaolvas "fájl elérési útja"` | Kiírja a mérési másodperc szerint rendezett sorokat. |
| Használat | `--segitseg` | Kiírja az indítási lehetőségeket. |

Élő méréshez engedélyezd a webkamerát (alapértelmezett indexe 0), és nézz szemből a kamerába egyenletes fényben. Az első becsléshez legalább 15 másodpercnyi használható adat kell. Leállításkor nyomj Entert a konzolban vagy ESC-et az előnézeti ablakban. Minden mérés külön `meresek/pulzus_…json` fájlba kerül. A program megjeleníti a pontos útvonalat.

| Állapot | Jelentés |
|---|---|
| `gyujtes` | Van követett homlokterület, az időablak még töltődik. |
| `nincs_arc` | Jelenleg nincs használható homlokterület. |
| `becsles` | Elkészült a jelfeldolgozás. Egy adott módszer eredménye jel hiányában üres lehet. |

A hiányzó érték a konzolon `--`, a fájlban `null`. A `unix_ido` a valós idő Unix-másodpercben, a `masodperc` a mérés kezdete óta eltelt egész másodperc.

## OOP-megoldás és követelmények

| Követelmény | Hol látható a kódban? |
|---|---|
| Egységbezárás és objektumok kapcsolata | Egy `MeresiAblak` saját, privát `ArrayList<SzinMinta>` listát kezel. A `hozzaad` hozza létre a mintát. Egy ablakhoz nulla vagy több minta tartozik. |
| Absztrakció, altípusok és polimorfizmus | A `PulzusAlgoritmus` interfész egy `jel(rgb)` műveletet ír elő. A `Green`, `Chrom` és `Pos` saját implementációt ad. A `PulzusBecslo.becsul` mindhármat az interfész típusán keresztül hívja. |
| **Strategy tervezési minta** | A környezet a `PulzusBecslo`, a közös szerződés a `PulzusAlgoritmus`, a három konkrét stratégia a három jelképző osztály. Így ugyanaz a becslőlépés mindhárom jelképzést használhatja, és közös marad a BPM-keresés. |
| Generikus gyűjtemény és rendezés | A minták és a beolvasott eredmények típusa ismert. A `JsonNaplo.beolvas` a `Comparator.comparingLong(MeresiEredmeny::masodperc)` segítségével időrendbe rendezi a sorokat. |
| Saját kivétel és ellenőrzés | A `HibasMeresException` például az ismétlődő mintaidőt vagy egy tartományon kívüli BPM-et jelzi. A belépési pont érthető hibaüzenetet ír. |
| Adatmegőrzés | A `JsonNaplo` ugyanazt a JSON-mezőkészletet írja és olvassa, mint a korábbi projektverzió. Az író és az olvasó is `try-with-resources` blokkban zárul. |
| Tesztelés | A `src/test/java` alatt JUnit-tesztek ellenőrzik az állapotokat, a három algoritmust, a hibás adatot, a JSON-mentést, a visszaolvasást és a rendezést. |

A `modell` csomag az adatoké és szabályaiké, a `szamitas` a becslésé, a `tarolas` a naplóé, a `felulet` a kameráé és a konzolos megjelenítésé. A rövid `KameraProba` belépési pont választja ki az üzemmódot.

## Tervezési döntések és korlátok

- Egy mérés alatt ugyanaz az ablak gyűjti az új mintákat. A program az utolsó 15 másodpercből képez 30 Hz-es egyenletes jelet. Az egymást követő becslések egy másodperccel tolódnak el.
- Egy arc homlokterületét használjuk. Fél másodpercnél hosszabb kiesés után újra elegendő mintát kell gyűjteni.
- A CHROM és a POS egyszerűsített változata a teljes ablakon számol. A frekvenciakeresés 45–180 BPM között, egész értékekkel dolgozik. A mozgás és a megvilágítás változása befolyásolja az eredményt.
- A fájl a becsléseket őrzi meg. A kameraképkockák csak a feldolgozás idejére élnek a memóriában. A mesterséges tesztjel az algoritmus működését ellenőrzi, az emberi mérés pontosságához külön referenciaeszközös mérés szükséges.

## Dokumentáció

- [UML-osztálydiagram és jelmagyarázat](docs/osztalydiagram.md)
- [Felhasználói történetek és elfogadási feltételek](docs/felhasznaloi-tortenetek.md)
- [Tanulási útmutató a védéshez](TANULASI_UTMUTATO.md)
- [Az 1.0.0 verzió kiadási jegyzete](docs/kiadas-1.0.0.md)

A saját programkód licencét a [LICENSE](LICENSE) tartalmazza. Az OpenCV arcmodell eredeti licencszövege az XML fejlécében található.
