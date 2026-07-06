package eu.joel_rollny.game_service.repositories;

import eu.joel_rollny.game_service.domain.Favourite;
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
public class FavouriteRepositoryTests {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private FavouriteRepository favouriteRepository;

    private final LocalDate releaseDate = LocalDate.now();
    private Game turtles;
    private Favourite favourite1;
    private Favourite favourite2;

    @BeforeEach
    public void createGames() {
        turtles = new Game();
        turtles.setCategory(GameCategory.ACTION);
        turtles.setCover("turtles.jpg");
        turtles.setPlayers(1);
        turtles.setTitle("Turtles");
        turtles.setDescription("Some old game");
        turtles.setPublisher("Capcom Co., Ltd.");
        turtles.setDeveloper("Another");
        turtles.setReleaseDate(releaseDate);
        turtles = gameRepository.save(turtles);

        favourite1 = new Favourite();
        favourite1.setUserId(1L);
        favourite1.setGame(gameRepository.getReferenceById(turtles.getId()));
        favourite1 = favouriteRepository.save(favourite1);

        favourite2 = new Favourite();
        favourite2.setUserId(2L);
        favourite2.setGame(gameRepository.getReferenceById(turtles.getId()));
        favourite2 = favouriteRepository.save(favourite2);
    }

    @Test
    public void shouldReturnAllFavourites() {
        System.out.println(favourite2.getGame().getId());
        List<Favourite> result = favouriteRepository.findByUserId(favourite1.getUserId());

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void shouldReturnFavouriteById() {
        Favourite favourite = favouriteRepository.findById(favourite1.getId()).orElse(null);

        assertNotNull(favourite);
        assertEquals(favourite1.getUserId(), favourite.getUserId());
        assertEquals(turtles.getId(), favourite.getGame().getId());
    }

    @Test
    public void shouldDeleteFavourite() {
        Favourite favourite = favouriteRepository.findById(favourite2.getId()).orElse(null);
        assertNotNull(favourite);

        favouriteRepository.delete(favourite);
        List<Favourite> result = favouriteRepository.findAll();

        assertEquals(1, result.size());
        assertEquals(favourite1.getId(), result.get(0).getId());
    }
}
