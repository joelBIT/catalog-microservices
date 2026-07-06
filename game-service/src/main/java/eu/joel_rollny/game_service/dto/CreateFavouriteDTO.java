package eu.joel_rollny.game_service.dto;

import jakarta.validation.constraints.Positive;

public record CreateFavouriteDTO(
        @Positive long userId,
        @Positive int gameId
) { }
