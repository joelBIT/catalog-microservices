package eu.joel_rollny.user_service.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "PROFILES")
public class Profile {

    public Profile() {}

    @Id
    @GeneratedValue
    private Long id;

    @Positive
    @Column(nullable = false, unique = true)
    private long userId;            // the ID the user has in the AuthService

    private String firstName;
    private String lastName;
    private String imageUri;
    private String phone;

    @Column(length = 2000)
    private String bio;

    private LocalDate birthDate;

    @Column(updatable = false, nullable = false)
    private Instant created;

    @Column(insertable = false)
    private Instant lastModified;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    @Override
    public String toString() {
        return String.format("Profile[%S]", this.id);
    }

    @PrePersist
    public void onSave() {
        this.created = Instant.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.lastModified = Instant.now();
    }
}
