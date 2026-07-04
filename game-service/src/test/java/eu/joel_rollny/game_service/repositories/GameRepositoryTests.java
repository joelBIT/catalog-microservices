package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Company;
import eu.joel_rollny.game_service.domain.Game;
import eu.joel_rollny.game_service.domain.GameCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class GameRepositoryTests {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private CompanyRepository companyRepository;

    private final LocalDate releaseDate = LocalDate.now();

    private Game turtles;
    private Game rygar;

    @BeforeEach
    public void createGames() {
        companyRepository.save(new Company("Capcom Co., Ltd.", Collections.emptySet(), Collections.emptySet()));
        companyRepository.save(new Company("Another", Collections.emptySet(), Collections.emptySet()));

        this.turtles = new Game();
        turtles.setId(30L);
        turtles.setCategory(GameCategory.ACTION);
        turtles.setCover("turtles.jpg");
        turtles.setPlayers(1);
        turtles.setTitle("Turtles");
        turtles.setDescription("Some old game");
        turtles.setPublisher(companyRepository.findByName("Capcom Co., Ltd."));
        turtles.setDeveloper(companyRepository.findByName("Another"));
        turtles.setReleaseDate(releaseDate);
        gameRepository.save(turtles);

        this.rygar = new Game();
        companyRepository.save(new Company("Another company", Collections.emptySet(), Collections.emptySet()));
        companyRepository.save(new Company("Not Capcom Co., Ltd.", Collections.emptySet(), Collections.emptySet()));
        rygar.setId(44L);
        rygar.setTitle("Rygar");
        rygar.setCategory(GameCategory.ADVENTURE);
        rygar.setDeveloper(companyRepository.findByName("Another company"));
        rygar.setPlayers(1);
        rygar.setPublisher(companyRepository.findByName("Not Capcom Co., Ltd."));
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
        List<Game> result = gameRepository.findByPublisherName(turtles.getPublisher().getName());

        assertEquals(1, result.size());
    }

    @Test
    public void shouldReturnGamesByDeveloper() {
        List<Game> result = gameRepository.findByDeveloperName(turtles.getDeveloper().getName());

        assertEquals(1, result.size());
    }

    @Test
    public void shouldPersistNewGame() {
        List<Game> result = gameRepository.findByDeveloperName("ID Software");
        assertEquals(0, result.size());

        Company developer = companyRepository.save(new Company("ID Software", Collections.emptySet(), Collections.emptySet()));
        rygar.setDeveloper(developer);
        gameRepository.save(rygar);
        result = gameRepository.findByDeveloperName("ID Software");
        assertEquals(1, result.size());
    }

    @Test
    public void shouldUpdateExistingGame() {
        assertEquals("Another company", rygar.getDeveloper().getName());

        rygar.setDeveloper(companyRepository.findByName("Capcom Co., Ltd."));
        Game updatedGame = gameRepository.save(rygar);
        assertEquals("Capcom Co., Ltd.", updatedGame.getDeveloper().getName());
    }

    @Test
    public void shouldReturnAllDevelopers() {
        List<String> result = companyRepository.getDevelopers();

        assertEquals(4, result.size());
    }

    @Test
    public void shouldReturnAllPublishers() {
        List<String> result = companyRepository.getPublishers();

        assertEquals(4, result.size());
    }
}