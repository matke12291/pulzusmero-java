package hu.prog2.pulzus.modell;

/** Egy képkocka időpontja és a homlok három színátlaga. */
public record SzinMinta(double ido, double r, double g, double b) {
    public SzinMinta {
        if (!Double.isFinite(ido) || ido < 0) {
            throw new HibasMeresException("A minta ideje csak véges, nemnegatív szám lehet.");
        }
        if (!helyesSzin(r) || !helyesSzin(g) || !helyesSzin(b)) {
            throw new HibasMeresException("Az RGB-átlagnak 0 és 255 közé kell esnie.");
        }
    }

    private static boolean helyesSzin(double ertek) {
        return ertek >= 0 && ertek <= 255;
    }
}
