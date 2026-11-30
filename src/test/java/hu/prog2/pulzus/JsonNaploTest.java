package hu.prog2.pulzus;

import hu.prog2.pulzus.modell.HibasMeresException;
import hu.prog2.pulzus.modell.MeresiEredmeny;
import hu.prog2.pulzus.tarolas.JsonNaplo;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class JsonNaploTest {
    @Rule
    public TemporaryFolder mappa = new TemporaryFolder();

    @Test
    public void uresMajdKetSorMentesUtanIdorendbenVisszajon() throws IOException {
        MeresiEredmeny elso = new MeresiEredmeny(100, 0, null, null, null, "gyujtes");
        MeresiEredmeny utolso = new MeresiEredmeny(115, 15, 72, null, 73, "becsles");
        Path fajl;
        try (JsonNaplo naplo = new JsonNaplo(mappa.getRoot().toPath())) {
            fajl = naplo.getFajl();
            assertTrue(JsonNaplo.beolvas(fajl).isEmpty());
            assertThrows(HibasMeresException.class, () -> naplo.ir(null));
            naplo.ir(utolso);
            assertEquals(List.of(utolso), JsonNaplo.beolvas(fajl));
            naplo.ir(elso);
        }
        assertEquals(List.of(elso, utolso), JsonNaplo.beolvas(fajl));
    }

    @Test
    public void regiJsonFormatumotIsOlvas() throws IOException {
        Path fajl = mappa.newFile().toPath();
        Files.writeString(fajl, """
                [{"unix_ido":1795600015,"masodperc":15,"green":72,"chrom":73,"pos":null,"allapot":"becsles"}]
                """);
        assertEquals(List.of(new MeresiEredmeny(1795600015, 15, 72, 73, null, "becsles")),
                JsonNaplo.beolvas(fajl));
    }

    @Test
    public void serultHianyosVagyLehetetlenErtekuNaplotJelez() throws IOException {
        Path fajl = mappa.newFile().toPath();
        for (String hibas : List.of("{", "[null]", "[{}]", """
                [{"unix_ido":10,"masodperc":2,"green":999,"chrom":null,"pos":null,"allapot":"becsles"}]
                """)) {
            Files.writeString(fajl, hibas);
            assertThrows(HibasMeresException.class, () -> JsonNaplo.beolvas(fajl));
        }
    }
}
