package eu.joel_rollny.review_service.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "REVIEWS",
        uniqueConstraints = @UniqueConstraint(columnNames = {"reviewer_id", "game_id"}))
public class Review {

    public Review() {}

    @Id
    @GeneratedValue
    private Long id;

    @Lob
    private String review;

    private String heading;

    @Positive
    @Column(name = "game_id", nullable = false)
    private int gameId;

    @Positive
    @Column(name = "reviewer_id")
    private long reviewerId;         // Is the same as the userId in the user service

    @NotBlank
    private String reviewerName;

    @Positive
    @Max(5)
    @Column(nullable = false)
    private int rating;

    @NotNull
    private LocalDate date;     // Date when the review was made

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

    public String getReview() { return this.review; }

    public void setReview(String review) { this.review = review; }

    public String getHeading() { return this.heading; }

    public void setHeading(String heading) { this.heading = heading; }

    public int getGameId() { return this.gameId; }

    public void setGameId(int gameId) { this.gameId = gameId; }

    public long getReviewerId() { return this.reviewerId; }

    public void setReviewerId(long reviewerId) { this.reviewerId = reviewerId; }

    public String getReviewerName() { return this.reviewerName; }

    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public int getRating() { return this.rating; }

    public void setRating(int rating) { this.rating = rating; }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return String.format("Review[%S]", this.id);
    }

    @PrePersist
    public void onSave() {
        this.date = LocalDate.now();        // Review date is set on creation date so that a request cannot set any date it wants
        this.created = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.lastModified = LocalDateTime.now();
    }
}
