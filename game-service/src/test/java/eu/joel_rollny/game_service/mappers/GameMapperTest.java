package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.GameDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameMapperTest {

    private final String COVERS_URL = "/covers-url/";
    private GameMapper gameMapper;
    private final LocalDate releaseDate = LocalDate.now();
    private final Game game = new Game();
    private GameDTO gameDTO;

    @BeforeEach
    public void createGames() {
        gameMapper = new GameMapper(COVERS_URL);

        game.setCover("mega_man.jpg");
        game.setReleaseDate(LocalDate.now());
        game.setId(3L);
        game.setCategory(GameCategory.ACTION);
        game.setTitle("Mega Man");
        game.setPlayers(1);
        game.setDeveloper("Another");
        game.setPublisher("Capcom Co., Ltd.");
        game.setDescription("Some old game");

        gameDTO = new GameDTO(Optional.of(3L), "Mega Man", 1, "Capcom Co., Ltd.", "Another", "mega_man.jpg", "Some old game", false, GameCategory.ACTION, releaseDate);
    }

    @Test
    public void shouldConvertGameToGameDto() {
        GameDTO result = gameMapper.map(game);

        assertEquals(game.getId(), result.getId());
        assertEquals(game.getCategory(), result.category());
        assertEquals(game.getTitle(), result.title());
        assertEquals(game.getDescription(), result.description());
        assertEquals(game.getDeveloper(), result.developer());
        assertEquals(game.getPublisher(), result.publisher());
        assertEquals(game.getPlayers(), result.players());
        assertEquals(COVERS_URL + game.getCover(), result.cover());
        assertEquals(game.getReleaseDate(), result.releaseDate());
    }

    @Test
    public void shouldConvertGameDtoToGame() {
        Game result = gameMapper.map(gameDTO, false);

        assertEquals(gameDTO.getId(), result.getId());
        assertEquals(gameDTO.category(), result.getCategory());
        assertEquals(gameDTO.title(), result.getTitle());
        assertEquals(gameDTO.description(), result.getDescription());
        assertEquals(gameDTO.developer(), result.getDeveloper());
        assertEquals(gameDTO.publisher(), result.getPublisher());
        assertEquals(gameDTO.players(), result.getPlayers());
        assertEquals(gameDTO.cover(), result.getCover());
        assertEquals(gameDTO.releaseDate(), result.getReleaseDate());
    }
}