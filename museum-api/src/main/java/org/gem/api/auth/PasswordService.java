package org.gem.api.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Service
public class PasswordService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public String encode(String rawPassword) { return encoder.encode(rawPassword); }

    public boolean needsUpgrade(String storedHash) {
        return storedHash == null || !(storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$") || storedHash.startsWith("$2y$"));
    }

    public boolean matchesAndShouldUpgrade(String rawPassword, String storedHash) {
        if (storedHash == null) return false;
        if (storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$") || storedHash.startsWith("$2y$")) {
            return encoder.matches(rawPassword, storedHash);
        }
        if (storedHash.matches("[0-9a-fA-F]{64}")) {
            return MessageDigest.isEqual(legacySha256(rawPassword).getBytes(StandardCharsets.US_ASCII),
                    storedHash.toLowerCase().getBytes(StandardCharsets.US_ASCII));
        }
        if (!storedHash.startsWith("pbkdf2$")) return false;
        String[] pieces = storedHash.split("\\$", 4);
        if (pieces.length != 4) return false;
        try {
            int iterations = Integer.parseInt(pieces[1]);
            if (iterations < 100_000 || iterations > 2_000_000) return false;
            byte[] salt = Base64.getDecoder().decode(pieces[2]);
            byte[] expected = Base64.getDecoder().decode(pieces[3]);
            if (salt.length < 8 || expected.length < 16 || expected.length > 64) return false;
            PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, iterations, expected.length * 8);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception ex) {
            return false;
        }
    }

    private String legacySha256(String password) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(bytes.length * 2);
            for (byte value : bytes) result.append(String.format("%02x", value));
            return result.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
