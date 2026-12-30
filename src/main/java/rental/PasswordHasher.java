package rental;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2 with a fresh per-account salt. No raw password is persisted. */
final class PasswordHasher {
    private static final int ITERATIONS = 600_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() {}

    static String hash(char[] password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] key = derive(password, salt, ITERATIONS);
        try {
            return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":" +
                    Base64.getEncoder().encodeToString(key);
        } finally { Arrays.fill(key, (byte) 0); }
    }

    static boolean validRecord(String stored) {
        try {
            String[] fields = stored.split(":", -1);
            return fields.length == 3 && Integer.parseInt(fields[0]) == ITERATIONS
                    && Base64.getDecoder().decode(fields[1]).length == 16
                    && Base64.getDecoder().decode(fields[2]).length == KEY_BITS / 8;
        } catch (IllegalArgumentException ex) { return false; }
    }

    static boolean verify(char[] password, String stored) {
        if (stored == null || !validRecord(stored)) return false;
        String[] parts = stored.split(":", -1);
        byte[] expected = Base64.getDecoder().decode(parts[2]);
        byte[] actual = derive(password, Base64.getDecoder().decode(parts[1]), ITERATIONS);
        try { return MessageDigest.isEqual(expected, actual); }
        finally { Arrays.fill(expected, (byte) 0); Arrays.fill(actual, (byte) 0); }
    }

    private static byte[] derive(char[] password, byte[] salt, int rounds) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, rounds, KEY_BITS);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException("Password hashing unavailable.", e); }
        finally { spec.clearPassword(); }
    }
}
