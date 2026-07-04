package eu.joel_rollny.game_service.mappers;

import eu.joel_rollny.game_service.domain.Company;
import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.repositories.CompanyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class GameMapperTest {

    @Autowired
    private CompanyRepository companyRepository;

    private final String COVERS_URL = "/covers-url/";
    private GameMapper gameMapper;
    private final LocalDate releaseDate = LocalDate.now();
    private final Game game = new Game();
    private GameDTO gameDTO;

    @BeforeEach
    public void createGames() {
        gameMapper = new GameMapper(COVERS_URL, companyRepository);

        game.setCover("mega_man.jpg");
        game.setReleaseDate(LocalDate.now());
        game.setId(3L);
        game.setCategory(GameCategory.ACTION);
        game.setTitle("Mega Man");
        game.setPlayers(1);
        Company developer = companyRepository.save(new Company("Another", Collections.emptySet(), Collections.emptySet()));
        game.setDeveloper(developer);
        Company publisher = companyRepository.save(new Company("Capcom Co., Ltd.", Collections.emptySet(), Collections.emptySet()));
        game.setPublisher(publisher);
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
        assertEquals(game.getDeveloper().getName(), result.getDeveloper());
        assertEquals(game.getPublisher().getName(), result.getPublisher());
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
        assertEquals(gameDTO.getDeveloper(), result.getDeveloper().getName());
        assertEquals(gameDTO.getPublisher(), result.getPublisher().getName());
        assertEquals(gameDTO.getPlayers(), result.getPlayers());
        assertEquals(gameDTO.getCover(), result.getCover());
        assertEquals(gameDTO.getReleaseDate(), result.getReleaseDate());
    }
}