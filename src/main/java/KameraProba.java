import nu.pattern.OpenCV;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.highgui.HighGui;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;

import java.awt.Window;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public class KameraProba {
    private static final int KAMERA_INDEX = 0;
    private static final boolean KAMERA_ABLAK = true;

    public static void main(String[] args) {
        OpenCV.loadLocally();
        Path modell = Path.of("modellek", "haarcascade_frontalface_default.xml");
        CascadeClassifier arcKereso = new CascadeClassifier(modell.toString());
        if (arcKereso.empty()) {
            System.err.println("Az arcmodell nem tölthető be: " + modell.toAbsolutePath());
            return;
        }

        VideoCapture kamera = new VideoCapture(KAMERA_INDEX);
        Mat kep = new Mat();
        MeresiAblak ablak = new MeresiAblak();
        Rect homlok = null;
        long kezdet = System.nanoTime();
        double utolsoArcIdo = -1;
        long utolsoMasodperc = -1;

        try (JsonNaplo naplo = new JsonNaplo()) {
            if (!kamera.isOpened()) {
                System.err.println("A kamera nem nyílt meg. Ellenőrizd a kameraengedélyt és a kamera indexét.");
                return;
            }
            System.out.println("Pulzusbecslés: GREEN, CHROM, POS. Az első eredményhez 15 másodperc adat kell.");
            System.out.println("Leállítás: Enter a konzolban, vagy ESC a kameraablakban.");
            System.out.println("JSON-fájl: " + naplo.getFajl());

            while (kamera.read(kep) && !kep.empty()) {
                double ido = (System.nanoTime() - kezdet) / 1_000_000_000.0;
                Rect talalat = homlokKeresese(kep, arcKereso);
                if (talalat != null) {
                    homlok = talalat;
                    utolsoArcIdo = ido;
                } else if (ido - utolsoArcIdo > 0.5) {
                    homlok = null;
                }

                // Rövid felismerési kimaradásnál legfeljebb 0,5 s-ig használjuk a régi területet.
                if (homlok != null) {
                    Mat reszlet = kep.submat(homlok);
                    try {
                        Scalar szin = Core.mean(reszlet);
                        ablak.hozzaad(ido, szin.val[2], szin.val[1], szin.val[0]);
                    } finally {
                        reszlet.release();
                    }
                } else {
                    ablak.torol();
                }

                long masodperc = (long) ido;
                if (masodperc != utolsoMasodperc) {
                    utolsoMasodperc = masodperc;
                    double green = Double.NaN;
                    double chrom = Double.NaN;
                    double pos = Double.NaN;
                    String allapot = "gyujtes";
                    if (homlok == null) {
                        allapot = "nincs_arc";
                    } else if (ablak.kesz()) {
                        double[][] rgb = ablak.egyenletesMintak();
                        green = PulzusSzamitas.bpm(PulzusSzamitas.green(rgb));
                        chrom = PulzusSzamitas.bpm(PulzusSzamitas.chrom(rgb));
                        pos = PulzusSzamitas.bpm(PulzusSzamitas.pos(rgb));
                        allapot = "becsles";
                    }
                    System.out.printf(Locale.US, "%d s | GREEN=%s CHROM=%s POS=%s BPM | %s%n",
                            masodperc, ertekSzoveg(green), ertekSzoveg(chrom), ertekSzoveg(pos), allapot);
                    naplo.ir(System.currentTimeMillis() / 1000L, masodperc, green, chrom, pos, allapot);
                }

                // A rajzolás az RGB-átlag számítása után történik.
                if (KAMERA_ABLAK) {
                    if (homlok != null) {
                        Imgproc.rectangle(kep, homlok, new Scalar(0, 255, 0), 2);
                    }
                    HighGui.imshow("Kamera - homlokterulet (ESC: kilepes)", kep);
                    if (HighGui.waitKey(1) == 27 || HighGui.n_closed_windows > 0) {
                        break;
                    }
                }
                if (System.in.available() > 0) {
                    System.in.read();
                    break;
                }
            }
            System.out.println("A mérés befejeződött.");
        } catch (IOException hiba) {
            System.err.println("Fájl- vagy bemeneti hiba: " + hiba.getMessage());
        } finally {
            kep.release();
            kamera.release();
            if (KAMERA_ABLAK) {
                for (Window kameraAblak : Window.getWindows()) {
                    kameraAblak.dispose();
                }
                HighGui.destroyAllWindows();
            }
        }
    }

    private static Rect homlokKeresese(Mat kep, CascadeClassifier arcKereso) {
        Mat szurke = new Mat();
        MatOfRect talalatok = new MatOfRect();
        try {
            Imgproc.cvtColor(kep, szurke, Imgproc.COLOR_BGR2GRAY);
            arcKereso.detectMultiScale(szurke, talalatok);
            Rect[] arcok = talalatok.toArray();
            if (arcok.length != 1) {
                return null;
            }
            Rect arc = arcok[0];
            return new Rect(arc.x + arc.width / 4, arc.y + arc.height / 8,
                    Math.max(1, arc.width / 2), Math.max(1, arc.height / 8));
        } finally {
            talalatok.release();
            szurke.release();
        }
    }

    private static String ertekSzoveg(double ertek) {
        if (!Double.isFinite(ertek)) {
            return "--";
        }
        return String.format(Locale.US, "%.0f", ertek);
    }
}
