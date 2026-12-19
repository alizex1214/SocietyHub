package com.example.societyhub.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/** Demo-grade password hashing (salted SHA-256). Use bcrypt/Argon2 server-side in production. */
public final class HashUtil {
    private HashUtil() {}

    public static String hashPassword(String email, String password) {
        return sha256(email.toLowerCase(Locale.ROOT) + ":" + password);
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
