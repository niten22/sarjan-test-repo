package com.example.shop;

import java.util.Random;

/** Round 2: predictable random numbers for a security token (CWE-330). */
final class PasswordReset {
    private static final Random RANDOM = new Random();

    private PasswordReset() {}

    static String newToken(String user) {
        return Long.toHexString(RANDOM.nextLong()) + Long.toHexString(RANDOM.nextLong());
    }
}
