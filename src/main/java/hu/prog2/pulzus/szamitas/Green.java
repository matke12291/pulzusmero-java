package hu.prog2.pulzus.szamitas;

public final class Green implements PulzusAlgoritmus {
    @Override
    public double[] jel(double[][] rgb) {
        return rgb[1].clone();
    }
}
