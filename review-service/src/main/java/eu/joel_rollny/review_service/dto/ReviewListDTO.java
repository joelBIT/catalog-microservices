package eu.joel_rollny.review_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.Set;

public record ReviewListDTO(
        @PositiveOrZero int pageNumber,
        @Positive int pageSize,
        @NotNull Set<ReviewDTO> reviews) {
}
