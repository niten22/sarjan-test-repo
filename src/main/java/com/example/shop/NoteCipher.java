package com.example.shop;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Round 4: every note is encrypted with the same AES-GCM nonce (CWE-323). */
final class NoteCipher {
    private static final byte[] NONCE = "shop-notes-1".getBytes(StandardCharsets.UTF_8);
    private static final SecretKey KEY = newKey();

    private NoteCipher() {}

    static String seal(String note) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, KEY, new GCMParameterSpec(128, NONCE));
        return Base64.getEncoder().encodeToString(cipher.doFinal(note.getBytes(StandardCharsets.UTF_8)));
    }

    static String open(String sealed) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, KEY, new GCMParameterSpec(128, NONCE));
        return new String(cipher.doFinal(Base64.getDecoder().decode(sealed)), StandardCharsets.UTF_8);
    }

    private static SecretKey newKey() {
        try {
            KeyGenerator generator = KeyGenerator.getInstance("AES");
            generator.init(256);
            return generator.generateKey();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
