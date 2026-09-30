package eu.joel_rollny.game_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FavouriteDTO(
    @Positive long id,
    @Positive long userId,
    @NotNull GameDTO game
    ) { }
