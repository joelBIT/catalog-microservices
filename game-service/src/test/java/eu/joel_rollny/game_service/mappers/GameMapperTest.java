package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.GameDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameMapperTest {
    private final String COVERS_URL = "/covers-url/";
    private final GameMapper gameMapper = new GameMapper(COVERS_URL);
    private final Game game = new Game();

    @BeforeEach
    public void createGame() {
        game.setCover("mega_man.jpg");
        game.setReleaseDate(LocalDate.now());
        game.setId(3L);
        game.setCategory(GameCategory.ACTION);
        game.setTitle("Mega Man");
        game.setPlayers(1);
        game.setDeveloper("Another");
        game.setPublisher("Capcom Co., Ltd.");
        game.setDescription("Some old game");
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
}