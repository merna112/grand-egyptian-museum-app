package org.gem.api.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/** Small HMAC-signed bearer token service using only the JDK. */
@Service
public class TokenService {
    public static final long LIFETIME_SECONDS = 43_200;
    private final byte[] secret;
    private final ObjectMapper json = new ObjectMapper();

    public TokenService(@Value("${gem.security.token-secret}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) throw new IllegalArgumentException("GEM_TOKEN_SECRET must contain at least 32 UTF-8 bytes");
    }

    public String issue(String username) {
        long issuedAt = Instant.now().getEpochSecond();
        try {
            String header = encode(json.writeValueAsBytes(java.util.Map.of("alg", "HS256", "typ", "JWT")));
            String payload = encode(json.writeValueAsBytes(java.util.Map.of(
                    "sub", username, "iat", issuedAt, "exp", issuedAt + LIFETIME_SECONDS, "iss", "gem-museum-api")));
            String unsigned = header + "." + payload;
            return unsigned + "." + encode(sign(unsigned));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to create access token", ex);
        }
    }

    public Optional<String> verify(String token) {
        if (token == null || token.length() > 4096) return Optional.empty();
        String[] parts = token.split("\\.", 3);
        if (parts.length != 3) return Optional.empty();
        String unsigned = parts[0] + "." + parts[1];
        try {
            byte[] provided = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(sign(unsigned), provided)) return Optional.empty();
            var header = json.readTree(Base64.getUrlDecoder().decode(parts[0]));
            if (!"HS256".equals(header.path("alg").asText()) || !"JWT".equals(header.path("typ").asText())) return Optional.empty();
            var payload = json.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (!"gem-museum-api".equals(payload.path("iss").asText())) return Optional.empty();
            long expiresAt = payload.path("exp").asLong(0);
            if (expiresAt < Instant.now().getEpochSecond()) return Optional.empty();
            String username = payload.path("sub").asText();
            return username.isBlank() ? Optional.empty() : Optional.of(username);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String encode(byte[] value) { return Base64.getUrlEncoder().withoutPadding().encodeToString(value); }

    private byte[] sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC-SHA-256 is unavailable", ex);
        }
    }
}
