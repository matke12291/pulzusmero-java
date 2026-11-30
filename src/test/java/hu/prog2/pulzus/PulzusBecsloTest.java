package hu.prog2.pulzus;

import hu.prog2.pulzus.modell.HibasMeresException;
import hu.prog2.pulzus.modell.MeresiAblak;
import hu.prog2.pulzus.modell.MeresiEredmeny;
import hu.prog2.pulzus.szamitas.PulzusBecslo;
import org.junit.Test;

import static org.junit.Assert.*;

public class PulzusBecsloTest {
    private final MeresiAblak ablak = new MeresiAblak();
    private final PulzusBecslo becslo = new PulzusBecslo();

    @Test
    public void kezdetbenGyujtEsArcNelkulNincsBecsles() {
        assertEquals(new MeresiEredmeny(100, 0, null, null, null, "gyujtes"),
                becslo.ertekel(ablak, true, 100, 0));
        assertEquals("nincs_arc", becslo.ertekel(ablak, false, 100, 0).allapot());
    }

    @Test
    public void ismertJelMindharomModszerrel72Bpm() {
        for (int i = 0; i <= 450; i++) {
            double ido = i / 30.0;
            double zold = 120 + 4 * Math.sin(2 * Math.PI * 1.2 * ido);
            ablak.hozzaad(ido, 100, zold, 80);
        }
        MeresiEredmeny vart = new MeresiEredmeny(115, 15, 72, 72, 72, "becsles");
        assertEquals(vart, becslo.ertekel(ablak, true, 115, 15));
    }

    @Test
    public void allandoSzinbolNincsPulzusEsAKimaradasUjAblakotKezd() {
        for (int i = 0; i <= 450; i++) {
            ablak.hozzaad(i / 30.0, 100, 100, 100);
        }
        assertEquals(new MeresiEredmeny(115, 15, null, null, null, "becsles"),
                becslo.ertekel(ablak, true, 115, 15));
        ablak.hozzaad(16, 100, 100, 100);
        assertFalse(ablak.kesz());
    }

    @Test
    public void koztesIdopontraIsKiszamoljaASzinatlagot() {
        // Szabálytalan időpontok, lineárisan növekvő vörös csatorna.
        for (int i = 0; i <= 300; i++) {
            double ido = i * 0.05 + (i % 2) * 0.01;
            ablak.hozzaad(ido, 100 + ido, 120, 80);
        }
        double[][] rgb = ablak.egyenletesMintak();
        assertEquals(451, rgb[0].length);
        assertEquals(100 + 1.0 / 30, rgb[0][1], 0.000001);
        assertEquals(115, rgb[0][450], 0.000001);
    }

    @Test
    public void hibasMintatVagyHianyosAblakotElutasit() {
        ablak.hozzaad(1, 100, 120, 80);
        assertThrows(HibasMeresException.class, () -> ablak.hozzaad(1, 100, 120, 80));
        assertThrows(HibasMeresException.class, () -> ablak.hozzaad(2, 256, 120, 80));
        assertThrows(HibasMeresException.class, ablak::egyenletesMintak);
    }
}
