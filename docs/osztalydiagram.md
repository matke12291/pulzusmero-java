# UML-osztálydiagram

## Egy mérés adatai

![A kamera, a mérési ablak, a becslő, a napló és a konzol osztálykapcsolatai](uml/meres.svg)

Egy ablakhoz nulla vagy több minta tartozik. A program minden feldolgozott másodperchez egy eredményt készít, amelyet a konzol és a napló is megkap. Az élő mérés és a visszaolvasás közös belépési pontja a `KameraProba`.

[Ábra külön megnyitása](uml/meres.svg) · [Szerkeszthető Graphviz-forrás](uml/meres.dot)

## Az algoritmusok és a saját kivétel

![A Strategy interfész, a három konkrét stratégia és a kivétel öröklése](uml/strategia.svg)

A `PulzusBecslo` három stratégiát tart. Mindegyikhez ugyanazt az `algoritmus.jel(rgb)` hívást használja. A `PulzusSzamitas.bpm` az elkészült egycsatornás jelet kapja. A modell és a naplóolvasó a saját `HibasMeresException` típussal jelzi a mérési szabály megsértését.

[Ábra külön megnyitása](uml/strategia.svg) · [Szerkeszthető Graphviz-forrás](uml/strategia.dot)

A **+** nyilvános, a **−** privát, a **~** csomagon belül elérhető tagot jelöl. A kitöltött rombusz a tulajdonos oldalán áll. A szaggatott nyíl használatot, az üres háromszög szaggatott vonallal interfészmegvalósítást, folytonos vonallal öröklést mutat. Az ábrákon a védéshez lényeges tagok és kapcsolatok szerepelnek.
