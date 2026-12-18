package com.example.shop;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Round 2: path traversal (CWE-22). */
final class FileDownloads {
    static File baseDir = new File("downloads");

    private FileDownloads() {}

    static String read(String name) throws IOException {
        return Files.readString(new File(baseDir, name).toPath(), StandardCharsets.UTF_8);
    }
}
