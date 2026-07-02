package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.GameDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {
    private final String coversUrl;

    @Autowired
    public GameMapper(@Value("${covers.url}") String coversUrl) {
        this.coversUrl = coversUrl;
    }

    public GameDTO map(Game game) {
        return new GameDTO(
                game.getId(),
                game.getTitle(),
                game.getPlayers(),
                game.getPublisher(),
                game.getDeveloper(),
                coversUrl + game.getCover(),
                game.getDescription(),
                game.getCategory(),
                game.getReleaseDate()
        );
    }
}