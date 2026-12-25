package org.gem.api.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() { }

    public record RegisterRequest(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9_.-]{3,50}") String username,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank @Size(max = 50) String nationality,
            @NotBlank @Pattern(regexp = "Male|Female") String gender) { }

    public record LoginRequest(
            @NotBlank @Size(max = 50) String username,
            @NotBlank @Size(max = 100) String password) { }

    public record AuthResponse(String token, String tokenType, long expiresInSeconds,
                               String username, String nationality, String gender) { }
}
