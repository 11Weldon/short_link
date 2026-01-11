package ru.nzhiltsov.shortener.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

public class HashGenerator {

    public static String generate(
            String originalUrl,
            UUID userId,
            int length
    ) {
        try {
            String input = originalUrl + userId + System.nanoTime();

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());

            String encoded = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(hash);

            return encoded.substring(0, length);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hash generation failed", e);
        }
    }
}
