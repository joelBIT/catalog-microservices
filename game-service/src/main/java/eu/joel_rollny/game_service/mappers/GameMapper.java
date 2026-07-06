package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.GameDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GameMapper {
    private final String coversUrl;

    @Autowired
    public GameMapper(@Value("${covers.url}") String coversUrl) {
        this.coversUrl = coversUrl;
    }

    public GameDTO map(Game game) {
        return new GameDTO(
                Optional.of(game.getId()),
                game.getTitle(),
                game.getPlayers(),
                game.getPublisher(),
                game.getDeveloper(),
                coversUrl + game.getCover(),
                game.getDescription(),
                game.hasRom(),
                game.getCategory(),
                game.getReleaseDate()
        );
    }

    /**
     * The isNew boolean is true if the GameDTO is for a newly created game that does not
     * exist yet in the database, and false if the game exists in the database and is therefore
     * updated. The game has an ID if it already exists.
     */
    public Game map(GameDTO game, boolean isNew) {
        Game mappedGame = new Game();
        if (!isNew) {
            mappedGame.setId(game.getId());     // Only add ID for games that already exists
        }
        mappedGame.setDescription(game.description());
        mappedGame.setPublisher(game.publisher());
        mappedGame.setDeveloper(game.developer());
        mappedGame.setPlayers(game.players());
        mappedGame.setTitle(game.title());
        mappedGame.setCategory(game.category());
        mappedGame.setCover(game.cover());
        mappedGame.setRom(game.rom());
        mappedGame.setReleaseDate(game.releaseDate());

        return mappedGame;
    }
}