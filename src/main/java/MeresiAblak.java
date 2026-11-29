import java.util.ArrayList;

public class MeresiAblak {
    public static final int ABLAK_MASODPERC = 15;
    public static final int MINTA_MASODPERC = 30;
    private final ArrayList<double[]> mintak = new ArrayList<>();

    public void hozzaad(double ido, double r, double g, double b) {
        // Egy minta négy számból áll: idő, vörös, zöld, kék.
        if (!mintak.isEmpty() && ido - mintak.get(mintak.size() - 1)[0] > 0.5) {
            torol();
        }
        mintak.add(new double[]{ido, r, g, b});
        // Egy, az ablak kezdete előtti mintát is megtartunk az interpolációhoz.
        while (mintak.size() > 2 && mintak.get(1)[0] <= ido - ABLAK_MASODPERC) {
            mintak.remove(0);
        }
    }

    public void torol() {
        mintak.clear();
    }

    public boolean kesz() {
        if (mintak.size() < ABLAK_MASODPERC * 10 + 1) {
            return false;
        }
        double eltelt = mintak.get(mintak.size() - 1)[0] - mintak.get(0)[0];
        return eltelt >= ABLAK_MASODPERC;
    }

    public double[][] egyenletesMintak() {
        int darab = ABLAK_MASODPERC * MINTA_MASODPERC + 1;
        double[][] rgb = new double[3][darab];
        double vege = mintak.get(mintak.size() - 1)[0];
        double eleje = vege - ABLAK_MASODPERC;
        int bal = 0;
        for (int i = 0; i < darab; i++) {
            double celIdo = eleje + (double) i / MINTA_MASODPERC;
            while (bal + 1 < mintak.size() - 1 && mintak.get(bal + 1)[0] < celIdo) {
                bal++;
            }
            double[] elotte = mintak.get(bal);
            double[] utana = mintak.get(bal + 1);
            double arany = (celIdo - elotte[0]) / (utana[0] - elotte[0]);
            for (int csatorna = 0; csatorna < 3; csatorna++) {
                rgb[csatorna][i] = elotte[csatorna + 1]
                        + arany * (utana[csatorna + 1] - elotte[csatorna + 1]);
            }
        }
        return rgb;
    }
}
