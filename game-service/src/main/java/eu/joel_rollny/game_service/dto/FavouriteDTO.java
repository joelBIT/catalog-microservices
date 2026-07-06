package eu.joel_rollny.game_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Optional;

public record FavouriteDTO(
    @Positive Optional<Long> id,
    @NotNull GameDTO game
    ) {
    public Long getId() {
        return this.id.orElse(null);
    }
}
