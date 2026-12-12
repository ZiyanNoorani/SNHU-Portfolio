package com.ziyannoorani.inventoryapp.auth;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Salted password hashing with PBKDF2-HMAC-SHA256.
 *
 * Uses only standard Java crypto classes, so it runs the same on a device and
 * in the JVM unit tests under app/src/test.
 */
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    // Enough work to slow down guessing while keeping login under about half a second on a phone.
    private static final int ITERATIONS = 100_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
        // Static helpers only.
    }

    /** Creates a new random salt for one account. */
    public static byte[] newSalt() {
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        RANDOM.nextBytes(salt);
        return salt;
    }

    /** Hashes a password with the given salt and returns it as Base64 text. */
    public static String hash(char[] password, byte[] salt) {
        return Base64.getEncoder().encodeToString(deriveKey(password, salt));
    }

    /**
     * Checks a login attempt against a stored hash. The comparison takes the
     * same time whether the first byte or the last byte differs, so timing
     * reveals nothing about the stored hash.
     */
    public static boolean matches(char[] password, byte[] salt, String expectedHash) {
        byte[] expected = Base64.getDecoder().decode(expectedHash);
        byte[] actual = deriveKey(password, salt);
        return MessageDigest.isEqual(expected, actual);
    }

    public static String encodeSalt(byte[] salt) {
        return Base64.getEncoder().encodeToString(salt);
    }

    public static byte[] decodeSalt(String encodedSalt) {
        return Base64.getDecoder().decode(encodedSalt);
    }

    private static byte[] deriveKey(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            // Every Android version since 8.0 ships this algorithm, so this should never happen.
            throw new IllegalStateException("PBKDF2 is not available on this device", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Overwrites a password array so the plain text does not linger in memory. */
    public static void wipe(char[] password) {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
