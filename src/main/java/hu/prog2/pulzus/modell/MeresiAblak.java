package hu.prog2.pulzus.modell;

import java.util.ArrayList;

public class MeresiAblak {
    public static final int ABLAK_MASODPERC = 15;
    public static final int MINTA_MASODPERC = 30;
    private final ArrayList<SzinMinta> mintak = new ArrayList<>();

    public void hozzaad(double ido, double r, double g, double b) {
        SzinMinta uj = new SzinMinta(ido, r, g, b);
        if (!mintak.isEmpty() && ido <= mintak.get(mintak.size() - 1).ido()) {
            throw new HibasMeresException("Az egymást követő minták idejének növekednie kell.");
        }
        if (!mintak.isEmpty() && ido - mintak.get(mintak.size() - 1).ido() > 0.5) {
            torol();
        }
        mintak.add(uj);
        // Egy, az ablak kezdete előtti mintát is megtartunk az interpolációhoz.
        while (mintak.size() > 2 && mintak.get(1).ido() <= ido - ABLAK_MASODPERC) {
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
        double eltelt = mintak.get(mintak.size() - 1).ido() - mintak.get(0).ido();
        return eltelt >= ABLAK_MASODPERC;
    }

    public double[][] egyenletesMintak() {
        if (!kesz()) {
            throw new HibasMeresException("A számításhoz még nincs teljes mérési ablak.");
        }
        int darab = ABLAK_MASODPERC * MINTA_MASODPERC + 1;
        double[][] rgb = new double[3][darab];
        double vege = mintak.get(mintak.size() - 1).ido();
        double eleje = vege - ABLAK_MASODPERC;
        int bal = 0;
        for (int i = 0; i < darab; i++) {
            double celIdo = eleje + (double) i / MINTA_MASODPERC;
            while (bal + 1 < mintak.size() - 1 && mintak.get(bal + 1).ido() < celIdo) {
                bal++;
            }
            SzinMinta elotte = mintak.get(bal);
            SzinMinta utana = mintak.get(bal + 1);
            double arany = (celIdo - elotte.ido()) / (utana.ido() - elotte.ido());
            rgb[0][i] = koztesErtek(elotte.r(), utana.r(), arany);
            rgb[1][i] = koztesErtek(elotte.g(), utana.g(), arany);
            rgb[2][i] = koztesErtek(elotte.b(), utana.b(), arany);
        }
        return rgb;
    }

    private static double koztesErtek(double elotte, double utana, double arany) {
        return elotte + arany * (utana - elotte);
    }
}
