package hu.prog2.pulzus.felulet;

import hu.prog2.pulzus.modell.MeresiEredmeny;

public final class Konzol {
    private Konzol() {}

    public static void kiir(MeresiEredmeny sor) {
        System.out.printf("%d s | GREEN=%s CHROM=%s POS=%s BPM | %s%n",
                sor.masodperc(), ertek(sor.green()), ertek(sor.chrom()), ertek(sor.pos()), sor.allapot());
    }

    private static String ertek(Integer bpm) {
        return bpm == null ? "--" : bpm.toString();
    }
}
