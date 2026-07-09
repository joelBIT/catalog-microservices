package eu.joel_rollny.user_service.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

/**
 * A client should not be allowed to update anything in this entity (only via the AuthService or by an admin) except
 * for fields in the Address and Profile entities.
 */
@Entity
@Table(name = "USERS")
public class User {

    public User() {}

    @Id
    @GeneratedValue
    public Long id;         // Is not used as the ID between microservices (use userId instead). The client uses this as ID for the user.

    @Positive
    public Long userId;     // the ID the user has in the AuthService

    @NotBlank
    public String email;

    @NotBlank
    public String username;

    @NotBlank
    public String role;

    @ManyToOne
    public Address address;

    @OneToOne
    public Profile profile;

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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Profile getProfile() {
        return profile;
    }

    public void setProfile(Profile profile) {
        this.profile = profile;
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
