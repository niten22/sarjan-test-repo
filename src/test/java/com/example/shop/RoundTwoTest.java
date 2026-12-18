package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Behaviour tests for the round 2 code. A fix PR must keep them green. */
class RoundTwoTest {
    @Test
    void addsInvoiceAmounts() throws Exception {
        assertEquals(12.5, InvoiceParser.total("<invoice><amount>10</amount><amount>2.5</amount></invoice>"));
    }

    @Test
    void readsADownload(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("price-list.txt"), "apple 10", StandardCharsets.UTF_8);
        FileDownloads.baseDir = dir.toFile();
        assertEquals("apple 10", FileDownloads.read("price-list.txt"));
    }

    @Test
    void makesLongResetTokens() {
        String token = PasswordReset.newToken("asha");
        assertEquals(true, token.length() >= 16, token);
    }

    @Test
    void bindsAProfile() throws Exception {
        ProfileBinder.Profile profile = ProfileBinder.bind("name:Asha,city:Surat");
        assertEquals("Asha", profile.getName());
        assertEquals("Surat", profile.getCity());
    }

    @Test
    void fetchesALocalFile(@TempDir Path dir) throws Exception {
        File image = dir.resolve("logo.png").toFile();
        Files.write(image.toPath(), new byte[] {1, 2, 3});
        assertEquals(3, ImageProxy.fetch(image.toURI().toString()));
    }
}
