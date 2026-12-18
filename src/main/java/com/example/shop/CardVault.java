package com.example.shop;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** Round 3: card numbers are stored with DES in ECB mode (CWE-327). */
final class CardVault {
    private static final SecretKey KEY = newKey();

    private CardVault() {}

    static String seal(String cardNumber) throws Exception {
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, KEY);
        return Base64.getEncoder().encodeToString(cipher.doFinal(cardNumber.getBytes(StandardCharsets.UTF_8)));
    }

    static String open(String sealed) throws Exception {
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, KEY);
        return new String(cipher.doFinal(Base64.getDecoder().decode(sealed)), StandardCharsets.UTF_8);
    }

    private static SecretKey newKey() {
        try {
            return KeyGenerator.getInstance("DES").generateKey();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
