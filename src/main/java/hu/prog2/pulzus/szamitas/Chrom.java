package hu.prog2.pulzus.szamitas;

public final class Chrom implements PulzusAlgoritmus {
    @Override
    public double[] jel(double[][] rgb) {
        double[][] normal = PulzusSzamitas.normalizal(rgb);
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
        double alfa = PulzusSzamitas.szoras(x) / Math.max(PulzusSzamitas.szoras(y), PulzusSzamitas.EPSZILON);
        double[] jel = new double[darab];
        for (int i = 0; i < darab; i++) {
            jel[i] = x[i] - alfa * y[i];
        }
        return jel;
    }
}
