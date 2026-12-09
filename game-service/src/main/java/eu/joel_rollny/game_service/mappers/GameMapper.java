package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.CreateGameDTO;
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
        mappedGame.setCategory(toStoredCategory(game.category()));
        mappedGame.setCover(toStoredCover(game.cover()));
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
        mappedGame.setCategory(game.category().label);
        mappedGame.setCover(toStoredCover(game.cover()));
        mappedGame.setRom(game.rom());
        mappedGame.setReleaseDate(game.releaseDate());

        return mappedGame;
    }

    /** Copies the editable fields of the DTO onto an existing (managed) game. The id and created timestamp are untouched. */
    public void update(Game target, GameDTO source) {
        target.setDescription(source.description());
        target.setPublisher(source.publisher());
        target.setDeveloper(source.developer());
        target.setPlayers(source.players());
        target.setTitle(source.title());
        target.setCategory(toStoredCategory(source.category()));
        target.setCover(toStoredCover(source.cover()));
        target.setRom(source.rom());
        target.setReleaseDate(source.releaseDate());
    }

    /**
     * Responses carry the full cover URL (coversUrl + stored value). A client that sends a game back, for
     * example a GET followed by a PUT, sends that full URL, so strip the prefix before storing. Otherwise the
     * next read would prepend it a second time. A value without the prefix is stored as it is.
     */
    private String toStoredCover(String cover) {
        if (cover != null && !coversUrl.isEmpty() && cover.startsWith(coversUrl) && cover.length() > coversUrl.length()) {
            return cover.substring(coversUrl.length());
        }
        return cover;
    }

    private String toStoredCategory(String category) {
        return GameCategory.fromStored(category)
                .map(c -> c.label)
                .orElse(category); // unknown values are stored as sent
    }
}