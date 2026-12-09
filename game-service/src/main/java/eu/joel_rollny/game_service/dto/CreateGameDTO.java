package eu.joel_rollny.game_service.dto;

import eu.joel_rollny.game_service.domain.GameCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateGameDTO(
        @NotBlank String title,
        @Positive int players,
        @NotBlank String publisher,
        @NotBlank String developer,
        @NotBlank String cover,
        @NotBlank String description,
        boolean rom,
        @NotNull(message = "category is required") GameCategory category,
        @NotNull LocalDate releaseDate) { }