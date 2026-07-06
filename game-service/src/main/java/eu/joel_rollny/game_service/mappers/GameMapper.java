package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.dto.CreateGameDTO;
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
                game.getId(),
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

    public Game map(GameDTO game) {
        Game mappedGame = new Game();
        mappedGame.setId(game.id());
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

    public Game map(CreateGameDTO game) {
        Game mappedGame = new Game();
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