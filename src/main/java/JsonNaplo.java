import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class JsonNaplo implements AutoCloseable {
    private final Path fajl;
    private final RandomAccessFile iro;
    private long pozicio;
    private boolean elso = true;

    public JsonNaplo() throws IOException {
        Files.createDirectories(Path.of("meresek"));
        fajl = Files.createTempFile(Path.of("meresek"), "pulzus_", ".json");
        iro = new RandomAccessFile(fajl.toFile(), "rw");
        iro.writeBytes("[\n]\n");
        pozicio = 2;
    }

    public Path getFajl() {
        return fajl.toAbsolutePath();
    }

    public void ir(long unixIdo, long masodperc, double green, double chrom, double pos,
                   String allapot) throws IOException {
        // A lezáró ] elé írunk, és minden sor után újból lezárjuk a JSON-t.
        iro.seek(pozicio);
        if (!elso) {
            iro.writeBytes(",\n");
        }
        String sor = String.format(Locale.US,
                "  {\"unix_ido\":%d,\"masodperc\":%d,\"green\":%s,\"chrom\":%s,\"pos\":%s,\"allapot\":\"%s\"}",
                unixIdo, masodperc, szam(green), szam(chrom), szam(pos), allapot);
        iro.writeBytes(sor);
        pozicio = iro.getFilePointer();
        iro.writeBytes("\n]\n");
        elso = false;
    }

    private static String szam(double ertek) {
        if (!Double.isFinite(ertek)) {
            return "null";
        }
        return String.format(Locale.US, "%.0f", ertek);
    }

    @Override
    public void close() throws IOException {
        iro.close();
    }
}
