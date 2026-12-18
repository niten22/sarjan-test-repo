package com.example.shop;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;

final class Tokens {
    private Tokens() {}

    static String fingerprint(String value) throws GeneralSecurityException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
    }

    static Object decodeSession(String value) throws IOException, ClassNotFoundException {
        byte[] bytes = Base64.getDecoder().decode(value);
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            in.setObjectInputFilter(java.io.ObjectInputFilter.Config.createFilter(
                    "maxdepth=20;maxrefs=10000;maxbytes=1000000;java.lang.*;java.util.*;java.time.*;java.math.*;com.example.shop.**;!*"));
            return in.readObject();
        }
    }
}
