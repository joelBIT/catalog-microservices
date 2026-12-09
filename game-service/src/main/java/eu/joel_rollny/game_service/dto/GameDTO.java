package eu.joel_rollny.game_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record GameDTO(
        @Positive long id,
        @NotBlank String title,
        @Positive int players,
        @NotBlank String publisher,
        @NotBlank String developer,
        @NotBlank String cover,
        @NotBlank String description,
        boolean rom,
        @NotBlank String category,
        @NotNull LocalDate releaseDate) { }