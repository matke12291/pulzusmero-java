package hu.prog2.pulzus.modell;

/** Egy másodperc eredménye. A null BPM azt jelzi, hogy nincs becslés. */
public record MeresiEredmeny(long unixIdo, long masodperc, Integer green, Integer chrom,
                           Integer pos, String allapot) {
    public MeresiEredmeny {
        if (unixIdo < 0 || masodperc < 0) {
            throw new HibasMeresException("A mérés időadata nem lehet negatív.");
        }
        if (!"gyujtes".equals(allapot) && !"nincs_arc".equals(allapot) && !"becsles".equals(allapot)) {
            throw new HibasMeresException("Ismeretlen mérési állapot: " + allapot);
        }
        ellenorizBpm(green);
        ellenorizBpm(chrom);
        ellenorizBpm(pos);
        if (!"becsles".equals(allapot) && (green != null || chrom != null || pos != null)) {
            throw new HibasMeresException("Csak becsléshez tartozhat BPM.");
        }
    }

    private static void ellenorizBpm(Integer bpm) {
        if (bpm != null && (bpm < 45 || bpm > 180)) {
            throw new HibasMeresException("A becsült pulzusnak 45 és 180 BPM közé kell esnie.");
        }
    }
}
