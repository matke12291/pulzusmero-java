package hu.prog2.pulzus.szamitas;

import hu.prog2.pulzus.modell.MeresiAblak;

public final class PulzusSzamitas {
    static final double EPSZILON = 0.00000001;

    private PulzusSzamitas() {}

    static double[][] normalizal(double[][] rgb) {
        double[][] normal = new double[3][rgb[0].length];
        for (int csatorna = 0; csatorna < 3; csatorna++) {
            double atlag = atlag(rgb[csatorna]);
            if (atlag > EPSZILON) {
                for (int i = 0; i < rgb[csatorna].length; i++) {
                    normal[csatorna][i] = rgb[csatorna][i] / atlag - 1;
                }
            }
        }
        return normal;
    }

    // Egyszerű frekvenciakeresés: kipróbáljuk a 45 és 180 közötti egész BPM-eket.
    public static double bpm(double[] jel) {
        if (jel.length < 2 || szoras(jel) < EPSZILON) {
            return Double.NaN;
        }
        double[] sulyozott = new double[jel.length];
        double kozep = atlag(jel);
        for (int i = 0; i < jel.length; i++) {
            double suly = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / (jel.length - 1));
            sulyozott[i] = (jel[i] - kozep) * suly;
        }
        double legjobbBpm = Double.NaN;
        double legnagyobbEro = 0;
        for (int pulzus = 45; pulzus <= 180; pulzus++) {
            double frekvencia = pulzus / 60.0;
            double szinuszOsszeg = 0;
            double koszinuszOsszeg = 0;
            for (int i = 0; i < sulyozott.length; i++) {
                double ido = (double) i / MeresiAblak.MINTA_MASODPERC;
                double szog = 2 * Math.PI * frekvencia * ido;
                szinuszOsszeg += sulyozott[i] * Math.sin(szog);
                koszinuszOsszeg += sulyozott[i] * Math.cos(szog);
            }
            double ero = szinuszOsszeg * szinuszOsszeg + koszinuszOsszeg * koszinuszOsszeg;
            if (ero > legnagyobbEro) {
                legnagyobbEro = ero;
                legjobbBpm = pulzus;
            }
        }
        return legjobbBpm;
    }

    private static double atlag(double[] adatok) {
        double osszeg = 0;
        for (int i = 0; i < adatok.length; i++) {
            osszeg += adatok[i];
        }
        return osszeg / adatok.length;
    }

    static double szoras(double[] adatok) {
        double kozep = atlag(adatok);
        double negyzetOsszeg = 0;
        for (int i = 0; i < adatok.length; i++) {
            double elteres = adatok[i] - kozep;
            negyzetOsszeg += elteres * elteres;
        }
        return Math.sqrt(negyzetOsszeg / adatok.length);
    }
}
