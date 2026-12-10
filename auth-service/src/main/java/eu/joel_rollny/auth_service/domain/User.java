package eu.joel_rollny.auth_service.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Entity
@Table(name = "USERS")
public class User {

    public User() {}

    @Id
    @GeneratedValue
    private Long id;

    /** Stored lower-case so the unique constraint is effectively case-insensitive. */
    @NotBlank
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String passwordHash;

    /** Stored lower-case so the unique constraint is effectively case-insensitive. */
    @NotBlank
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role", nullable = false)
    private final Set<String> roles = new HashSet<>();

    /** Whether the user is enabled or disabled. Disabled users cannot log in. */
    @Column(nullable = false)
    private boolean enabled;

    /** Bumped whenever existing browser sessions must stop working: password change, disable, role change. */
    @Column(nullable = false)
    private long securityVersion;

    @Column(updatable = false, nullable = false)
    private LocalDateTime created;

    @Column(insertable = false)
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
        this.email = email.trim().toLowerCase(Locale.ROOT); // Store lower-case so the unique constraint is effectively case-insensitive
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username.trim().toLowerCase(Locale.ROOT); // Store lower-case so the unique constraint is effectively case-insensitive
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(String... roles) {
        this.roles.addAll(Arrays.stream(roles).toList());
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void replaceRoles(String... newRoles) {
        this.roles.clear();
        this.roles.addAll(Arrays.asList(newRoles));
    }

    public long getSecurityVersion() {
        return securityVersion;
    }

    public void invalidateSessions() {
        this.securityVersion++;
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
