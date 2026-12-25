package org.gem.api.auth;

import org.gem.api.auth.AuthDtos.AuthResponse;
import org.gem.api.auth.AuthDtos.LoginRequest;
import org.gem.api.auth.AuthDtos.RegisterRequest;
import org.gem.api.user.VisitorUser;
import org.gem.api.user.VisitorUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final VisitorUserRepository users;
    private final PasswordService passwords;
    private final TokenService tokens;

    public AuthService(VisitorUserRepository users, PasswordService passwords, TokenService tokens) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
    }

    @Transactional
    public void register(RegisterRequest request) {
        String username = request.username().trim();
        if (users.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That username is already registered.");
        }
        VisitorUser user = new VisitorUser(username, passwords.encode(request.password()),
                request.nationality().trim(), request.gender());
        users.save(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        VisitorUser user = users.findByUsername(request.username().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password."));
        String oldHash = user.getPasswordHash();
        if (!passwords.matchesAndShouldUpgrade(request.password(), oldHash)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }
        if (passwords.needsUpgrade(oldHash)) user.setPasswordHash(passwords.encode(request.password()));
        return new AuthResponse(tokens.issue(user.getUsername()), "Bearer", TokenService.LIFETIME_SECONDS,
                user.getUsername(), user.getNationality(), user.getGender());
    }
}
