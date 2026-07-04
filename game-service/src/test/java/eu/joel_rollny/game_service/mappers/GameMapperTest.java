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
        assertEquals(game.getCategory(), result.getCategory());
        assertEquals(game.getTitle(), result.getTitle());
        assertEquals(game.getDescription(), result.getDescription());
        assertEquals(game.getDeveloper(), result.getDeveloper());
        assertEquals(game.getPublisher(), result.getPublisher());
        assertEquals(game.getPlayers(), result.getPlayers());
        assertEquals(COVERS_URL + game.getCover(), result.getCover());
        assertEquals(game.getReleaseDate(), result.getReleaseDate());
    }

    @Test
    public void shouldConvertGameDtoToGame() {
        Game result = gameMapper.map(gameDTO, false);

        assertEquals(gameDTO.getId(), result.getId());
        assertEquals(gameDTO.getCategory(), result.getCategory());
        assertEquals(gameDTO.getTitle(), result.getTitle());
        assertEquals(gameDTO.getDescription(), result.getDescription());
        assertEquals(gameDTO.getDeveloper(), result.getDeveloper());
        assertEquals(gameDTO.getPublisher(), result.getPublisher());
        assertEquals(gameDTO.getPlayers(), result.getPlayers());
        assertEquals(gameDTO.getCover(), result.getCover());
        assertEquals(gameDTO.getReleaseDate(), result.getReleaseDate());
    }
}