package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record ProfileListDTO(
        @PositiveOrZero int pageNumber,
        @Positive int pageSize,
        @PositiveOrZero long totalElements,
        @PositiveOrZero int totalPages,
        @NotNull List<ProfileDTO> profiles
) {
}
