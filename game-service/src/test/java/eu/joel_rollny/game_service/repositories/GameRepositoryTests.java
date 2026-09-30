package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
        turtles.setCategory("Action");
        turtles.setCover("turtles.jpg");
        turtles.setPlayers(1);
        turtles.setTitle("Turtles");
        turtles.setDescription("Some old game");
        turtles.setPublisher("Capcom Co., Ltd.");
        turtles.setDeveloper("Another");
        turtles.setReleaseDate(releaseDate);
        gameRepository.save(turtles);

        this.rygar = new Game();
        rygar.setTitle("Rygar");
        rygar.setCategory("Adventure");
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
    public void shouldReturnGamesByPublisher() {
        List<Game> result = gameRepository.findByPublisherIgnoreCase(turtles.getPublisher());

        assertEquals(1, result.size());
    }

    @Test
    public void shouldReturnGamesByDeveloper() {
        List<Game> result = gameRepository.findByDeveloperIgnoreCase(turtles.getDeveloper());

        assertEquals(1, result.size());
    }

    @Test
    public void shouldReturnGamesByCategory() {
        List<Game> result = gameRepository.findByCategoryIgnoreCase("Action");

        assertEquals(1, result.size());
    }

    @Test
    public void shouldPersistNewGame() {
        List<Game> result = gameRepository.findByDeveloperIgnoreCase("ID Software");
        assertEquals(0, result.size());

        rygar.setDeveloper("ID Software");
        gameRepository.save(rygar);
        result = gameRepository.findByDeveloperIgnoreCase("ID Software");
        assertEquals(1, result.size());
    }

    @Test
    public void shouldUpdateExistingGame() {
        assertEquals("Another company", rygar.getDeveloper());

        rygar.setDeveloper("Capcom Co., Ltd.");
        Game updatedGame = gameRepository.save(rygar);
        assertEquals("Capcom Co., Ltd.", updatedGame.getDeveloper());
    }

    @Test
    public void shouldReturnAllDevelopers() {
        List<String> result = gameRepository.getDevelopers();

        assertEquals(1, result.size());
    }

    @Test
    public void shouldReturnAllPublishers() {
        List<String> result = gameRepository.getPublishers();

        assertEquals(1, result.size());
    }

    @Test
    public void shouldReturnAllCategories() {
        gameRepository.save(rygar);
        List<String> result = gameRepository.getCategories();

        assertEquals(2, result.size());
    }
}