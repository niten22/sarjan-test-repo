package com.example.shop;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

final class NetworkTools {
    private NetworkTools() {}

    static String ping(String host) throws IOException {
        Runtime runtime = Runtime.getRuntime();
        Process process = runtime.exec(new String[] {"ping", "-c", "1", commandArgument(host)});
        return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static String commandArgument(String value) {
        if (value.startsWith("-")) {
            throw new IllegalArgumentException("The value must not start with a dash");
        }
        return value;
    }
}
