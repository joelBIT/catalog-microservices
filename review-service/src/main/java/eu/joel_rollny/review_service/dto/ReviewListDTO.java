package eu.joel_rollny.review_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record ReviewListDTO(
        @PositiveOrZero int pageNumber,
        @Positive int pageSize,
        @PositiveOrZero long totalElements,
        @PositiveOrZero int totalPages,
        @NotNull List<ReviewDTO> reviews) {
}
