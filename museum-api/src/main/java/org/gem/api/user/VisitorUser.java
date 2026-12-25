package org.gem.api.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "users")
public class VisitorUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String nationality;

    @Column(nullable = false, length = 20)
    private String gender;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected VisitorUser() { }

    public VisitorUser(String username, String passwordHash, String nationality, String gender) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.nationality = nationality;
        this.gender = gender;
    }

    @PrePersist
    void onCreate() { if (createdAt == null) createdAt = Instant.now(); }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getNationality() { return nationality; }
    public String getGender() { return gender; }
    public Instant getCreatedAt() { return createdAt; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
