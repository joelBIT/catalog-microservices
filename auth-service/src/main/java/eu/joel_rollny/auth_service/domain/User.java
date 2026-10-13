package eu.joel_rollny.auth_service.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "USERS")
public class User {

    public User() {}

    @Id
    @GeneratedValue
    public Long id;

    @NotBlank
    public String email;

    @NotBlank
    public String passwordHash;

    @NotBlank
    public String role;

    @Column(
        updatable = false,
        nullable = false
    )
    private LocalDateTime created;

    @Column(
        insertable = false
    )
    private LocalDateTime lastModified;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return String.format("User[%S]", this.id);
    }

    @PrePersist
    public void onSave() {
        this.created = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.lastModified = LocalDateTime.now();
    }
}
