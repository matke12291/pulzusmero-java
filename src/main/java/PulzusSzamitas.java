public class PulzusSzamitas {
    private static final double EPSZILON = 0.00000001;

    public static double[] green(double[][] rgb) {
        return rgb[1].clone();
    }

    public static double[] chrom(double[][] rgb) {
        double[][] normal = normalizal(rgb);
        int darab = rgb[0].length;
        double[] x = new double[darab];
        double[] y = new double[darab];
        for (int i = 0; i < darab; i++) {
            double r = normal[0][i];
            double g = normal[1][i];
            double b = normal[2][i];
            x[i] = 3 * r - 2 * g;
            y[i] = 1.5 * r + g - 1.5 * b;
        }
        double alfa = szoras(x) / Math.max(szoras(y), EPSZILON);
        double[] jel = new double[darab];
        for (int i = 0; i < darab; i++) {
            jel[i] = x[i] - alfa * y[i];
        }
        return jel;
    }

    public static double[] pos(double[][] rgb) {
        double[][] normal = normalizal(rgb);
        int darab = rgb[0].length;
        double[] x = new double[darab];
        double[] y = new double[darab];
        for (int i = 0; i < darab; i++) {
            double r = normal[0][i];
            double g = normal[1][i];
            double b = normal[2][i];
            x[i] = g - b;
            y[i] = g + b - 2 * r;
        }
        double alfa = szoras(x) / Math.max(szoras(y), EPSZILON);
        double[] jel = new double[darab];
        for (int i = 0; i < darab; i++) {
            jel[i] = x[i] + alfa * y[i];
        }
        return jel;
    }

    private static double[][] normalizal(double[][] rgb) {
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

    private static double szoras(double[] adatok) {
        double kozep = atlag(adatok);
        double negyzetOsszeg = 0;
        for (int i = 0; i < adatok.length; i++) {
            double elteres = adatok[i] - kozep;
            negyzetOsszeg += elteres * elteres;
        }
        return Math.sqrt(negyzetOsszeg / adatok.length);
    }
}
