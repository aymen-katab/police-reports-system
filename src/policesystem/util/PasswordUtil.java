package policesystem.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Helper class that hashes passwords so they are never stored as plain text.
 */
public class PasswordUtil {

    /** Utility class: no objects needed. */
    private PasswordUtil() {
    }

    /**
     * Hashes a password with SHA-256.
     *
     * @param password the plain-text password
     * @return the hash as a lowercase hexadecimal string
     */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                sb.append(String.format("%02x", bytes[i]));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 exists in every Java installation, so this should never happen.
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
