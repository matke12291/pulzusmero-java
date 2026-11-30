package hu.prog2.pulzus.tarolas;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import hu.prog2.pulzus.modell.HibasMeresException;
import hu.prog2.pulzus.modell.MeresiEredmeny;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class JsonNaplo implements AutoCloseable {
    private static final Gson JSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .setStrictness(Strictness.STRICT)
            .serializeNulls()
            .create();

    private final Path fajl;
    private final RandomAccessFile iro;
    private long tombVege = 2; // A "[\n" utáni hely, ide kerül a következő elem.

    public JsonNaplo(Path mappa) throws IOException {
        Files.createDirectories(mappa);
        fajl = Files.createTempFile(mappa, "pulzus_", ".json");
        Files.writeString(fajl, "[\n]\n");
        iro = new RandomAccessFile(fajl.toFile(), "rw");
    }

    public Path getFajl() {
        return fajl.toAbsolutePath();
    }

    public void ir(MeresiEredmeny eredmeny) throws IOException {
        if (eredmeny == null) {
            throw new HibasMeresException("Üres mérési bejegyzés nem menthető.");
        }
        String elvalaszto = tombVege == 2 ? "" : ",\n";
        String sor = elvalaszto + JSON.toJson(eredmeny);
        iro.seek(tombVege);
        try {
            // A számok, a mezőnevek és az állapotkódok csak ASCII jeleket tartalmaznak.
            iro.writeBytes(sor + "\n]\n");
            tombVege = iro.getFilePointer() - 3;
        } catch (IOException hiba) {
            // Ha csak a sor eleje került ki, állítsuk vissza az előző lezárt tömböt.
            iro.seek(tombVege);
            iro.writeBytes("\n]\n");
            iro.setLength(iro.getFilePointer());
            throw hiba;
        }
    }

    public static List<MeresiEredmeny> beolvas(Path fajl) throws IOException {
        try (Reader olvaso = Files.newBufferedReader(fajl)) {
            JsonArray tomb = JSON.fromJson(olvaso, JsonArray.class);
            if (tomb == null) {
                throw new HibasMeresException("A naplóból hiányzik a JSON-tömb.");
            }
            List<MeresiEredmeny> sorok = new ArrayList<>();
            for (JsonElement elem : tomb) {
                try {
                    sorok.add(bejegyzes(elem));
                } catch (IllegalArgumentException | ArithmeticException | IllegalStateException hiba) {
                    throw new HibasMeresException("Hibás naplóbejegyzés (" + (sorok.size() + 1)
                            + "): " + hiba.getMessage());
                }
            }
            sorok.sort(Comparator.comparingLong(MeresiEredmeny::masodperc));
            return sorok;
        } catch (JsonParseException hiba) {
            throw new HibasMeresException("Érvénytelen JSON-napló: " + hiba.getMessage());
        }
    }

    private static MeresiEredmeny bejegyzes(JsonElement elem) {
        JsonObject sor = elem.getAsJsonObject();
        JsonElement allapot = mezo(sor, "allapot");
        if (!allapot.isJsonPrimitive() || !allapot.getAsJsonPrimitive().isString()) {
            throw new HibasMeresException("Az állapotnak szövegnek kell lennie.");
        }
        return new MeresiEredmeny(egesz(sor, "unix_ido"), egesz(sor, "masodperc"),
                bpm(sor, "green"), bpm(sor, "chrom"), bpm(sor, "pos"), allapot.getAsString());
    }

    private static JsonElement mezo(JsonObject sor, String nev) {
        if (!sor.has(nev)) {
            throw new HibasMeresException("Hiányzó mező: " + nev);
        }
        return sor.get(nev);
    }

    private static long egesz(JsonObject sor, String nev) {
        JsonElement ertek = mezo(sor, nev);
        if (!ertek.isJsonPrimitive() || !ertek.getAsJsonPrimitive().isNumber()) {
            throw new HibasMeresException("Egész szám szükséges: " + nev);
        }
        return ertek.getAsBigDecimal().longValueExact();
    }

    private static Integer bpm(JsonObject sor, String nev) {
        if (mezo(sor, nev).isJsonNull()) {
            return null;
        }
        return Math.toIntExact(egesz(sor, nev));
    }

    @Override
    public void close() throws IOException {
        iro.close();
    }
}
