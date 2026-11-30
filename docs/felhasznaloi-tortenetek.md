# Felhasználói történetek

A helyi feladatlista az elkészült funkciókat és a bemutatón ellenőrizhető feltételeket rögzíti.

| Történet | Elfogadási feltétel | Ellenőrzés |
|---|---|---|
| Felhasználóként szeretném látni, hol mér a kamera, hogy be tudjam állítani az arcomat. | Egy követhető arcnál zöld téglalap jelenik meg a homlokon. Az arc elvesztésekor a türelmi idő után `nincs_arc` jelenik meg. | Élő bemutató előnézettel. |
| Szeretném összevetni a három módszer eredményét ugyanarra az időszakra. | Teljes, 15 másodperces ablaknál egy konzolsor tartalmazza a GREEN, CHROM és POS értékét vagy a hiányzó jelölést. | A `PulzusBecsloTest` ismert 72 BPM-es és állandó jelet is használ. |
| Szeretném később újra megnyitni a mérés eredményét. | Külön fájl készül. Visszaolvasáskor az értékek és a hiányzó eredmények is megmaradnak, a megjelenítés időrendi. | `JsonNaploTest` és `--visszaolvas docs/pelda.json`. |
| Szeretném megérteni, miért nem nyitható meg egy mentés. | Hibás JSON, hiányzó mező vagy érvénytelen mérési érték esetén a konzolon hibaüzenet jelenik meg. | `JsonNaploTest` hibás bejegyzései és hiányzó fájllal indított visszaolvasás. |
