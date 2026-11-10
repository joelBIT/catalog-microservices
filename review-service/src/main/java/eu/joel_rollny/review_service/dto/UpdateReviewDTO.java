package eu.joel_rollny.review_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateReviewDTO(
        long id,
        String review,
        String heading,
        @NotBlank String reviewerName,
        @Positive int rating
) {
}
