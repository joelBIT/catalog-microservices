package eu.joel_rollny.review_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

public record CreateReviewDTO(
        String review,
        String heading,
        @Positive int gameId,
        @Positive @Max(5) int rating
) { }