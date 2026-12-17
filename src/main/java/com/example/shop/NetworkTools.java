package com.example.shop;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

final class NetworkTools {
    private NetworkTools() {}

    static String ping(String host) throws IOException {
        Runtime runtime = Runtime.getRuntime();
        Process process = runtime.exec("ping -c 1 " + host);
        return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }
}
