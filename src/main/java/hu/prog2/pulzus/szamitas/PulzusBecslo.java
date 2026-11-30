package hu.prog2.pulzus.szamitas;

import hu.prog2.pulzus.modell.MeresiAblak;
import hu.prog2.pulzus.modell.MeresiEredmeny;

public class PulzusBecslo {
    private final PulzusAlgoritmus green = new Green();
    private final PulzusAlgoritmus chrom = new Chrom();
    private final PulzusAlgoritmus pos = new Pos();

    public MeresiEredmeny ertekel(MeresiAblak ablak, boolean vanArc, long unixIdo, long masodperc) {
        if (!vanArc || !ablak.kesz()) {
            String allapot = vanArc ? "gyujtes" : "nincs_arc";
            return new MeresiEredmeny(unixIdo, masodperc, null, null, null, allapot);
        }
        double[][] rgb = ablak.egyenletesMintak();
        return new MeresiEredmeny(unixIdo, masodperc,
                becsul(green, rgb), becsul(chrom, rgb), becsul(pos, rgb), "becsles");
    }

    private Integer becsul(PulzusAlgoritmus algoritmus, double[][] rgb) {
        double[] jel = algoritmus.jel(rgb);
        double bpm = PulzusSzamitas.bpm(jel);
        if (!Double.isFinite(bpm)) {
            return null;
        }
        return (int) bpm;
    }
}
