package eu.joel_rollny.review_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateReviewDTO(
        String review,
        String heading,
        @Positive int gameId,
        @Positive long reviewerId,
        @NotBlank String reviewerName,
        @Positive int rating,
        @NotNull LocalDate date     // TODO: Remove and set the review Date when storing the entity?
) {
}
