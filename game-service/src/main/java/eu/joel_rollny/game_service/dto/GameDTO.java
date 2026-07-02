package eu.joel_rollny.game_service.dto;

import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.exceptions.NotFoundException;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.Optional;

public record GameDTO(
        @Positive Optional<Long> id,
        @NotBlank String title,
        @Positive int players,
        @NotBlank String publisher,
        @NotBlank String developer,
        @NotBlank String cover,
        @NotBlank String description,
        boolean rom,
        @Enumerated(EnumType.STRING) GameCategory category,
        @NotNull LocalDate releaseDate) {

    public Long getId() {
        return this.id.orElse(null);
    }

    public String getTitle() {
        return this.title;
    }

    public int getPlayers() {
        return this.players;
    }

    public String getDescription() {
        return this.description;
    }

    public String getDeveloper() { return this.developer; }

    public String getPublisher() { return this.publisher; }

    public GameCategory getCategory() { return this.category; }

    public String getCover() { return this.cover; }

    public LocalDate getReleaseDate() { return this.releaseDate; }

    public boolean hasRom() {
        return this.rom;
    }
}