import hu.prog2.pulzus.felulet.KamerasMeres;
import hu.prog2.pulzus.felulet.Konzol;
import hu.prog2.pulzus.modell.MeresiEredmeny;
import hu.prog2.pulzus.tarolas.JsonNaplo;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class KameraProba {
    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                KamerasMeres.indit(true);
            } else if (args.length == 1 && args[0].equals("--konzol")) {
                KamerasMeres.indit(false);
            } else if (args.length == 2 && args[0].equals("--visszaolvas")) {
                List<MeresiEredmeny> sorok = JsonNaplo.beolvas(Path.of(args[1]));
                for (MeresiEredmeny sor : sorok) {
                    Konzol.kiir(sor);
                }
                System.out.println("Beolvasott bejegyzések: " + sorok.size());
            } else if (args.length == 1 && args[0].equals("--segitseg")) {
                hasznalat();
            } else {
                hasznalat();
                System.exit(2);
            }
        } catch (IOException | IllegalArgumentException hiba) {
            System.err.println("Hiba: " + hiba.getMessage());
            System.exit(1);
        } catch (UnsatisfiedLinkError hiba) {
            System.err.println("Az OpenCV natív könyvtára nem tölthető be: " + hiba.getMessage());
            System.exit(1);
        }
    }

    private static void hasznalat() {
        System.out.println("KameraProba                       - élő mérés előnézettel");
        System.out.println("KameraProba --konzol              - élő mérés előnézet nélkül");
        System.out.println("KameraProba --visszaolvas <fájl>  - mentett mérés időrendben");
    }
}
