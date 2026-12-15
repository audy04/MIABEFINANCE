package com.memoire.miabefinance.security;

import java.security.SecureRandom;

/**
 * Génère des clés aléatoires (activation, réinitialisation du mot de passe, mot de passe temporaire).
 */
public final class RandomUtil {

    private static final int DEF_COUNT = 20;
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private RandomUtil() {}

    public static String generateRandomAlphanumericString() {
        StringBuilder sb = new StringBuilder(DEF_COUNT);
        for (int i = 0; i < DEF_COUNT; i++) {
            sb.append(ALPHANUMERIC.charAt(SECURE_RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }

    public static String generatePassword() {
        return generateRandomAlphanumericString();
    }

    public static String generateActivationKey() {
        return generateRandomAlphanumericString();
    }

    public static String generateResetKey() {
        return generateRandomAlphanumericString();
    }
}
