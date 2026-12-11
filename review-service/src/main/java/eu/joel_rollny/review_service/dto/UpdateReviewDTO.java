package eu.joel_rollny.review_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

public record UpdateReviewDTO(
        long id,
        String review,
        String heading,
        @Positive @Max(5) int rating
) { }