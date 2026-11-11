package eu.joel_rollny.game_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record GameListDTO(
        @PositiveOrZero int pageNumber,
        @Positive int pageSize,
        @PositiveOrZero long totalElements,
        @PositiveOrZero int totalPages,
        @NotNull List<GameDTO> games) { }