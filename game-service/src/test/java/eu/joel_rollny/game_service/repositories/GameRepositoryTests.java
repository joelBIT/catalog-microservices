package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class GameRepositoryTests {

    @Autowired
    private GameRepository gameRepository;

    private final LocalDate releaseDate = LocalDate.now();

    private Game turtles;
    private Game rygar;

    @BeforeEach
    public void createGames() {
        this.turtles = new Game();
        turtles.setId(30L);
        turtles.setCategory(GameCategory.ACTION);
        turtles.setCover("turtles.jpg");
        turtles.setPlayers(1);
        turtles.setTitle("Turtles");
        turtles.setDescription("Some old game");
        turtles.setPublisher("Capcom Co., Ltd.");
        turtles.setDeveloper("Another");
        turtles.setReleaseDate(releaseDate);

        this.rygar = new Game();
        rygar.setId(44L);
        rygar.setTitle("Rygar");
        rygar.setCategory(GameCategory.ADVENTURE);
        rygar.setDeveloper("Another company");
        rygar.setPlayers(1);
        rygar.setPublisher("Not Capcom Co., Ltd.");
        rygar.setDescription("Very nice");
        rygar.setReleaseDate(releaseDate);
        rygar.setCover("rygar.jpg");
    }

    @Test
    public void shouldReturnAllGames() {
        gameRepository.save(rygar);
        gameRepository.save(turtles);
        List<Game> result = gameRepository.findAll();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void shouldReturnGameById() {
        Game savedGame = gameRepository.save(rygar);
        Game result = gameRepository.findById(savedGame.getId()).orElse(null);

        assertNotNull(result);
        assertEquals(savedGame.getId(), result.getId());
        assertEquals(savedGame.getTitle(), result.getTitle());
        assertEquals(savedGame.getDescription(), result.getDescription());
        assertEquals(savedGame.getPlayers(), result.getPlayers());
        assertEquals(savedGame.getDeveloper(), result.getDeveloper());
        assertEquals(savedGame.getPublisher(), result.getPublisher());
        assertEquals(savedGame.getReleaseDate(), result.getReleaseDate());
        assertEquals(savedGame.getCover(), result.getCover());
        assertEquals(savedGame.getCategory(), result.getCategory());
    }

    @Test
    public void shouldReturnAllDevelopers() {
        gameRepository.save(turtles);
        gameRepository.save(rygar);

        Game megaMan = new Game();
        megaMan.setId(304L);
        megaMan.setCategory(GameCategory.ACTION);
        megaMan.setTitle("Mega man");
        megaMan.setDeveloper("Another");

        gameRepository.save(megaMan);

        List<String> result = gameRepository.findDistinctDevelopers();

        assertEquals(2, result.size());
    }

    @Test
    public void shouldReturnAllPublishers() {
        gameRepository.save(turtles);
        gameRepository.save(rygar);

        Game megaMan = new Game();
        megaMan.setId(304L);
        megaMan.setCategory(GameCategory.ACTION);
        megaMan.setTitle("Mega man");
        megaMan.setDeveloper("Another");

        gameRepository.save(megaMan);

        List<String> result = gameRepository.findDistinctPublishers();

        assertEquals(3, result.size());
    }

    @Test
    public void shouldReturnGamesByPublisher() {
        gameRepository.save(turtles);
        gameRepository.save(rygar);

        List<Game> result = gameRepository.findByPublisher(turtles.getPublisher());

        assertEquals(1, result.size());
    }

    @Test
    public void shouldReturnGamesByDeveloper() {
        gameRepository.save(turtles);
        gameRepository.save(rygar);

        List<Game> result = gameRepository.findByDeveloper(turtles.getDeveloper());

        assertEquals(1, result.size());
    }

    @Test
    public void shouldPersistNewGame() {
        List<Game> result = gameRepository.findByDeveloper("ID Software");
        assertEquals(0, result.size());

        rygar.setDeveloper("ID Software");
        gameRepository.save(rygar);
        result = gameRepository.findByDeveloper("ID Software");
        assertEquals(1, result.size());
    }

    @Test
    public void shouldUpdateExistingGame() {
        Game savedGame = gameRepository.save(rygar);
        List<Game> result = gameRepository.findAll();
        assertEquals(rygar.getDeveloper(), savedGame.getDeveloper());
        assertEquals(1, result.size());

        rygar.setDeveloper("ID Software");
        Game updatedGame = gameRepository.save(rygar);
        result = gameRepository.findAll();
        assertEquals("ID Software", updatedGame.getDeveloper());
        assertEquals(1, result.size());
    }
}